
package manager;

import java.util.List;
import model.Song;
import model.Book;
import model.Movie;
import model.MediaType;
import model.Media;
import java.util.ArrayList;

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
        }
}
