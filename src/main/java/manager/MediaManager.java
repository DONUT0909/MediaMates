package manager;

import model.Media;
import model.MediaType;
import java.util.ArrayList;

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

        return mediaList;
    }

    // Finds the media associated with a media ID using the HashMap index.
    public Media findMediaById(String mediaId) {
        return MediaStorage.getMediaById(mediaId);
    }

    // Returns a working copy of the requested media category.
    public ArrayList<Media> getMediaByType(MediaType mediaType) {
        return MediaStorage.getMediaByType(mediaType);
    }

} // End of MediaManager class