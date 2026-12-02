package manager;

import model.Media;
import java.util.ArrayList;

public class MediaManager {

    // Stores books, songs and movies in one collection.
    private final ArrayList<Media> mediaList;

    public MediaManager() {
        mediaList = new ArrayList<>();
    }

    // Add a media object, rejecting missing or duplicate IDs.
    public void addMedia(Media media) {
        if (media == null || media.getMediaId() == null
                || media.getMediaId().isBlank()) {
            throw new IllegalArgumentException("Media must have a valid ID.");
        }
        if (findMediaById(media.getMediaId()) != null) {
            throw new IllegalArgumentException("Duplicate media ID: " + media.getMediaId());
        }
        mediaList.add(media);
    }

    // Return a shallow copy to protect the manager's collection.
    public ArrayList<Media> getMediaList() {
        return new ArrayList<>(mediaList);
    }

    // Find the media object associated with a review's media ID.
    public Media findMediaById(String mediaId) {
        for (Media media : mediaList) {
            if (media.getMediaId().equals(mediaId)) {
                return media;
            }
        }
        return null;
    }

    // Return only media belonging to the requested category.
    public ArrayList<Media> getMediaByType(String mediaType) {
        ArrayList<Media> matchingMedia = new ArrayList<>();
        for (Media media : mediaList) {
            if (media.getMediaType().equalsIgnoreCase(mediaType)) {
                matchingMedia.add(media);
            }
        }
        return matchingMedia;
    }
}
