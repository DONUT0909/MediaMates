
package manager;

import java.util.List;
import model.Song;
import model.Book;
import model.Movie;
import model.MediaType;
import model.Media;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import model.MediaValidation;
import java.util.Arrays;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class MediaStorageTest {

        public static void main(String[] args) {
                // Configure isolated storage before initializing MediaStorage
                configureTestEnvironment();

                MediaStorage storage = MediaStorage.getInstance();
                MediaStorage secondStorage = MediaStorage.getInstance();
                System.out.println(storage == secondStorage);
                Runtime runtime = Runtime.getRuntime();

                System.gc();

                long memoryBefore = runtime.totalMemory()
                                - runtime.freeMemory();

                // Measure initial loading time
                long startTime = System.nanoTime();

                List<Song> songs = MediaStorage.loadSongs();

                long endTime = System.nanoTime();

                double initialLoadTime = (endTime - startTime) / 1_000_000.0;

                System.gc();

                long memoryAfter = runtime.totalMemory()
                                - runtime.freeMemory();

                double memoryUsed = (memoryAfter - memoryBefore)
                                / (1024.0 * 1024.0);

                // Measure cached loading time
                startTime = System.nanoTime();

                List<Song> cachedSongs = MediaStorage.loadSongs();

                endTime = System.nanoTime();

                double cachedLoadTime = (endTime - startTime) / 1_000_000.0;

                // Display performance results
                System.out.println("Performance Test");
                System.out.println("------------------------------");
                System.out.println("Initial load: " + initialLoadTime + " ms");
                System.out.println("Cached load: " + cachedLoadTime + " ms");
                System.out.println("Same object: " + (songs == cachedSongs));
                System.out.println();

                System.out.println("Media Storage Test");
                System.out.println("------------------------------");
                System.out.println("Total songs loaded: " + songs.size());

                Song firstSong = songs.get(0);

                System.out.println("First song:");
                System.out.println("Title: " + firstSong.getTitle());
                System.out.println("Artists: " + firstSong.getArtists());
                System.out.println("Genres: " + firstSong.getGenres());
                System.out.println("Popularity: " + firstSong.getPopularity());
                System.out.println("Media ID: " + firstSong.getMediaId());
                System.out.println("Media Type: " + firstSong.getType());

                // HashMap lookup test
                System.out.println();
                System.out.println("HashMap Test");
                System.out.println("------------------------------");

                startTime = System.nanoTime();

                Song foundSong = MediaStorage.getSongById(firstSong.getMediaId());

                endTime = System.nanoTime();

                double lookupTime = (endTime - startTime) / 1_000_000.0;

                System.out.println("Lookup time: " + lookupTime + " ms");
                System.out.println("Song found: " + (foundSong != null));
                System.out.println("Same object: " + (firstSong == foundSong));
                System.out.println("Missing ID test: "
                                + (MediaStorage.getSongById("INVALID_ID") == null));

                System.out.println();

                System.out.println("Memory Test");
                System.out.println("------------------------------");

                System.out.println("Memory before: "
                                + memoryBefore / (1024.0 * 1024.0) + " MiB");

                System.out.println("Memory after: "
                                + memoryAfter / (1024.0 * 1024.0) + " MiB");

                System.out.println("Catalog memory usage: "
                                + memoryUsed + " MiB");

                System.out.println("Maximum JVM heap: "
                                + runtime.maxMemory() / (1024.0 * 1024.0) + " MiB");

                System.out.println();

                System.out.println();
                System.out.println("Book Storage Test");
                System.out.println("------------------------------");

                List<Book> books = MediaStorage.loadBooks();

                System.out.println("Total books loaded: " + books.size());
                System.out.println("Same cached object: "
                                + (books == MediaStorage.loadBooks()));
                System.out.println("Missing ID test: "
                                + (MediaStorage.getBookById("INVALID_ID") == null));

                System.out.println();
                System.out.println("Movie Storage Test");
                System.out.println("------------------------------");

                List<Movie> movies = MediaStorage.loadMovies();

                System.out.println("Total movies loaded: " + movies.size());
                System.out.println("Same cached object: "
                                + (movies == MediaStorage.loadMovies()));
                System.out.println("Missing ID test: "
                                + (MediaStorage.getMovieById("INVALID_ID") == null));

                System.out.println();
                System.out.println("Universal Media Lookup Test");
                System.out.println("------------------------------");

                Media foundMedia = MediaStorage.getMediaById(firstSong.getMediaId());

                System.out.println("Media found: " + (foundMedia != null));
                System.out.println("Same object: " + (foundMedia == firstSong));
                System.out.println("Title: " + foundMedia.getTitle());
                System.out.println("Genres: " + foundMedia.getGenres());
                System.out.println("Media type: " + foundMedia.getType());

                System.out.println("Missing song ID: "
                                + (MediaStorage.getMediaById("SONG_INVALID") == null));

                System.out.println("Missing book ID: "
                                + (MediaStorage.getMediaById("BOOK_INVALID") == null));

                System.out.println("Missing movie ID: "
                                + (MediaStorage.getMediaById("MOVIE_INVALID") == null));

                System.out.println("Invalid prefix: "
                                + (MediaStorage.getMediaById("INVALID_ID") == null));

                System.out.println("Null ID: "
                                + (MediaStorage.getMediaById(null) == null));

                System.out.println("Empty ID: "
                                + (MediaStorage.getMediaById("") == null));

                System.out.println();
                System.out.println("Media Type Retrieval Test");
                System.out.println("------------------------------");

                ArrayList<Media> workingSongs = MediaStorage.getMediaByType(MediaType.SONG);

                System.out.println("Working song count: " + workingSongs.size());

                System.out.println("Same song object: "
                                + (workingSongs.get(0) == firstSong));

                // Remove a song from the working list only
                workingSongs.remove(0);

                System.out.println("Modified working count: "
                                + workingSongs.size());

                System.out.println("Master catalog count: "
                                + MediaStorage.loadSongs().size());

                System.out.println("Master catalog unaffected: "
                                + (MediaStorage.loadSongs().size() == 89740));

                System.out.println("Original song still indexed: "
                                + (MediaStorage.getSongById(firstSong.getMediaId()) == firstSong));

                System.out.println("Book count: "
                                + MediaStorage.getMediaByType(MediaType.BOOK).size());

                System.out.println("Movie count: "
                                + MediaStorage.getMediaByType(MediaType.MOVIE).size());

                System.out.println("Null type test: "
                                + MediaStorage.getMediaByType(null).isEmpty());

                System.out.println();
                System.out.println("Media ID Generation Test");
                System.out.println("------------------------------");

                String songId = MediaStorage.generateMediaId(MediaType.SONG);
                String bookId = MediaStorage.generateMediaId(MediaType.BOOK);
                String movieId = MediaStorage.generateMediaId(MediaType.MOVIE);

                System.out.println("Generated song ID: " + songId);
                System.out.println("Generated book ID: " + bookId);
                System.out.println("Generated movie ID: " + movieId);

                System.out.println("Valid song prefix: "
                                + songId.startsWith("SONG_"));

                System.out.println("Valid book prefix: "
                                + bookId.startsWith("BOOK_"));

                System.out.println("Valid movie prefix: "
                                + movieId.startsWith("MOVIE_"));

                System.out.println("Song ID available: "
                                + (MediaStorage.getMediaById(songId) == null));

                System.out.println("Book ID available: "
                                + (MediaStorage.getMediaById(bookId) == null));

                System.out.println("Movie ID available: "
                                + (MediaStorage.getMediaById(movieId) == null));

                // Generate 10,000 IDs to test for duplicates
                Set<String> generatedIds = new HashSet<>();

                for (int i = 0; i < 10000; i++) {
                        generatedIds.add(
                                        MediaStorage.generateMediaId(MediaType.SONG));
                }

                System.out.println("IDs generated: 10000");
                System.out.println("Unique IDs: " + generatedIds.size());
                System.out.println("No duplicates: "
                                + (generatedIds.size() == 10000));

                // Test invalid input
                try {
                        MediaStorage.generateMediaId(null);
                        System.out.println("Null type rejected: false");
                } catch (IllegalArgumentException e) {
                        System.out.println("Null type rejected: true");
                }

                System.out.println();
                System.out.println("Catalog Protection Test");
                System.out.println("------------------------------");

                int originalCount = MediaStorage.loadSongs().size();

                // Attempt to remove directly from master catalog
                try {
                        MediaStorage.loadSongs().remove(0);

                        System.out.println("Direct removal blocked: false");

                } catch (UnsupportedOperationException e) {

                        System.out.println("Direct removal blocked: true");
                }

                // Attempt to add directly to master catalog
                try {
                        MediaStorage.loadSongs().add(firstSong);

                        System.out.println("Direct addition blocked: false");

                } catch (UnsupportedOperationException e) {

                        System.out.println("Direct addition blocked: true");
                }

                // Attempt to replace directly in master catalog
                try {
                        MediaStorage.loadSongs().set(0, firstSong);

                        System.out.println("Direct replacement blocked: false");

                } catch (UnsupportedOperationException e) {

                        System.out.println("Direct replacement blocked: true");
                }

                System.out.println("Master catalog unchanged: "
                                + (MediaStorage.loadSongs().size() == originalCount));

                System.out.println("Original song still indexed: "
                                + (MediaStorage.getSongById(firstSong.getMediaId()) == firstSong));

                System.out.println();
                System.out.println("Media Addition Test");
                System.out.println("------------------------------");

                List<Book> bookView = MediaStorage.loadBooks();
                int originalBookCount = bookView.size();

                String newBookId = MediaStorage.generateMediaId(MediaType.BOOK);

                Book newBook = new Book(
                                newBookId,
                                "Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy", "Adventure"),
                                2026,
                                250,
                                null,
                                null);

                // Add book to master catalog
                MediaStorage.addMedia(newBook);

                System.out.println("Original book count: " + originalBookCount);

                System.out.println("Updated book count: "
                                + MediaStorage.loadBooks().size());

                System.out.println("Book added successfully: "
                                + (MediaStorage.loadBooks().size() == originalBookCount + 1));

                System.out.println("Existing view updated: "
                                + (bookView.size() == originalBookCount + 1));

                System.out.println("Book found by ID: "
                                + (MediaStorage.getBookById(newBookId) == newBook));

                System.out.println("Universal lookup successful: "
                                + (MediaStorage.getMediaById(newBookId) == newBook));

                // Attempt duplicate insertion
                try {
                        MediaStorage.addMedia(newBook);
                        System.out.println("Duplicate ID rejected: false");

                } catch (IllegalArgumentException e) {
                        System.out.println("Duplicate ID rejected: true");
                }

                // Attempt null insertion
                try {
                        MediaStorage.addMedia(null);
                        System.out.println("Null media rejected: false");

                } catch (IllegalArgumentException e) {
                        System.out.println("Null media rejected: true");
                }

                System.out.println("Final book count correct: "
                                + (MediaStorage.loadBooks().size() == originalBookCount + 1));

                System.out.println();
                System.out.println("Media Update Test");
                System.out.println("------------------------------");

                int bookCountBeforeUpdate = MediaStorage.loadBooks().size();

                // Create an updated version using the original ID
                Book updatedBook = new Book(
                                newBookId,
                                "Updated Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy", "Adventure", "Mystery"),
                                2026,
                                300,
                                null,
                                null);

                // Update existing media
                MediaStorage.updateMedia(updatedBook);

                Book retrievedBook = MediaStorage.getBookById(newBookId);

                System.out.println("Original title: " + newBook.getTitle());

                System.out.println("Updated title: " + retrievedBook.getTitle());

                System.out.println("Updated genres: " + retrievedBook.getGenres());

                System.out.println("Updated page count: "
                                + retrievedBook.getPageCount());

                System.out.println("Media ID preserved: "
                                + newBookId.equals(retrievedBook.getMediaId()));

                System.out.println("Catalog count unchanged: "
                                + (MediaStorage.loadBooks().size() == bookCountBeforeUpdate));

                System.out.println("HashMap updated: "
                                + (retrievedBook == updatedBook));

                System.out.println("Master catalog updated: "
                                + MediaStorage.loadBooks().contains(updatedBook));

                System.out.println("Old object replaced: "
                                + !MediaStorage.loadBooks().contains(newBook));

                System.out.println("Universal lookup updated: "
                                + (MediaStorage.getMediaById(newBookId) == updatedBook));

                // Attempt to update nonexistent media
                Book nonexistentBook = new Book(
                                MediaStorage.generateMediaId(MediaType.BOOK),
                                "Nonexistent Book",
                                List.of("Test Author"),
                                List.of("Fantasy"),
                                2026,
                                100,
                                null,
                                null);

                try {
                        MediaStorage.updateMedia(nonexistentBook);
                        System.out.println("Missing ID rejected: false");

                } catch (IllegalArgumentException e) {
                        System.out.println("Missing ID rejected: true");
                }

                // Attempt null update
                try {
                        MediaStorage.updateMedia(null);
                        System.out.println("Null update rejected: false");

                } catch (IllegalArgumentException e) {
                        System.out.println("Null update rejected: true");
                }

                System.out.println("Final catalog count correct: "
                                + (MediaStorage.loadBooks().size() == bookCountBeforeUpdate));

                // Tests manual song creation without Spotify metadata
                System.out.println();
                System.out.println("Manual Song Creation Test");
                System.out.println("------------------------------");

                String manualSongId = MediaStorage.generateMediaId(MediaType.SONG);

                Song manualSong = new Song(
                                manualSongId,
                                "Test Song",
                                List.of("Test Artist"),
                                List.of("Rock", "Pop"));

                System.out.println("Media ID: " + manualSong.getMediaId());
                System.out.println("Title: " + manualSong.getTitle());
                System.out.println("Artists: " + manualSong.getArtists());
                System.out.println("Genres: " + manualSong.getGenres());
                System.out.println("Media type: " + manualSong.getType());

                // Verify missing optional metadata
                System.out.println("Track ID absent: "
                                + (manualSong.getTrackId() == null));

                System.out.println("Album absent: "
                                + (manualSong.getAlbumName() == null));

                System.out.println("Duration absent: "
                                + (manualSong.getDurationMs() == null));

                System.out.println("Explicit status absent: "
                                + (manualSong.isExplicit() == null));

                System.out.println("Audio metadata absent: "
                                + (manualSong.getEnergy() == null
                                                && manualSong.getDanceability() == null
                                                && manualSong.getTempo() == null));

                System.out.println("Popularity empty: "
                                + manualSong.getPopularity().isEmpty());

                System.out.println("Source indices empty: "
                                + manualSong.getSourceIndices().isEmpty());

                System.out.println("Source records empty: "
                                + manualSong.getSourceRecords().isEmpty());

                // Verify catalog addition and indexed retrieval
                int songCountBeforeAddition = MediaStorage.loadSongs().size();

                MediaStorage.addMedia(manualSong);

                System.out.println("Song added successfully: "
                                + (MediaStorage.loadSongs().size() == songCountBeforeAddition + 1));

                System.out.println("Song found by ID: "
                                + (MediaStorage.getSongById(manualSongId) == manualSong));

                System.out.println("Universal lookup successful: "
                                + (MediaStorage.getMediaById(manualSongId) == manualSong));

                System.out.println("Final song count: "
                                + MediaStorage.loadSongs().size());

                // Tests rejection of invalid song attributes
                System.out.println();
                System.out.println("Song Validation Test");
                System.out.println("------------------------------");

                testInvalidInput("Blank title rejected", () -> new Song("SONG_TEST", "",
                                List.of("Test Artist"), List.of("Rock")));

                testInvalidInput("Null title rejected", () -> new Song("SONG_TEST", null,
                                List.of("Test Artist"), List.of("Rock")));

                testInvalidInput("Empty artist list rejected", () -> new Song("SONG_TEST", "Test Song",
                                List.of(), List.of("Rock")));

                testInvalidInput("Blank artist rejected", () -> new Song("SONG_TEST", "Test Song",
                                List.of(""), List.of("Rock")));

                testInvalidInput("Empty genre list rejected", () -> new Song("SONG_TEST", "Test Song",
                                List.of("Test Artist"), List.of()));

                testInvalidInput("Blank genre rejected", () -> new Song("SONG_TEST", "Test Song",
                                List.of("Test Artist"), List.of(" ")));

                testInvalidInput("Incorrect media ID prefix rejected", () -> new Song("BOOK_TEST", "Test Song",
                                List.of("Test Artist"), List.of("Rock")));

                testInvalidInput("Null media ID rejected", () -> new Song(null, "Test Song",
                                List.of("Test Artist"), List.of("Rock")));

                // Tests rejection of invalid book attributes
                System.out.println();
                System.out.println("Book Validation Test");
                System.out.println("------------------------------");

                testInvalidInput("Blank book title rejected", () -> new Book("BOOK_TEST", "",
                                List.of("Test Author"), List.of("Fantasy"),
                                2026, 250, null, null));

                testInvalidInput("Empty author list rejected", () -> new Book("BOOK_TEST", "Test Book",
                                List.of(), List.of("Fantasy"),
                                2026, 250, null, null));

                testInvalidInput("Blank author rejected", () -> new Book("BOOK_TEST", "Test Book",
                                List.of(" "), List.of("Fantasy"),
                                2026, 250, null, null));

                testInvalidInput("Empty book genre list rejected", () -> new Book("BOOK_TEST", "Test Book",
                                List.of("Test Author"), List.of(),
                                2026, 250, null, null));

                testInvalidInput("Incorrect book ID prefix rejected", () -> new Book("SONG_TEST", "Test Book",
                                List.of("Test Author"), List.of("Fantasy"),
                                2026, 250, null, null));

                testInvalidInput("Invalid release year rejected", () -> new Book("BOOK_TEST", "Test Book",
                                List.of("Test Author"), List.of("Fantasy"),
                                0, 250, null, null));

                testInvalidInput("Release year above 9999 rejected", () -> new Book("BOOK_TEST", "Test Book",
                                List.of("Test Author"), List.of("Fantasy"),
                                10000, 250, null, null));

                testInvalidInput("Zero page count rejected", () -> new Book("BOOK_TEST", "Test Book",
                                List.of("Test Author"), List.of("Fantasy"),
                                2026, 0, null, null));

                testInvalidInput("Negative page count rejected", () -> new Book("BOOK_TEST", "Test Book",
                                List.of("Test Author"), List.of("Fantasy"),
                                2026, -100, null, null));

                // Tests book creation with missing optional metadata
                Book minimalBook = new Book(
                                "BOOK_MINIMAL_TEST",
                                "Minimal Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy"),
                                null,
                                null,
                                null,
                                null);

                System.out.println("Optional release year accepted: "
                                + (minimalBook.getReleaseYear() == null));

                System.out.println("Optional page count accepted: "
                                + (minimalBook.getPageCount() == null));

                System.out.println("Optional ISBN accepted: "
                                + (minimalBook.getIsbn() == null));

                System.out.println("Optional average rating accepted: "
                                + (minimalBook.getAverageRating() == null));

                // Tests rejection of invalid movie attributes
                System.out.println();
                System.out.println("Movie Validation Test");
                System.out.println("------------------------------");

                testInvalidInput("Blank movie title rejected", () -> new Movie("MOVIE_TEST", "",
                                List.of("Test Director"), List.of("Action"),
                                2026, 120, null));

                testInvalidInput("Empty director list rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of(), List.of("Action"),
                                2026, 120, null));

                testInvalidInput("Blank director rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of(" "), List.of("Action"),
                                2026, 120, null));

                testInvalidInput("Empty movie genre list rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of("Test Director"), List.of(),
                                2026, 120, null));

                testInvalidInput("Incorrect movie ID prefix rejected", () -> new Movie("BOOK_TEST", "Test Movie",
                                List.of("Test Director"), List.of("Action"),
                                2026, 120, null));

                testInvalidInput("Invalid movie release year rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of("Test Director"), List.of("Action"),
                                0, 120, null));

                testInvalidInput("Movie release year above 9999 rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of("Test Director"), List.of("Action"),
                                10000, 120, null));

                testInvalidInput("Missing movie release year rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of("Test Director"), List.of("Action"),
                                null, 120, null));

                testInvalidInput("Zero movie duration rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of("Test Director"), List.of("Action"),
                                2026, 0, null));

                testInvalidInput("Negative movie duration rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of("Test Director"), List.of("Action"),
                                2026, -120, null));

                testInvalidInput("Missing movie duration rejected", () -> new Movie("MOVIE_TEST", "Test Movie",
                                List.of("Test Director"), List.of("Action"),
                                2026, null, null));

                // Tests valid movie creation without optional metadata
                Movie minimalMovie = new Movie(
                                "MOVIE_MINIMAL_TEST",
                                "Minimal Test Movie",
                                List.of("Test Director"),
                                List.of("Action", "Adventure"),
                                2026,
                                120,
                                null);

                System.out.println("Optional content rating accepted: "
                                + (minimalMovie.getContentRating() == null));

                System.out.println("Multiple movie genres accepted: "
                                + (minimalMovie.getGenres().size() == 2));

                System.out.println("Correct movie type: "
                                + (minimalMovie.getType() == MediaType.MOVIE));

                // Tests rejection of incomplete media identifiers
                System.out.println();
                System.out.println("Media ID Edge Case Test");
                System.out.println("------------------------------");

                testInvalidInput("Song prefix-only ID rejected", () -> new Song("SONG_", "Test Song",
                                List.of("Test Artist"), List.of("Rock")));

                testInvalidInput("Book prefix-only ID rejected", () -> new Book("BOOK_", "Test Book",
                                List.of("Test Author"), List.of("Fantasy"),
                                2026, 250, null, null));

                testInvalidInput("Movie prefix-only ID rejected", () -> new Movie("MOVIE_", "Test Movie",
                                List.of("Test Director"), List.of("Action"),
                                2026, 120, null));

                testInvalidInput("Whitespace-only identifier rejected", () -> new Song("SONG_   ", "Test Song",
                                List.of("Test Artist"), List.of("Rock")));

                testInvalidInput("Empty media ID rejected", () -> new Song("", "Test Song",
                                List.of("Test Artist"), List.of("Rock")));

                testInvalidInput("Whitespace-only media ID rejected", () -> new Song("   ", "Test Song",
                                List.of("Test Artist"), List.of("Rock")));

                // Tests remaining shared validation edge cases
                System.out.println();
                System.out.println("Shared Validation Edge Case Test");
                System.out.println("------------------------------");

                testInvalidInput("Null list rejected", () -> MediaValidation.requireList(null, "Test List"));

                testInvalidInput("Null list element rejected", () -> MediaValidation.requireList(
                                Arrays.asList("Valid Value", null), "Test List"));

                testInvalidInput("Whitespace-only text rejected",
                                () -> MediaValidation.requireText("   ", "Test Text"));

                testInvalidInput("Negative release year rejected", () -> MediaValidation.requireYear(-1));

                testInvalidInput("Null required integer rejected",
                                () -> MediaValidation.requirePositive(null, "Test Number"));

                testInvalidInput("Null media type rejected", () -> MediaValidation.requireMediaId("SONG_TEST", null));

                // Tests valid numerical boundaries
                System.out.println("Minimum release year accepted: "
                                + (MediaValidation.requireYear(1) == 1));

                System.out.println("Maximum release year accepted: "
                                + (MediaValidation.requireYear(9999) == 9999));

                System.out.println("Minimum positive integer accepted: "
                                + (MediaValidation.requirePositive(1, "Test Number") == 1));

                System.out.println("Optional null integer accepted: "
                                + (MediaValidation.optionalPositive(null, "Test Number") == null));

                // Tests defensive copying of mutable lists
                List<String> mutableGenres = new ArrayList<>();
                mutableGenres.add("Rock");

                List<String> validatedGenres = MediaValidation.requireList(mutableGenres, "Genres");

                mutableGenres.add("Pop");

                System.out.println("Original list changes isolated: "
                                + (validatedGenres.size() == 1));

                // Tests protection of validated lists
                try {
                        validatedGenres.add("Jazz");
                        System.out.println("Validated list modification blocked: false");
                } catch (UnsupportedOperationException e) {
                        System.out.println("Validated list modification blocked: true");
                }

                // Tests JSON conversion of existing and manually created media
                System.out.println();
                System.out.println("JSON Round-Trip Test");
                System.out.println("------------------------------");

                System.out.println("Original Spotify Song:");
                testJsonRoundTrip(firstSong, Song.class);

                System.out.println();
                System.out.println("Manually Created Song:");
                testJsonRoundTrip(manualSong, Song.class);

                System.out.println();
                System.out.println("Book:");
                testJsonRoundTrip(updatedBook, Book.class);

                System.out.println();
                System.out.println("Movie:");
                testJsonRoundTrip(minimalMovie, Movie.class);

                // Tests simplified song creation through MediaStorage
                System.out.println();
                System.out.println("Simplified Song Creation Test");
                System.out.println("------------------------------");

                int songCountBeforeCreation = MediaStorage.loadSongs().size();

                Song createdSong = MediaStorage.createSong(
                                "Creation Test Song",
                                List.of("Test Artist"),
                                List.of("Rock", "Alternative"));

                System.out.println("Generated ID: " + createdSong.getMediaId());

                System.out.println("Valid ID prefix: " +
                                createdSong.getMediaId().startsWith("SONG_"));

                System.out.println("Correct title: " +
                                createdSong.getTitle().equals("Creation Test Song"));

                System.out.println("Correct artists: " +
                                createdSong.getArtists().equals(List.of("Test Artist")));

                System.out.println("Correct genres: " +
                                createdSong.getGenres().equals(
                                                List.of("Rock", "Alternative")));

                System.out.println("Correct media type: " +
                                (createdSong.getType() == MediaType.SONG));

                System.out.println("Catalog count increased: " +
                                (MediaStorage.loadSongs().size() == songCountBeforeCreation + 1));

                System.out.println("HashMap lookup successful: " +
                                (MediaStorage.getSongById(
                                                createdSong.getMediaId()) == createdSong));

                System.out.println("Universal lookup successful: " +
                                (MediaStorage.getMediaById(
                                                createdSong.getMediaId()) == createdSong));

                // Tests rejection of invalid song creation
                int songCountBeforeInvalidCreation = MediaStorage.loadSongs().size();

                testInvalidInput("Invalid song creation rejected", () -> MediaStorage.createSong(
                                "",
                                List.of("Test Artist"),
                                List.of("Rock")));

                System.out.println("Catalog unchanged after invalid creation: " +
                                (MediaStorage.loadSongs().size() == songCountBeforeInvalidCreation));

                // Tests simplified book creation through MediaStorage
                System.out.println();
                System.out.println("Simplified Book Creation Test");
                System.out.println("------------------------------");

                int bookCountBeforeCreation = MediaStorage.loadBooks().size();

                Book createdBook = MediaStorage.createBook(
                                "Creation Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy", "Adventure"),
                                2026,
                                350,
                                "9780307474278");

                System.out.println("Generated ID: " + createdBook.getMediaId());

                System.out.println("Valid ID prefix: " +
                                createdBook.getMediaId().startsWith("BOOK_"));

                System.out.println("Correct title: " +
                                createdBook.getTitle().equals("Creation Test Book"));

                System.out.println("Correct authors: " +
                                createdBook.getAuthors().equals(List.of("Test Author")));

                System.out.println("Correct genres: " +
                                createdBook.getGenres().equals(
                                                List.of("Fantasy", "Adventure")));

                System.out.println("Correct release year: " +
                                (createdBook.getReleaseYear() == 2026));

                System.out.println("Correct page count: " +
                                (createdBook.getPageCount() == 350));

                System.out.println("Correct ISBN: " +
                                createdBook.getIsbn().equals("9780307474278"));

                System.out.println("Average rating absent: " +
                                (createdBook.getAverageRating() == null));

                System.out.println("Correct media type: " +
                                (createdBook.getType() == MediaType.BOOK));

                System.out.println("Catalog count increased: " +
                                (MediaStorage.loadBooks().size() == bookCountBeforeCreation + 1));

                System.out.println("HashMap lookup successful: " +
                                (MediaStorage.getBookById(
                                                createdBook.getMediaId()) == createdBook));

                System.out.println("Universal lookup successful: " +
                                (MediaStorage.getMediaById(
                                                createdBook.getMediaId()) == createdBook));

                // Tests book creation without optional attributes
                Book createdMinimalBook = MediaStorage.createBook(
                                "Minimal Creation Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy"),
                                null,
                                null,
                                null);

                System.out.println("Optional release year absent: " +
                                (createdMinimalBook.getReleaseYear() == null));

                System.out.println("Optional page count absent: " +
                                (createdMinimalBook.getPageCount() == null));

                System.out.println("Optional ISBN absent: " +
                                (createdMinimalBook.getIsbn() == null));

                System.out.println("Distinct book IDs: " +
                                !createdBook.getMediaId().equals(
                                                createdMinimalBook.getMediaId()));

                System.out.println("Minimal book indexed: " +
                                (MediaStorage.getBookById(
                                                createdMinimalBook.getMediaId()) == createdMinimalBook));

                System.out.println("Both books added successfully: " +
                                (MediaStorage.loadBooks().size() == bookCountBeforeCreation + 2));

                // Tests rejection of invalid book creation
                int bookCountBeforeInvalidCreation = MediaStorage.loadBooks().size();

                testInvalidInput("Invalid book title rejected", () -> MediaStorage.createBook(
                                "",
                                List.of("Test Author"),
                                List.of("Fantasy"),
                                null,
                                null,
                                null));

                testInvalidInput("Invalid book page count rejected", () -> MediaStorage.createBook(
                                "Invalid Test Book",
                                List.of("Test Author"),
                                List.of("Fantasy"),
                                2026,
                                -100,
                                null));

                System.out.println("Catalog unchanged after invalid creation: " +
                                (MediaStorage.loadBooks().size() == bookCountBeforeInvalidCreation));

                System.out.println("Final book count: " +
                                MediaStorage.loadBooks().size());

                // Tests simplified movie creation through MediaStorage
                System.out.println();
                System.out.println("Simplified Movie Creation Test");
                System.out.println("------------------------------");

                int movieCountBeforeCreation = MediaStorage.loadMovies().size();

                Movie createdMovie = MediaStorage.createMovie(
                                "Creation Test Movie",
                                List.of("Test Director"),
                                List.of("Action", "Adventure"),
                                2026,
                                120,
                                "PG-13");

                System.out.println("Generated ID: " + createdMovie.getMediaId());

                System.out.println("Valid ID prefix: " +
                                createdMovie.getMediaId().startsWith("MOVIE_"));

                System.out.println("Correct title: " +
                                createdMovie.getTitle().equals("Creation Test Movie"));

                System.out.println("Correct directors: " +
                                createdMovie.getDirectors().equals(
                                                List.of("Test Director")));

                System.out.println("Correct genres: " +
                                createdMovie.getGenres().equals(
                                                List.of("Action", "Adventure")));

                System.out.println("Correct release year: " +
                                (createdMovie.getReleaseYear() == 2026));

                System.out.println("Correct duration: " +
                                (createdMovie.getDurationMinutes() == 120));

                System.out.println("Correct content rating: " +
                                createdMovie.getContentRating().equals("PG-13"));

                System.out.println("Correct media type: " +
                                (createdMovie.getType() == MediaType.MOVIE));

                System.out.println("Catalog count increased: " +
                                (MediaStorage.loadMovies().size() == movieCountBeforeCreation + 1));

                System.out.println("HashMap lookup successful: " +
                                (MediaStorage.getMovieById(
                                                createdMovie.getMediaId()) == createdMovie));

                System.out.println("Universal lookup successful: " +
                                (MediaStorage.getMediaById(
                                                createdMovie.getMediaId()) == createdMovie));

                // Tests movie creation without optional content rating
                Movie createdMinimalMovie = MediaStorage.createMovie(
                                "Minimal Creation Test Movie",
                                List.of("Test Director"),
                                List.of("Action"),
                                2026,
                                90,
                                null);

                System.out.println("Optional content rating absent: " +
                                (createdMinimalMovie.getContentRating() == null));

                System.out.println("Distinct movie IDs: " +
                                !createdMovie.getMediaId().equals(
                                                createdMinimalMovie.getMediaId()));

                System.out.println("Minimal movie indexed: " +
                                (MediaStorage.getMovieById(
                                                createdMinimalMovie.getMediaId()) == createdMinimalMovie));

                System.out.println("Both movies added successfully: " +
                                (MediaStorage.loadMovies().size() == movieCountBeforeCreation + 2));

                // Tests rejection of invalid movie creation
                int movieCountBeforeInvalidCreation = MediaStorage.loadMovies().size();

                testInvalidInput("Invalid movie title rejected", () -> MediaStorage.createMovie(
                                "",
                                List.of("Test Director"),
                                List.of("Action"),
                                2026,
                                120,
                                null));

                testInvalidInput("Missing release year rejected", () -> MediaStorage.createMovie(
                                "Invalid Test Movie",
                                List.of("Test Director"),
                                List.of("Action"),
                                null,
                                120,
                                null));

                testInvalidInput("Missing duration rejected", () -> MediaStorage.createMovie(
                                "Invalid Test Movie",
                                List.of("Test Director"),
                                List.of("Action"),
                                2026,
                                null,
                                null));

                testInvalidInput("Negative duration rejected", () -> MediaStorage.createMovie(
                                "Invalid Test Movie",
                                List.of("Test Director"),
                                List.of("Action"),
                                2026,
                                -120,
                                null));

                System.out.println("Catalog unchanged after invalid creation: " +
                                (MediaStorage.loadMovies().size() == movieCountBeforeInvalidCreation));

                System.out.println("Final movie count: " +
                                MediaStorage.loadMovies().size());
        }

        // Creates an isolated temporary directory for media storage testing
        private static void configureTestEnvironment() {
                try {
                        Path testDirectory = Files.createTempDirectory(
                                        "mediamates-test-");

                        // Schedule the temporary directory for deletion
                        testDirectory.toFile().deleteOnExit();

                        // Schedule temporary JSON files for deletion
                        testDirectory.resolve("songs_changes.json")
                                        .toFile().deleteOnExit();

                        testDirectory.resolve("books_changes.json")
                                        .toFile().deleteOnExit();

                        testDirectory.resolve("movies_changes.json")
                                        .toFile().deleteOnExit();

                        // Configure the storage destination before Singleton initialization
                        System.setProperty(
                                        "mediamates.changesDirectory",
                                        testDirectory.toAbsolutePath().toString());

                        System.out.println("Test directory: " + testDirectory);

                } catch (IOException e) {
                        throw new RuntimeException(
                                        "Failed to create testing environment.", e);
                }
        }

        // Tests JSON serialization and deserialization of a media object
        private static <T extends Media> void testJsonRoundTrip(
                        T original, Class<T> mediaClass) {

                ObjectMapper mapper = new ObjectMapper();

                try {
                        // Convert the original object into JSON
                        String json = mapper.writeValueAsString(original);

                        // Reconstruct the object from JSON
                        T restored = mapper.readValue(json, mediaClass);

                        // Compare all serialized attributes
                        boolean matchingData = mapper.readTree(json).equals(
                                        mapper.valueToTree(restored));

                        System.out.println("Media type: " + original.getType());

                        System.out.println("Media ID preserved: "
                                        + original.getMediaId().equals(restored.getMediaId()));

                        System.out.println("All JSON attributes preserved: "
                                        + matchingData);

                        System.out.println("Correct media type: "
                                        + (original.getType() == restored.getType()));

                        System.out.println("Independent object created: "
                                        + (original != restored));

                } catch (JsonProcessingException e) {
                        System.out.println("JSON round-trip failed: "
                                        + e.getMessage());
                }
        }

        // Tests whether an invalid media operation is correctly rejected
        private static void testInvalidInput(
                        String testName, Runnable operation) {

                try {
                        operation.run();
                        System.out.println(testName + ": false");
                } catch (IllegalArgumentException e) {
                        System.out.println(testName + ": true");
                        System.out.println("  Reason: " + e.getMessage());
                }
        }
}