package manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

import model.Song;
import model.Book;
import model.Movie;

import com.fasterxml.jackson.databind.JsonNode;
import model.Media;

import java.io.File;

public class MediaPersistenceTest {

        // Runs persistence tests in an isolated environment
        // Runs persistence tests in an isolated environment
        public static void main(String[] args) {

                Path testDirectory = configureTestEnvironment();

                System.out.println("Media Persistence Test");
                System.out.println("------------------------------");
                System.out.println("Test directory: " + testDirectory);

                // Prepare previously saved media records
                createSampleChanges(testDirectory);

                // Verify that all three JSON files were created
                System.out.println("Song changes file exists: "
                                + Files.exists(testDirectory.resolve("songs_changes.json")));

                System.out.println("Book changes file exists: "
                                + Files.exists(testDirectory.resolve("books_changes.json")));

                System.out.println("Movie changes file exists: "
                                + Files.exists(testDirectory.resolve("movies_changes.json")));

                // Test loading previously saved additions
                testSavedAdditions();
                testSavedModifications();
                testPermanentAdditions(testDirectory);
                testPermanentModifications(testDirectory);
                testApplicationRestart(testDirectory);
                testFailedAddition(testDirectory);
                testFailedUpdate(testDirectory);
                testRecoveryAfterFailure(testDirectory);
        }

        // Tests successful saving after previously failed storage operations
        private static void testRecoveryAfterFailure(Path testDirectory) {

                System.out.println();
                System.out.println("Save Recovery Test");
                System.out.println("------------------------------");

                Path changesFile = testDirectory.resolve("books_changes.json");

                int originalCount = MediaStorage.loadBooks().size();

                // Retrieve the original book before another successful save
                Book originalBook = MediaStorage.getBookById(
                                "BOOK_PERSISTENCE_TEST");

                // Create a valid book after the previous save failures
                Book recoveryBook = MediaStorage.createBook(
                                "Recovery Test Book",
                                List.of("Recovery Test Author"),
                                List.of("Fantasy"),
                                2026,
                                250,
                                null);

                // Verify successful recovery
                boolean countCorrect = MediaStorage.loadBooks().size() == originalCount + 1;

                boolean recoveryBookIndexed = MediaStorage.getBookById(
                                recoveryBook.getMediaId()) == recoveryBook;

                boolean failedBookExcluded = MediaStorage.getBookById(
                                "BOOK_FAILED_ADDITION_TEST") == null;

                boolean originalBookPreserved = MediaStorage.getBookById(
                                originalBook.getMediaId()) == originalBook;

                System.out.println("Catalog count correct: "
                                + countCorrect);

                System.out.println("Recovery book indexed: "
                                + recoveryBookIndexed);

                System.out.println("Failed addition still excluded: "
                                + failedBookExcluded);

                System.out.println("Original book still preserved: "
                                + originalBookPreserved);

                if (!countCorrect
                                || !recoveryBookIndexed
                                || !failedBookExcluded
                                || !originalBookPreserved) {

                        throw new IllegalStateException(
                                        "Save recovery verification failed.");
                }

                // Verify the successful addition was saved
                verifySavedMedia(changesFile, recoveryBook, 3);

                // Verify the failed update did not overwrite the original
                verifySavedMedia(changesFile, originalBook, 3);

                // Verify rejected changes never entered persistent storage
                ObjectMapper mapper = new ObjectMapper();

                try {

                        JsonNode records = mapper.readTree(changesFile.toFile());

                        boolean failedAdditionAbsent = true;
                        boolean failedUpdateAbsent = true;

                        for (JsonNode record : records) {

                                if (record.path("mediaId").asText()
                                                .equals("BOOK_FAILED_ADDITION_TEST")) {

                                        failedAdditionAbsent = false;
                                }

                                if (record.path("title").asText()
                                                .equals("Failed Update Test Book")) {

                                        failedUpdateAbsent = false;
                                }
                        }

                        System.out.println();
                        System.out.println("Change Map Integrity Test");
                        System.out.println("------------------------------");

                        System.out.println("Failed addition absent from JSON: "
                                        + failedAdditionAbsent);

                        System.out.println("Failed update absent from JSON: "
                                        + failedUpdateAbsent);

                        if (!failedAdditionAbsent || !failedUpdateAbsent) {

                                throw new IllegalStateException(
                                                "Rejected changes entered persistent storage.");
                        }

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to verify recovery JSON file.", e);
                }
        }

        // Tests whether failed media updates preserve the original record
        private static void testFailedUpdate(Path testDirectory) {

                System.out.println();
                System.out.println("Failed Media Update Test");
                System.out.println("------------------------------");

                Path changesFile = testDirectory.resolve("books_changes.json");

                Path backupFile = testDirectory.resolve("books_changes_backup.json");

                Path blockingFile = changesFile.resolve("blocker.txt");

                // Retrieve the existing saved book
                Book originalBook = MediaStorage.getBookById(
                                "BOOK_PERSISTENCE_TEST");

                int originalCount = MediaStorage.loadBooks().size();

                // Prepare a replacement using the same media ID
                Book failedUpdate = new Book(
                                originalBook.getMediaId(),
                                "Failed Update Test Book",
                                List.of("Test Author"),
                                List.of("Mystery"),
                                2026,
                                999,
                                null,
                                null);

                boolean backupCreated = false;
                boolean blockingDirectoryCreated = false;
                boolean saveFailed = false;

                try {

                        // Protect the existing saved JSON file
                        Files.move(changesFile, backupFile);
                        backupCreated = true;

                        // Block replacement of the JSON file
                        Files.createDirectory(changesFile);
                        blockingDirectoryCreated = true;

                        Files.writeString(blockingFile, "Test update failure");

                        try {

                                // Attempt to update media while saving is blocked
                                MediaStorage.updateMedia(failedUpdate);

                        } catch (RuntimeException e) {

                                if (!(e.getCause() instanceof IOException)) {
                                        throw e;
                                }

                                saveFailed = true;

                                System.out.println("Expected error: "
                                                + e.getMessage());
                        }

                        // Retrieve the book after the failed update
                        Book currentBook = MediaStorage.getBookById(
                                        originalBook.getMediaId());

                        boolean countUnchanged = MediaStorage.loadBooks().size() == originalCount;

                        boolean originalObjectPreserved = currentBook == originalBook;

                        boolean originalTitlePreserved = currentBook != null
                                        && currentBook.getTitle().equals("Updated Saved Book");

                        boolean originalPageCountPreserved = currentBook != null
                                        && Integer.valueOf(400).equals(
                                                        currentBook.getPageCount());

                        boolean masterCatalogPreserved = MediaStorage.loadBooks().stream().anyMatch(
                                        book -> book == originalBook);

                        boolean failedUpdateExcluded = MediaStorage.loadBooks().stream().noneMatch(
                                        book -> book == failedUpdate);

                        System.out.println("Save failure detected: "
                                        + saveFailed);

                        System.out.println("Catalog count unchanged: "
                                        + countUnchanged);

                        System.out.println("Original object preserved: "
                                        + originalObjectPreserved);

                        System.out.println("Original title preserved: "
                                        + originalTitlePreserved);

                        System.out.println("Original page count preserved: "
                                        + originalPageCountPreserved);

                        System.out.println("Master catalog preserved: "
                                        + masterCatalogPreserved);

                        System.out.println("Failed update excluded: "
                                        + failedUpdateExcluded);

                        if (!saveFailed
                                        || !countUnchanged
                                        || !originalObjectPreserved
                                        || !originalTitlePreserved
                                        || !originalPageCountPreserved
                                        || !masterCatalogPreserved
                                        || !failedUpdateExcluded) {

                                throw new IllegalStateException(
                                                "Failed update protection test failed.");
                        }

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to configure update failure test.", e);

                } finally {

                        try {

                                // Remove the blocking directory
                                if (blockingDirectoryCreated) {

                                        Files.deleteIfExists(blockingFile);
                                        Files.deleteIfExists(changesFile);
                                }

                                // Restore the saved JSON file
                                if (backupCreated) {

                                        Files.move(backupFile, changesFile);
                                }

                        } catch (IOException e) {

                                throw new RuntimeException(
                                                "Failed to restore test JSON file.", e);
                        }
                }

                // Verify that the original saved record remains intact
                verifySavedMedia(changesFile, originalBook, 2);
        }

        // Tests whether failed media additions leave the catalog unchanged
        private static void testFailedAddition(Path testDirectory) {

                System.out.println();
                System.out.println("Failed Media Addition Test");
                System.out.println("------------------------------");

                Path changesFile = testDirectory.resolve("books_changes.json");

                Path backupFile = testDirectory.resolve("books_changes_backup.json");

                Path blockingFile = changesFile.resolve("blocker.txt");

                // Record the current catalog size
                int originalCount = MediaStorage.loadBooks().size();

                Book failedBook = new Book(
                                "BOOK_FAILED_ADDITION_TEST",
                                "Failed Addition Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy"),
                                2026,
                                200,
                                null,
                                null);

                boolean backupCreated = false;
                boolean blockingDirectoryCreated = false;
                boolean saveFailed = false;

                try {

                        // Protect the existing saved JSON file
                        Files.move(changesFile, backupFile);
                        backupCreated = true;

                        // Create a non-empty directory to block file replacement
                        Files.createDirectory(changesFile);
                        blockingDirectoryCreated = true;

                        Files.writeString(blockingFile, "Test save failure");

                        try {

                                // Attempt to add media while saving is blocked
                                MediaStorage.addMedia(failedBook);

                        } catch (RuntimeException e) {

                                // Confirm that the exception came from saving
                                if (!(e.getCause() instanceof IOException)) {
                                        throw e;
                                }

                                saveFailed = true;

                                System.out.println("Expected error: "
                                                + e.getMessage());
                        }

                        boolean countUnchanged = MediaStorage.loadBooks().size() == originalCount;

                        boolean bookNotIndexed = MediaStorage.getBookById(
                                        failedBook.getMediaId()) == null;

                        boolean bookNotInCatalog = MediaStorage.loadBooks().stream().noneMatch(
                                        book -> book.getMediaId().equals(
                                                        failedBook.getMediaId()));

                        System.out.println("Save failure detected: "
                                        + saveFailed);

                        System.out.println("Catalog count unchanged: "
                                        + countUnchanged);

                        System.out.println("Failed book not indexed: "
                                        + bookNotIndexed);

                        System.out.println("Failed book not in catalog: "
                                        + bookNotInCatalog);

                        if (!saveFailed
                                        || !countUnchanged
                                        || !bookNotIndexed
                                        || !bookNotInCatalog) {

                                throw new IllegalStateException(
                                                "Failed addition protection test failed.");
                        }

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to configure save failure test.", e);

                } finally {

                        try {

                                // Remove the blocking directory and its contents
                                if (blockingDirectoryCreated) {

                                        Files.deleteIfExists(blockingFile);
                                        Files.deleteIfExists(changesFile);
                                }

                                // Restore the original saved JSON file
                                if (backupCreated) {

                                        Files.move(backupFile, changesFile);
                                }

                        } catch (IOException e) {

                                throw new RuntimeException(
                                                "Failed to restore test JSON file.", e);
                        }
                }

                // Verify that previously saved data remains available
                verifySavedMedia(
                                changesFile,
                                MediaStorage.getBookById("BOOK_PERSISTENCE_TEST"),
                                2);
        }

        // Launches a separate JVM to verify persistent media storage
        private static void testApplicationRestart(Path testDirectory) {

                System.out.println();
                System.out.println("Application Restart Verification");
                System.out.println("------------------------------");

                // Locate the Java executable used by the current application
                String javaExecutable = Path.of(
                                System.getProperty("java.home"),
                                "bin",
                                "java").toString();

                // Retrieve the current application's classpath
                String classpath = System.getProperty("java.class.path");

                // Configure a separate JVM using the same saved JSON files
                ProcessBuilder processBuilder = new ProcessBuilder(
                                javaExecutable,
                                "-Dmediamates.changesDirectory="
                                                + testDirectory.toAbsolutePath(),
                                "-cp",
                                classpath,
                                "manager.MediaRestartTest");

                // Use the same project working directory
                processBuilder.directory(
                                new File(System.getProperty("user.dir")));

                // Display the child process output in the current terminal
                processBuilder.inheritIO();

                try {

                        // Start a completely independent Java process
                        Process process = processBuilder.start();

                        // Wait for the restart verification to finish
                        int exitCode = process.waitFor();

                        System.out.println();
                        System.out.println("Restart process exit code: " + exitCode);
                        System.out.println("Restart verification successful: "
                                        + (exitCode == 0));

                        if (exitCode != 0) {

                                throw new IllegalStateException(
                                                "Application restart verification failed.");
                        }

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to launch restart verification.", e);

                } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        throw new RuntimeException(
                                        "Restart verification was interrupted.", e);
                }
        }

        // Tests permanent saving of modifications to existing media
        private static void testPermanentModifications(Path testDirectory) {

                System.out.println();
                System.out.println("Permanent Media Modification Test");
                System.out.println("------------------------------");

                int originalSongCount = MediaStorage.loadSongs().size();
                int originalBookCount = MediaStorage.loadBooks().size();
                int originalMovieCount = MediaStorage.loadMovies().size();

                ObjectMapper mapper = new ObjectMapper();

                try {

                        // Modify an original Spotify song for the first time
                        Song originalSong = MediaStorage.loadSongs().get(1);

                        com.fasterxml.jackson.databind.node.ObjectNode originalSongData = mapper
                                        .valueToTree(originalSong);

                        originalSongData.put("title", "Newly Modified Spotify Song");

                        Song updatedOriginalSong = mapper.treeToValue(originalSongData, Song.class);

                        MediaStorage.updateMedia(updatedOriginalSong);

                        // Modify a song that already has saved changes
                        Song savedSong = MediaStorage.getSongById(
                                        "SONG_4qPNDBW1i3p13qLCt0Ki3A");

                        com.fasterxml.jackson.databind.node.ObjectNode savedSongData = mapper.valueToTree(savedSong);

                        savedSongData.put("title", "Updated Saved Song");

                        Song updatedSavedSong = mapper.treeToValue(savedSongData, Song.class);

                        MediaStorage.updateMedia(updatedSavedSong);

                        // Modify a previously saved book
                        Book updatedBook = new Book(
                                        "BOOK_PERSISTENCE_TEST",
                                        "Updated Saved Book",
                                        List.of("Test Author"),
                                        List.of("Fantasy", "Adventure"),
                                        2026,
                                        400,
                                        null,
                                        null);

                        MediaStorage.updateMedia(updatedBook);

                        // Modify a previously saved movie
                        Movie updatedMovie = new Movie(
                                        "MOVIE_PERSISTENCE_TEST",
                                        "Updated Saved Movie",
                                        List.of("Test Director"),
                                        List.of("Action", "Adventure"),
                                        2026,
                                        150,
                                        "PG-13");

                        MediaStorage.updateMedia(updatedMovie);

                        // Verify all modifications were permanently saved
                        verifySavedMedia(
                                        testDirectory.resolve("songs_changes.json"),
                                        updatedOriginalSong,
                                        4);

                        verifySavedMedia(
                                        testDirectory.resolve("songs_changes.json"),
                                        updatedSavedSong,
                                        4);

                        verifySavedMedia(
                                        testDirectory.resolve("books_changes.json"),
                                        updatedBook,
                                        2);

                        verifySavedMedia(
                                        testDirectory.resolve("movies_changes.json"),
                                        updatedMovie,
                                        2);

                        // Verify master catalog sizes remain unchanged
                        System.out.println();
                        System.out.println("Catalog Integrity Test");
                        System.out.println("------------------------------");

                        System.out.println("Song count unchanged: "
                                        + (MediaStorage.loadSongs().size() == originalSongCount));

                        System.out.println("Book count unchanged: "
                                        + (MediaStorage.loadBooks().size() == originalBookCount));

                        System.out.println("Movie count unchanged: "
                                        + (MediaStorage.loadMovies().size() == originalMovieCount));

                        // Verify HashMap indexes reference updated objects
                        System.out.println("Original song index updated: "
                                        + (MediaStorage.getMediaById(
                                                        updatedOriginalSong.getMediaId()) == updatedOriginalSong));

                        System.out.println("Saved song index updated: "
                                        + (MediaStorage.getMediaById(
                                                        updatedSavedSong.getMediaId()) == updatedSavedSong));

                        System.out.println("Book index updated: "
                                        + (MediaStorage.getMediaById(
                                                        updatedBook.getMediaId()) == updatedBook));

                        System.out.println("Movie index updated: "
                                        + (MediaStorage.getMediaById(
                                                        updatedMovie.getMediaId()) == updatedMovie));

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to test permanent modifications.", e);
                }
        }

        // Verifies that a media record and its attributes exist in a JSON file
        private static void verifySavedMedia(
                        Path file,
                        Media media,
                        int expectedCount) {

                ObjectMapper mapper = new ObjectMapper();

                try {

                        // Read the actual JSON file from disk
                        JsonNode records = mapper.readTree(file.toFile());

                        JsonNode expectedRecord = mapper.valueToTree(media);

                        int matchingRecords = 0;
                        boolean attributesMatch = false;

                        // Locate the saved record using its unique media ID
                        for (JsonNode record : records) {

                                if (record.path("mediaId").asText()
                                                .equals(media.getMediaId())) {

                                        matchingRecords++;

                                        attributesMatch = record.equals(expectedRecord);
                                }
                        }

                        System.out.println();
                        System.out.println("File: " + file.getFileName());
                        System.out.println("Media: " + media.getTitle());

                        System.out.println("Valid JSON array: "
                                        + records.isArray());

                        System.out.println("Correct saved record count: "
                                        + (records.size() == expectedCount));

                        System.out.println("Exactly one matching record: "
                                        + (matchingRecords == 1));

                        System.out.println("All saved attributes match: "
                                        + attributesMatch);

                        // Stop the test if any verification fails
                        if (!records.isArray()
                                        || records.size() != expectedCount
                                        || matchingRecords != 1
                                        || !attributesMatch) {

                                throw new IllegalStateException(
                                                "Saved media verification failed.");
                        }

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to verify " + file.getFileName(), e);
                }
        }

        // Tests permanent saving of newly created media
        private static void testPermanentAdditions(Path testDirectory) {

                System.out.println();
                System.out.println("Permanent Media Addition Test");
                System.out.println("------------------------------");

                // Create new media through the production storage methods
                Song song = MediaStorage.createSong(
                                "Permanent Test Song",
                                List.of("Test Artist"),
                                List.of("Rock"));

                Book book = MediaStorage.createBook(
                                "Permanent Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy"),
                                2026,
                                250,
                                null);

                Movie movie = MediaStorage.createMovie(
                                "Permanent Test Movie",
                                List.of("Test Director"),
                                List.of("Action"),
                                2026,
                                120,
                                "PG-13");

                // Verify that newly created records were saved to disk
                verifySavedMedia(
                                testDirectory.resolve("songs_changes.json"),
                                song,
                                3);

                verifySavedMedia(
                                testDirectory.resolve("books_changes.json"),
                                book,
                                2);

                verifySavedMedia(
                                testDirectory.resolve("movies_changes.json"),
                                movie,
                                2);

                // Verify previously saved records were not lost
                verifySavedMedia(
                                testDirectory.resolve("songs_changes.json"),
                                MediaStorage.getSongById("SONG_PERSISTENCE_TEST"),
                                3);

                verifySavedMedia(
                                testDirectory.resolve("songs_changes.json"),
                                MediaStorage.getSongById(
                                                "SONG_4qPNDBW1i3p13qLCt0Ki3A"),
                                3);

                verifySavedMedia(
                                testDirectory.resolve("books_changes.json"),
                                MediaStorage.getBookById("BOOK_PERSISTENCE_TEST"),
                                2);

                verifySavedMedia(
                                testDirectory.resolve("movies_changes.json"),
                                MediaStorage.getMovieById("MOVIE_PERSISTENCE_TEST"),
                                2);
        }

        // Tests whether saved modifications replace existing media records
        private static void testSavedModifications() {

                System.out.println();
                System.out.println("Saved Media Modification Test");
                System.out.println("------------------------------");

                String originalId = "SONG_4qPNDBW1i3p13qLCt0Ki3A";

                Song modifiedSong = MediaStorage.getSongById(originalId);

                System.out.println("Modified song found: "
                                + (modifiedSong != null));

                System.out.println("Modified title loaded: "
                                + (modifiedSong != null
                                                && modifiedSong.getTitle().equals("Modified Test Song")));

                System.out.println("Original ID preserved: "
                                + (modifiedSong != null
                                                && modifiedSong.getMediaId().equals(originalId)));

                System.out.println("Original artists preserved: "
                                + (modifiedSong != null
                                                && modifiedSong.getArtists().equals(
                                                                List.of("Ben Woodward"))));

                System.out.println("Original genres preserved: "
                                + (modifiedSong != null
                                                && modifiedSong.getGenres().equals(
                                                                List.of("acoustic", "chill"))));

                System.out.println("Original popularity preserved: "
                                + (modifiedSong != null
                                                && modifiedSong.getPopularity().equals(List.of(55))));

                // Count occurrences of the modified media ID
                long matchingRecords = MediaStorage.loadSongs()
                                .stream()
                                .filter(song -> song.getMediaId().equals(originalId))
                                .count();

                System.out.println("No duplicate records: "
                                + (matchingRecords == 1));

                System.out.println("Correct total catalog count: "
                                + (MediaStorage.loadSongs().size() == 89741));

                System.out.println("Universal lookup updated: "
                                + (modifiedSong != null
                                                && MediaStorage.getMediaById(originalId) == modifiedSong));
        }

        // Tests loading previously saved media additions
        private static void testSavedAdditions() {

                System.out.println();
                System.out.println("Saved Media Addition Test");
                System.out.println("------------------------------");

                // Load catalogs with previously saved additions
                List<Song> songs = MediaStorage.loadSongs();
                List<Book> books = MediaStorage.loadBooks();
                List<Movie> movies = MediaStorage.loadMovies();

                // Verify merged catalog sizes
                System.out.println("Song count: " + songs.size());
                System.out.println("Book count: " + books.size());
                System.out.println("Movie count: " + movies.size());

                System.out.println("Correct song count: "
                                + (songs.size() == 89741));

                System.out.println("Correct book count: "
                                + (books.size() == 1));

                System.out.println("Correct movie count: "
                                + (movies.size() == 1));

                // Retrieve previously saved media through HashMap indexes
                Song savedSong = MediaStorage.getSongById(
                                "SONG_PERSISTENCE_TEST");

                Book savedBook = MediaStorage.getBookById(
                                "BOOK_PERSISTENCE_TEST");

                Movie savedMovie = MediaStorage.getMovieById(
                                "MOVIE_PERSISTENCE_TEST");

                // Verify successful retrieval
                System.out.println("Saved song found: "
                                + (savedSong != null));

                System.out.println("Saved book found: "
                                + (savedBook != null));

                System.out.println("Saved movie found: "
                                + (savedMovie != null));

                // Verify saved attributes
                System.out.println("Saved song title correct: "
                                + (savedSong != null
                                                && savedSong.getTitle().equals("Saved Test Song")));

                System.out.println("Saved book title correct: "
                                + (savedBook != null
                                                && savedBook.getTitle().equals("Saved Test Book")));

                System.out.println("Saved movie title correct: "
                                + (savedMovie != null
                                                && savedMovie.getTitle().equals("Saved Test Movie")));

                // Verify universal media retrieval
                System.out.println("Universal song lookup: "
                                + (savedSong != null
                                                && MediaStorage.getMediaById(
                                                                "SONG_PERSISTENCE_TEST") == savedSong));

                System.out.println("Universal book lookup: "
                                + (savedBook != null
                                                && MediaStorage.getMediaById(
                                                                "BOOK_PERSISTENCE_TEST") == savedBook));

                System.out.println("Universal movie lookup: "
                                + (savedMovie != null
                                                && MediaStorage.getMediaById(
                                                                "MOVIE_PERSISTENCE_TEST") == savedMovie));

                // Verify original catalog records remain accessible
                System.out.println("Original song preserved: "
                                + (MediaStorage.getSongById(
                                                "SONG_4qPNDBW1i3p13qLCt0Ki3A") != null));
        }

        // Creates sample JSON files containing previously saved media changes
        private static void createSampleChanges(Path testDirectory) {

                ObjectMapper mapper = new ObjectMapper();

                // Create a modified copy of an existing Spotify song
                Song modifiedSong;

                try {

                        List<Song> originalSongs = mapper.readValue(
                                        new java.io.File("data/songs.json"),
                                        new com.fasterxml.jackson.core.type.TypeReference<List<Song>>() {
                                        });

                        Song originalSong = originalSongs.get(0);

                        // Preserve all original attributes except the title
                        com.fasterxml.jackson.databind.node.ObjectNode songData = mapper.valueToTree(originalSong);

                        songData.put("title", "Modified Test Song");

                        modifiedSong = mapper.treeToValue(songData, Song.class);

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to prepare modified song.", e);
                }

                Song newSong = new Song(
                                "SONG_PERSISTENCE_TEST",
                                "Saved Test Song",
                                List.of("Test Artist"),
                                List.of("Rock", "Pop"));

                Book newBook = new Book(
                                "BOOK_PERSISTENCE_TEST",
                                "Saved Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy"),
                                2026,
                                300,
                                null,
                                null);

                Movie newMovie = new Movie(
                                "MOVIE_PERSISTENCE_TEST",
                                "Saved Test Movie",
                                List.of("Test Director"),
                                List.of("Action"),
                                2026,
                                120,
                                "PG-13");

                try {

                        mapper.writerWithDefaultPrettyPrinter().writeValue(
                                        testDirectory.resolve("songs_changes.json").toFile(),
                                        List.of(newSong, modifiedSong));

                        // Create sample book changes file
                        mapper.writerWithDefaultPrettyPrinter().writeValue(
                                        testDirectory.resolve("books_changes.json").toFile(),
                                        List.of(newBook));

                        // Create sample movie changes file
                        mapper.writerWithDefaultPrettyPrinter().writeValue(
                                        testDirectory.resolve("movies_changes.json").toFile(),
                                        List.of(newMovie));

                        System.out.println(
                                        "Sample change files created successfully.");

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to create sample change files.", e);
                }
        }

        // Creates an isolated directory for persistence testing
        private static Path configureTestEnvironment() {

                try {

                        Path testDirectory = Files.createTempDirectory("mediamates-persistence-");

                        // Schedule temporary directory for deletion
                        testDirectory.toFile().deleteOnExit();

                        // Schedule temporary JSON files for deletion
                        testDirectory.resolve("songs_changes.json")
                                        .toFile().deleteOnExit();

                        testDirectory.resolve("books_changes.json")
                                        .toFile().deleteOnExit();

                        testDirectory.resolve("movies_changes.json")
                                        .toFile().deleteOnExit();

                        // Configure storage before Singleton initialization
                        System.setProperty(
                                        "mediamates.changesDirectory",
                                        testDirectory.toAbsolutePath().toString());

                        return testDirectory;

                } catch (IOException e) {

                        throw new RuntimeException(
                                        "Failed to create persistence test environment.", e);
                }
        }
}