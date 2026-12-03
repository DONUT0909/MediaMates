package manager;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import model.Song;
import model.Book;
import model.Movie;

import model.MediaType;
import model.Media;
import java.util.ArrayList;

public class MediaStorage {

    private static final MediaStorage instance = new MediaStorage();

    private final ObjectMapper mapper;

    // JSON file locations
    private final File songsFile;
    private final File moviesFile;
    private final File booksFile;

    // Cached media catalogs
    private List<Song> songs;
    private List<Book> books;
    private List<Movie> movies;

    // Media ID indexes
    private Map<String, Song> songIndex;
    private Map<String, Book> bookIndex;
    private Map<String, Movie> movieIndex;

    private MediaStorage() {
        mapper = new ObjectMapper();

        songsFile = new File("data/songs.json");
        moviesFile = new File("data/movies.json");
        booksFile = new File("data/books.json");
    }

    public static MediaStorage getInstance() {
        return instance;
    }

    // Load song catalog
    public static List<Song> loadSongs() {

        if (instance.songs == null) {

            instance.songs = instance.loadCatalog(
                instance.songsFile,
                new TypeReference<List<Song>>() {}
            );

            instance.songIndex = new HashMap<>();

            for (Song song : instance.songs) {
                instance.songIndex.put(song.getMediaId(), song);
            }
        }

        return instance.songs;
    }

    // Load book catalog
    public static List<Book> loadBooks() {

        if (instance.books == null) {

            instance.books = instance.loadCatalog(
                instance.booksFile,
                new TypeReference<List<Book>>() {}
            );

            instance.bookIndex = new HashMap<>();

            for (Book book : instance.books) {
                instance.bookIndex.put(book.getMediaId(), book);
            }
        }

        return instance.books;
    }

    // Load movie catalog
    public static List<Movie> loadMovies() {

        if (instance.movies == null) {

            instance.movies = instance.loadCatalog(
                instance.moviesFile,
                new TypeReference<List<Movie>>() {}
            );

            instance.movieIndex = new HashMap<>();

            for (Movie movie : instance.movies) {
                instance.movieIndex.put(movie.getMediaId(), movie);
            }
        }

        return instance.movies;
    }

    // Song ID lookup
    public static Song getSongById(String mediaId) {
        loadSongs();
        return instance.songIndex.get(mediaId);
    }

    // Book ID lookup
    public static Book getBookById(String mediaId) {
        loadBooks();
        return instance.bookIndex.get(mediaId);
    }

    // Movie ID lookup
    public static Movie getMovieById(String mediaId) {
        loadMovies();
        return instance.movieIndex.get(mediaId);
    }

    public static Media getMediaById(String mediaId) {

    if (mediaId == null || mediaId.isBlank()) {
        return null;
    }

    if (mediaId.startsWith("SONG_")) {
        return getSongById(mediaId);
    }

    if (mediaId.startsWith("BOOK_")) {
        return getBookById(mediaId);
    }

    if (mediaId.startsWith("MOVIE_")) {
        return getMovieById(mediaId);
    }

    return null;
}

public static ArrayList<Media> getMediaByType(MediaType mediaType) {

    if (mediaType == null) {
        return new ArrayList<>();
    }

    switch (mediaType) {

        case SONG:
            return new ArrayList<>(loadSongs());

        case BOOK:
            return new ArrayList<>(loadBooks());

        case MOVIE:
            return new ArrayList<>(loadMovies());

        default:
            return new ArrayList<>();
    }
}

    // Generic JSON catalog loader
    private <T> List<T> loadCatalog(
            File file,
            TypeReference<List<T>> type) {

        try {

            List<T> catalog = mapper.readValue(file, type);

            if (catalog == null) {
                throw new IllegalStateException(
                    file.getName() + " must contain an array."
                );
            }

            return List.copyOf(catalog);

        } catch (IOException e) {

            throw new RuntimeException(
                "Failed to load " + file.getName(), e
            );
        }
    }
}