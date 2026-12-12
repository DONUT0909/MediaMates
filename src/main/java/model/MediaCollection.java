package model;

import java.util.ArrayList;
import java.util.List;

public class MediaCollection {

    private String name;
    private List<String> mediaIds;

    // Default constructor for JSON deserialization.
    public MediaCollection() {
        this.mediaIds = new ArrayList<>();
    }

    // Creates a named personal collection.
    public MediaCollection(String name) {
        this();
        setName(name);
    }

    // Returns the collection name.
    public String getName() {
        return name;
    }

    // Sets the collection name.
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Collection name cannot be empty.");
        }

        this.name = name.trim();
    }

    // Returns a working copy of the media IDs.
    public List<String> getMediaIds() {
        return new ArrayList<>(mediaIds);
    }

    // Restores media IDs during JSON deserialization.
    public void setMediaIds(List<String> mediaIds) {
        this.mediaIds = new ArrayList<>();

        if (mediaIds != null) {
            for (String mediaId : mediaIds) {
                addMedia(mediaId);
            }
        }
    }

    // Adds a media ID while preventing duplicate entries.
    public boolean addMedia(String mediaId) {
        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException(
                    "Media ID cannot be empty.");
        }

        if (mediaIds.contains(mediaId)) {
            return false;
        }

        return mediaIds.add(mediaId);
    }

    // Removes a media ID from the collection.
    public boolean removeMedia(String mediaId) {
        return mediaIds.remove(mediaId);
    }

} // End of MediaCollection class