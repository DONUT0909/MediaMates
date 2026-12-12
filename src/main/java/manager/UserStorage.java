package manager;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import model.User;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class UserStorage {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private static final Path USER_FILE = Path.of(
            System.getProperty(
                    "mediamates.usersFile",
                    "data/users.json"))
            .toAbsolutePath()
            .normalize();

    // Loads all saved users from JSON.
    public static List<User> loadUsers() {

        if (Files.notExists(USER_FILE)) {
            return new ArrayList<>();
        }

        try {
            List<User> users = mapper.readValue(
                    USER_FILE.toFile(),
                    new TypeReference<List<User>>() {});

            validateUsers(users);

            return new ArrayList<>(users);

        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Unable to load user data.", e);
        }
    }

    // Saves all users using atomic file replacement when supported.
    public static void saveUsers(List<User> users) {

        validateUsers(users);

        Path temporaryFile = null;

        try {
            Files.createDirectories(USER_FILE.getParent());

            temporaryFile = Files.createTempFile(
                    USER_FILE.getParent(),
                    "users-",
                    ".tmp");

            mapper.writeValue(
                    temporaryFile.toFile(),
                    users);

            try {
                Files.move(
                        temporaryFile,
                        USER_FILE,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);

            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                        temporaryFile,
                        USER_FILE,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save user data.", e);

        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException e) {
                    System.err.println(
                            "Unable to remove temporary user file.");
                }
            }
        }
    }

    // Validates user records and prevents duplicate usernames.
    private static void validateUsers(List<User> users) {

        if (users == null) {
            throw new IllegalArgumentException(
                    "User list cannot be null.");
        }

        HashSet<String> usernames = new HashSet<>();

        for (User user : users) {

            if (user == null
                    || user.getUsername() == null
                    || user.getUsername().isBlank()) {

                throw new IllegalArgumentException(
                        "Invalid user record.");
            }

            String username = user.getUsername()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            if (!usernames.add(username)) {
                throw new IllegalArgumentException(
                        "Duplicate username: " + user.getUsername());
            }
        }
    }

} // End of UserStorage class