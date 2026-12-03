package manager;

import mediamates.model.Media;
import mediamates.model.MediaType;
import java.util.ArrayList;

public class MediaManager {

    // Stores books, songs and movies in one collection.
    private final ArrayList<Media> mediaList;

    public MediaManager() {
        mediaList = new ArrayList<>();
    }

    // Add a media object, rejecting missing or duplicate IDs.
    public void addMedia(Media media) {
        if (media == null || media.getId() == null
                || media.getId().isBlank()) {
            throw new IllegalArgumentException("Media must have a valid ID.");
        }
        if (findMediaById(media.getId()) != null) {
            throw new IllegalArgumentException("Duplicate media ID: " + media.getId());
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
            if (media.getId().equals(mediaId)) {
                return media;
            }
        }
        return null;
    }

    // Return only media belonging to the requested category.
    public ArrayList<Media> getMediaByType(MediaType mediaType) {
        ArrayList<Media> matchingMedia = new ArrayList<>();
        for (Media media : mediaList) {
            if (media.getType() == mediaType) {
                matchingMedia.add(media);
            }
        }
        return matchingMedia;
    }
} // End of MediaManager class