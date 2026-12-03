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

import java.util.UUID;

import java.util.Collections;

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
    // Read-only catalog views
    private List<Song> songsView;
    private List<Book> booksView;
    private List<Movie> moviesView;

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
                    new TypeReference<List<Song>>() {
                    });

            instance.songsView = Collections.unmodifiableList(instance.songs);

            instance.songIndex = new HashMap<>();

            for (Song song : instance.songs) {
                instance.songIndex.put(song.getMediaId(), song);
            }
        }

        return instance.songsView;
    }

    // Load book catalog
    public static List<Book> loadBooks() {

        if (instance.books == null) {

            instance.books = instance.loadCatalog(
                    instance.booksFile,
                    new TypeReference<List<Book>>() {
                    });

            instance.booksView = Collections.unmodifiableList(instance.books);

            instance.bookIndex = new HashMap<>();

            for (Book book : instance.books) {
                instance.bookIndex.put(book.getMediaId(), book);
            }
        }

        return instance.booksView;
    }

    // Load movie catalog
    public static List<Movie> loadMovies() {

        if (instance.movies == null) {

            instance.movies = instance.loadCatalog(
                    instance.moviesFile,
                    new TypeReference<List<Movie>>() {
                    });

            instance.moviesView = Collections.unmodifiableList(instance.movies);

            instance.movieIndex = new HashMap<>();

            for (Movie movie : instance.movies) {
                instance.movieIndex.put(movie.getMediaId(), movie);
            }
        }

        return instance.moviesView;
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

    public static String generateMediaId(MediaType mediaType) {

        if (mediaType == null) {
            throw new IllegalArgumentException(
                    "Media type cannot be null.");
        }

        String mediaId;

        do {
            mediaId = mediaType.name() + "_" + UUID.randomUUID();

        } while (getMediaById(mediaId) != null);

        return mediaId;
    }

    // Creates and adds a new song with an automatically generated media ID
    public static Song createSong(
            String title,
            List<String> artists,
            List<String> genres) {

        String mediaId = generateMediaId(MediaType.SONG);

        Song song = new Song(mediaId, title, artists, genres);

        addMedia(song);

        return song;
    }

    // Creates and adds a new book with an automatically generated media ID
    public static Book createBook(
            String title,
            List<String> authors,
            List<String> genres,
            Integer releaseYear,
            Integer pageCount,
            String isbn) {

        String mediaId = generateMediaId(MediaType.BOOK);

        Book book = new Book(
                mediaId,
                title,
                authors,
                genres,
                releaseYear,
                pageCount,
                isbn,
                null);

        addMedia(book);

        return book;
    }

    // Creates and adds a new movie with an automatically generated media ID
    public static Movie createMovie(
            String title,
            List<String> directors,
            List<String> genres,
            Integer releaseYear,
            Integer durationMinutes,
            String contentRating) {

        String mediaId = generateMediaId(MediaType.MOVIE);

        Movie movie = new Movie(
                mediaId,
                title,
                directors,
                genres,
                releaseYear,
                durationMinutes,
                contentRating);

        addMedia(movie);

        return movie;
    }

    // Adds new media to the master catalog and its HashMap index
    public static void addMedia(Media media) {

        if (media == null) {
            throw new IllegalArgumentException(
                    "Media cannot be null.");
        }

        String mediaId = media.getMediaId();
        MediaType mediaType = media.getType();

        if (mediaType == null) {
            throw new IllegalArgumentException(
                    "Media type cannot be null.");
        }

        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException(
                    "Media ID cannot be empty.");
        }

        if (!mediaId.startsWith(mediaType.name() + "_")) {
            throw new IllegalArgumentException(
                    "Media ID does not match its media type.");
        }

        if (getMediaById(mediaId) != null) {
            throw new IllegalArgumentException(
                    "Duplicate media ID: " + mediaId);
        }

        switch (mediaType) {

            case SONG:
                Song song = (Song) media;
                instance.songs.add(song);
                instance.songIndex.put(mediaId, song);
                break;

            case BOOK:
                Book book = (Book) media;
                instance.books.add(book);
                instance.bookIndex.put(mediaId, book);
                break;

            case MOVIE:
                Movie movie = (Movie) media;
                instance.movies.add(movie);
                instance.movieIndex.put(mediaId, movie);
                break;
        }
    }

    public static void updateMedia(Media media) {

        if (media == null) {
            throw new IllegalArgumentException(
                    "Media cannot be null.");
        }

        String mediaId = media.getMediaId();

        Media existingMedia = getMediaById(mediaId);

        if (existingMedia == null) {
            throw new IllegalArgumentException(
                    "Media ID does not exist: " + mediaId);
        }

        if (existingMedia.getType() != media.getType()) {
            throw new IllegalArgumentException(
                    "Media type cannot be changed.");
        }

        switch (media.getType()) {

            case SONG:
                Song song = (Song) media;

                replaceMedia(instance.songs, song);
                instance.songIndex.put(mediaId, song);
                break;

            case BOOK:
                Book book = (Book) media;

                replaceMedia(instance.books, book);
                instance.bookIndex.put(mediaId, book);
                break;

            case MOVIE:
                Movie movie = (Movie) media;

                replaceMedia(instance.movies, movie);
                instance.movieIndex.put(mediaId, movie);
                break;
        }
    }

    private static <T extends Media> void replaceMedia(
            List<T> catalog, T updatedMedia) {

        for (int i = 0; i < catalog.size(); i++) {

            if (catalog.get(i).getMediaId()
                    .equals(updatedMedia.getMediaId())) {

                catalog.set(i, updatedMedia);
                return;
            }
        }

        throw new IllegalStateException(
                "Media not found in master catalog.");
    }

    // Generic JSON catalog loader
    private <T> List<T> loadCatalog(
            File file,
            TypeReference<List<T>> type) {

        try {

            List<T> catalog = mapper.readValue(file, type);

            if (catalog == null) {
                throw new IllegalStateException(
                        file.getName() + " must contain an array.");
            }

            return new ArrayList<>(catalog);
        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to load " + file.getName(), e);
        }
    }
}