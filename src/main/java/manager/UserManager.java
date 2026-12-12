package manager;

import model.User;
import model.Media;
import model.MediaCollection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public class UserManager {

    private static final UserManager instance = new UserManager();

    private final HashMap<String, User> users = new HashMap<>();

    // Loads persistent users into the HashMap.
    private UserManager() {
        for (User user : UserStorage.loadUsers()) {
            users.put(normalizeUsername(user.getUsername()), user);
        }
    }

    // Returns the shared UserManager instance.
    public static UserManager getInstance() {
        return instance;
    }

    // Normalizes usernames for case-insensitive lookup.
    private String normalizeUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username cannot be empty.");
        }

        return username.trim().toLowerCase(Locale.ROOT);
    }

    // Creates an independent copy of a user.
    private User copyUser(User original) {
        User copy = new User(original.getUsername());

        copy.setFavorites(original.getFavorites());
        copy.setCollections(original.getCollections());

        return copy;
    }

    // Saves a user before updating the in-memory index.
    private void saveUser(User user) {
        String key = normalizeUsername(user.getUsername());

        HashMap<String, User> updatedUsers =
                new HashMap<>(users);

        updatedUsers.put(key, user);

        UserStorage.saveUsers(
                new ArrayList<>(updatedUsers.values()));

        users.put(key, user);
    }

    // Retrieves an existing user or creates a new one.
    public User getOrCreateUser(String username) {
        String key = normalizeUsername(username);

        User user = users.get(key);

        if (user == null) {
            user = new User(username);
            saveUser(user);
        }

        return copyUser(user);
    }

    // Applies a modification and saves successful changes.
    private boolean modifyUser(
            String username,
            Predicate<User> modification) {

        User user = getOrCreateUser(username);

        if (!modification.test(user)) {
            return false;
        }

        saveUser(user);
        return true;
    }

    // Verifies that a media ID exists in the shared catalog.
    private void validateMedia(String mediaId) {
        if (mediaId == null || mediaId.isBlank()
                || MediaStorage.getMediaById(mediaId) == null) {

            throw new IllegalArgumentException(
                    "Media does not exist: " + mediaId);
        }
    }

    // Resolves media IDs into current media objects.
    private ArrayList<Media> resolveMedia(List<String> mediaIds) {
        ArrayList<Media> mediaList = new ArrayList<>();

        for (String mediaId : mediaIds) {
            Media media = MediaStorage.getMediaById(mediaId);

            if (media != null) {
                mediaList.add(media);
            }
        }

        return mediaList;
    }

    // Adds media to a user's favorites.
    public boolean addFavorite(String username, String mediaId) {
        validateMedia(mediaId);

        return modifyUser(username,
                user -> user.addFavorite(mediaId));
    }

    // Removes media from a user's favorites.
    public boolean removeFavorite(String username, String mediaId) {
        return modifyUser(username,
                user -> user.removeFavorite(mediaId));
    }

    // Returns the user's favorite media objects.
    public ArrayList<Media> getFavorites(String username) {
        User user = getOrCreateUser(username);

        return resolveMedia(user.getFavorites());
    }

    // Creates a named personal collection.
    public boolean createCollection(String username, String name) {
        return modifyUser(username,
                user -> user.createCollection(name));
    }

    // Deletes a personal collection.
    public boolean deleteCollection(String username, String name) {
        return modifyUser(username,
                user -> user.deleteCollection(name));
    }

    // Renames a personal collection.
    public boolean renameCollection(
            String username,
            String name,
            String newName) {

        return modifyUser(username,
                user -> user.renameCollection(name, newName));
    }

    // Returns independent copies of personal collections.
    public ArrayList<MediaCollection> getCollections(String username) {
        User user = getOrCreateUser(username);

        return new ArrayList<>(user.getCollections());
    }

    // Adds media to a personal collection.
    public boolean addToCollection(
            String username,
            String name,
            String mediaId) {

        validateMedia(mediaId);

        return modifyUser(username,
                user -> user.addToCollection(name, mediaId));
    }

    // Removes media from a personal collection.
    public boolean removeFromCollection(
            String username,
            String name,
            String mediaId) {

        return modifyUser(username,
                user -> user.removeFromCollection(name, mediaId));
    }

    // Returns media objects from a named collection.
    public ArrayList<Media> getCollectionMedia(
            String username,
            String name) {

        User user = getOrCreateUser(username);

        for (MediaCollection collection : user.getCollections()) {

            if (collection.getName().equalsIgnoreCase(name.trim())) {
                return resolveMedia(collection.getMediaIds());
            }
        }

        return new ArrayList<>();
    }

} // End of UserManager class