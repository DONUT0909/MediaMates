package model;

import java.util.ArrayList;
import java.util.List;

public class User {

    private String username;
    private List<String> favorites;
    private List<MediaCollection> collections;

    // Default constructor for JSON deserialization.
    public User() {
        this.favorites = new ArrayList<>();
        this.collections = new ArrayList<>();
    }

    // Creates a new user.
    public User(String username) {
        this();
        setUsername(username);
    }

    // Returns the username.
    public String getUsername() {
        return username;
    }

    // Validates and sets the username.
    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username cannot be empty.");
        }

        this.username = username.trim();
    }

    // Returns a working copy of favorite media IDs.
    public List<String> getFavorites() {
        return new ArrayList<>(favorites);
    }

    // Restores favorites during JSON deserialization.
    public void setFavorites(List<String> favorites) {
        this.favorites = new ArrayList<>();

        if (favorites != null) {
            for (String mediaId : favorites) {
                addFavorite(mediaId);
            }
        }
    }

    // Adds a favorite while preventing duplicates.
    public boolean addFavorite(String mediaId) {
        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException(
                    "Media ID cannot be empty.");
        }

        if (favorites.contains(mediaId)) {
            return false;
        }

        return favorites.add(mediaId);
    }

    // Removes a favorite.
    public boolean removeFavorite(String mediaId) {
        return favorites.remove(mediaId);
    }

    // Returns independent copies of personal collections.
    public List<MediaCollection> getCollections() {
        List<MediaCollection> copies = new ArrayList<>();

        for (MediaCollection collection : collections) {
            MediaCollection copy =
                    new MediaCollection(collection.getName());

            copy.setMediaIds(collection.getMediaIds());
            copies.add(copy);
        }

        return copies;
    }

    // Restores collections during JSON deserialization.
    public void setCollections(List<MediaCollection> collections) {
        this.collections = new ArrayList<>();

        if (collections != null) {
            for (MediaCollection collection : collections) {
                if (collection == null) {
                    throw new IllegalArgumentException(
                            "Collection cannot be null.");
                }

                if (!createCollection(collection.getName())) {
                    throw new IllegalArgumentException(
                            "Duplicate collection name.");
                }

                findCollection(collection.getName())
                        .setMediaIds(collection.getMediaIds());
            }
        }
    }

    // Finds a collection by its name.
    private MediaCollection findCollection(String name) {
        if (name == null) {
            return null;
        }

        for (MediaCollection collection : collections) {
            if (collection.getName().equalsIgnoreCase(name.trim())) {
                return collection;
            }
        }

        return null;
    }

    // Creates a collection while preventing duplicate names.
    public boolean createCollection(String name) {
        MediaCollection collection = new MediaCollection(name);

        if (findCollection(name) != null) {
            return false;
        }

        return collections.add(collection);
    }

    // Deletes a personal collection.
    public boolean deleteCollection(String name) {
        MediaCollection collection = findCollection(name);

        return collection != null
                && collections.remove(collection);
    }

    // Renames a personal collection.
    public boolean renameCollection(String name, String newName) {
        MediaCollection collection = findCollection(name);

        if (collection == null) {
            return false;
        }

        MediaCollection existing = findCollection(newName);

        if (existing != null && existing != collection) {
            return false;
        }

        collection.setName(newName);
        return true;
    }

    // Adds media to a personal collection.
    public boolean addToCollection(String name, String mediaId) {
        MediaCollection collection = findCollection(name);

        return collection != null
                && collection.addMedia(mediaId);
    }

    // Removes media from a personal collection.
    public boolean removeFromCollection(String name, String mediaId) {
        MediaCollection collection = findCollection(name);

        return collection != null
                && collection.removeMedia(mediaId);
    }

} // End of User class