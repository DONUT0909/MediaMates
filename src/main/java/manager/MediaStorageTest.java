
package manager;

import java.util.List;
import model.Song;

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
        }
}
