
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

public class MediaStorageTest {

        public static void main(String[] args) {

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
    List.of("Rock", "Pop")
);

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
        + (MediaStorage.loadSongs().size()
        == songCountBeforeAddition + 1));

System.out.println("Song found by ID: "
        + (MediaStorage.getSongById(manualSongId) == manualSong));

System.out.println("Universal lookup successful: "
        + (MediaStorage.getMediaById(manualSongId) == manualSong));

System.out.println("Final song count: "
        + MediaStorage.loadSongs().size());
        }
}
