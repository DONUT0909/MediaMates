
package manager;

import com.fasterxml.jackson.databind.JsonNode;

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

        JsonNode songs = storage.loadSongs();

        System.gc();

        long memoryAfter = runtime.totalMemory()
                - runtime.freeMemory();

        double memoryUsed = (memoryAfter - memoryBefore)
                / (1024.0 * 1024.0);

        long endTime = System.nanoTime();

        double initialLoadTime = (endTime - startTime) / 1_000_000.0;

        // Measure cached loading time
        startTime = System.nanoTime();

        JsonNode cachedSongs = storage.loadSongs();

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

        JsonNode firstSong = songs.get(0);

        System.out.println("First song:");
        System.out.println("Title: " + firstSong.get("title").asText());
        System.out.println("Artists: " + firstSong.get("artists"));
        System.out.println("Genres: " + firstSong.get("genres"));
        System.out.println("Popularity: " + firstSong.get("popularity"));
        System.out.println("Media ID: " + firstSong.get("mediaId"));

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
