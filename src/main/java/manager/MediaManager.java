package manager;
import model.Media;
import model.MediaType;
import model.Review;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MediaManager {

    // Initializes the media manager using the shared storage system.
    public MediaManager() {
    }

    // Adds a media object through the shared storage system.
    public void addMedia(Media media) {
        MediaStorage.addMedia(media);
    }

    // Removes media from its catalog and persistent storage.
    public boolean removeMedia(String mediaId) {
        return MediaStorage.removeMedia(mediaId);
    }

    // Persists an updated media object through the shared storage system.
    public void updateMedia(Media media) {
        MediaStorage.updateMedia(media);
    }

    // Returns a working copy containing all media categories.
    public ArrayList<Media> getMediaList() {
        ArrayList<Media> mediaList = new ArrayList<>();

        mediaList.addAll(MediaStorage.loadBooks());
        mediaList.addAll(MediaStorage.loadMovies());
        mediaList.addAll(MediaStorage.loadSongs());

        return new ArrayList<>(MediaStorage.applySavedMediaOrder(mediaList));
    }

    // Persists a complete permutation of the current media list.
    public void saveMediaOrder(List<Media> mediaList) {
        if (mediaList == null) {
            throw new IllegalArgumentException(
                    "Media order cannot be null.");
        }

        Set<String> remainingIds = new HashSet<>();

        for (Media media : getMediaList()) {
            remainingIds.add(media.getMediaId());
        }

        ArrayList<String> orderedIds = new ArrayList<>(mediaList.size());

        for (Media media : mediaList) {
            if (media == null || !remainingIds.remove(media.getMediaId())) {
                throw new IllegalArgumentException(
                        "Media order must contain each current item once.");
            }

            orderedIds.add(media.getMediaId());
        }

        if (!remainingIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Media order must contain each current item once.");
        }

        MediaStorage.saveMediaOrder(orderedIds);
    }

    // Finds the media associated with a media ID using the HashMap index.
    public Media findMediaById(String mediaId) {
        return MediaStorage.getMediaById(mediaId);
    }

    // Returns a working copy of the requested media category.
    public ArrayList<Media> getMediaByType(MediaType mediaType) {
        return MediaStorage.getMediaByType(mediaType);
    }


    // Sorts media alphabetically by title.
    public ArrayList<Media> sortByTitle() {
        ArrayList<Media> mediaList = getMediaList();

        Collections.sort(mediaList,
                Comparator.comparing(
                        Media::getTitle,
                        String.CASE_INSENSITIVE_ORDER));

        return mediaList;
    }

    // Sorts media by type, then alphabetically by title.
    public ArrayList<Media> sortByType() {
        ArrayList<Media> mediaList = getMediaList();

        Collections.sort(mediaList,
                Comparator.comparing(
                        (Media media) -> media.getType().name())
                        .thenComparing(
                                Media::getTitle,
                                String.CASE_INSENSITIVE_ORDER));

        return mediaList;
    }

    // Sorts media from highest to lowest average review rating.
    public ArrayList<Media> sortByRating(ReviewManager reviewManager) {
        ArrayList<Media> mediaList = getMediaList();

        HashMap<String, Integer> ratingTotals = new HashMap<>();
        HashMap<String, Integer> ratingCounts = new HashMap<>();
        HashMap<String, Double> averageRatings = new HashMap<>();

        // Calculate rating totals and review counts.
        for (Review review : reviewManager.getAllReviews()) {
            String mediaId = review.getMediaId();

            ratingTotals.merge(mediaId, review.getRating(), Integer::sum);
            ratingCounts.merge(mediaId, 1, Integer::sum);
        }

        // Calculate average ratings.
        for (String mediaId : ratingTotals.keySet()) {
            double average = (double) ratingTotals.get(mediaId)
                    / ratingCounts.get(mediaId);

            averageRatings.put(mediaId, average);
        }

        // Sort by average rating, then alphabetically by title.
        Collections.sort(mediaList,
                Comparator.comparingDouble(
                        (Media media) -> averageRatings.getOrDefault(
                                media.getMediaId(), 0.0))
                        .reversed()
                        .thenComparing(
                                Media::getTitle,
                                String.CASE_INSENSITIVE_ORDER));

        return mediaList;
    }


} // End of MediaManager class