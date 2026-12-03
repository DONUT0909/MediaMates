package manager;

import java.io.File;
import java.io.IOException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import com.fasterxml.jackson.core.type.TypeReference;
import model.Song;
import java.util.HashMap;
import java.util.Map;

public class MediaStorage {
    private static final MediaStorage instance = new MediaStorage();

    private final ObjectMapper mapper;

    // JSON file locations
    private final File songsFile;
    private final File moviesFile;
    private final File booksFile;

    // Cached media catalogs
    // Cached media catalogs
    private List<Song> songs;
    private JsonNode movies;
    private JsonNode books;
    // Media ID indexes
    private Map<String, Song> songIndex;

    private MediaStorage() {
        mapper = new ObjectMapper();
        songsFile = new File("data/songs.json");
        moviesFile = new File("data/movies.json");
        booksFile = new File("data/books.json");
    }

    public static MediaStorage getInstance() {
        return instance;
    }

public static List<Song> loadSongs() {
    if (instance.songs == null) {
        instance.songs = instance.loadCatalog(
                instance.songsFile,
                new TypeReference<List<Song>>() {});

        instance.songIndex = new HashMap<>();

        for (Song song : instance.songs) {
            instance.songIndex.put(song.getMediaId(), song);
        }
    }

    return instance.songs;
}

public static Song getSongById(String mediaId) {
    loadSongs();

    return instance.songIndex.get(mediaId);
}

    public JsonNode loadBooks() {
        if (books == null) {
            books = loadMedia(booksFile);
        }

        return books;
    }

    public JsonNode loadMovies() {
        if (movies == null) {
            movies = loadMedia(moviesFile);
        }

        return movies;
    }

    private JsonNode loadMedia(File file) {

        try {

            JsonNode media = mapper.readTree(file);

            if (media == null || !media.isArray()) {
                throw new IllegalStateException(
                        file.getName() + " must contain an array.");
            }

            return media;

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to load " + file.getName(), e);
        }

    }

    private <T> List<T> loadCatalog(
            File file,
            TypeReference<List<T>> type) {

        try {
            List<T> catalog = mapper.readValue(file, type);

            if (catalog == null) {
                throw new IllegalStateException(
                        file.getName() + " must contain an array.");
            }

            return List.copyOf(catalog);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load " + file.getName(), e);
        }
    }

}