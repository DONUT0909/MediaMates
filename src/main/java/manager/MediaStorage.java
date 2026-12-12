package manager;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Objects;

public class MediaStorage {

    private static final MediaStorage instance = new MediaStorage();

    private final ObjectMapper mapper;

    // JSON file locations
    private final File songsFile;
    private final File moviesFile;
    private final File booksFile;
    // JSON files for permanently storing media additions and modifications
    private final File songsChangesFile;
    private final File moviesChangesFile;
    private final File booksChangesFile;
    private final File mediaOrderFile;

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
    // Tracks newly added and modified media records
    private final Map<String, Song> songChanges = new HashMap<>();
    private final Map<String, Book> bookChanges = new HashMap<>();
    private final Map<String, Movie> movieChanges = new HashMap<>();
    private List<String> mediaOrder;
    // Indexes normalized media identities for duplicate detection
    private final Map<List<String>, Set<String>> mediaIdentityIndex = new HashMap<>();

    // Initializes the original catalog and configurable change file paths
    private MediaStorage() {
        mapper = new ObjectMapper();

        // Original media catalogs
        songsFile = new File("data/songs.json");
        moviesFile = new File("data/movies.json");
        booksFile = new File("data/books.json");

        // Determines where media changes will be saved
        String changesDirectory = System.getProperty(
                "mediamates.changesDirectory",
                "data/changes");

        // Media additions and modifications
        songsChangesFile = new File(changesDirectory, "songs_changes.json");
        moviesChangesFile = new File(changesDirectory, "movies_changes.json");
        booksChangesFile = new File(changesDirectory, "books_changes.json");
        mediaOrderFile = new File(changesDirectory, "media_order.json");
    }

    public static MediaStorage getInstance() {
        return instance;
    }

    // Loads the original song catalog and applies saved changes
    public static List<Song> loadSongs() {

        if (instance.songs == null) {

            TypeReference<List<Song>> type = new TypeReference<List<Song>>() {
            };

            // Load the original song catalog
            List<Song> originalSongs = instance.loadCatalog(
                    instance.songsFile, type);

            // Load previously saved additions and modifications
            Map<String, Song> savedChanges = instance.loadChanges(
                    instance.songsChangesFile, type);

            // Combine original songs with saved changes
            List<Song> mergedSongs = instance.filterDuplicateSongs(
                    instance.mergeCatalog(originalSongs, savedChanges));
            Set<String> loadedSongIds = new HashSet<>();
            for (Song song : mergedSongs) {
                loadedSongIds.add(song.getMediaId());
            }
            savedChanges.keySet().retainAll(loadedSongIds);

            // Build the HashMap index
            Map<String, Song> index = new HashMap<>();

            for (Song song : mergedSongs) {
                index.put(song.getMediaId(), song);
                instance.registerIdentity(song);
            }

            // Initialize the cached storage
            instance.songChanges.putAll(savedChanges);
            instance.songIndex = index;
            instance.songsView = Collections.unmodifiableList(mergedSongs);
            instance.songs = mergedSongs;
        }

        return instance.songsView;
    }

    // Loads the original book catalog and applies saved changes
    public static List<Book> loadBooks() {

        if (instance.books == null) {

            TypeReference<List<Book>> type = new TypeReference<List<Book>>() {
            };

            // Load the original book catalog
            List<Book> originalBooks = instance.loadCatalog(
                    instance.booksFile, type);

            // Load previously saved additions and modifications
            Map<String, Book> savedChanges = instance.loadChanges(
                    instance.booksChangesFile, type);

            // Combine original books with saved changes
            List<Book> mergedBooks = instance.mergeCatalog(
                    originalBooks, savedChanges);

            // Build the HashMap index
            Map<String, Book> index = new HashMap<>();

            for (Book book : mergedBooks) {
                index.put(book.getMediaId(), book);
                instance.registerIdentity(book);
            }

            // Initialize the cached storage
            instance.bookChanges.putAll(savedChanges);
            instance.bookIndex = index;
            instance.booksView = Collections.unmodifiableList(mergedBooks);
            instance.books = mergedBooks;
        }

        return instance.booksView;
    }

    // Loads the original movie catalog and applies saved changes
    public static List<Movie> loadMovies() {

        if (instance.movies == null) {

            TypeReference<List<Movie>> type = new TypeReference<List<Movie>>() {
            };

            // Load the original movie catalog
            List<Movie> originalMovies = instance.loadCatalog(
                    instance.moviesFile, type);

            // Load previously saved additions and modifications
            Map<String, Movie> savedChanges = instance.loadChanges(
                    instance.moviesChangesFile, type);

            // Combine original movies with saved changes
            List<Movie> mergedMovies = instance.mergeCatalog(
                    originalMovies, savedChanges);

            // Build the HashMap index
            Map<String, Movie> index = new HashMap<>();

            for (Movie movie : mergedMovies) {
                index.put(movie.getMediaId(), movie);
                instance.registerIdentity(movie);
            }

            // Initialize the cached storage
            instance.movieChanges.putAll(savedChanges);
            instance.movieIndex = index;
            instance.moviesView = Collections.unmodifiableList(mergedMovies);
            instance.movies = mergedMovies;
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

    // Applies the saved cross-category order, keeping new media at the end.
    public static List<Media> applySavedMediaOrder(List<Media> mediaList) {
        List<String> savedOrder = instance.loadMediaOrder();
        Map<String, Media> mediaById = new HashMap<>();

        for (Media media : mediaList) {
            mediaById.put(media.getMediaId(), media);
        }

        List<Media> orderedMedia = new ArrayList<>(mediaList.size());
        Set<String> orderedIds = new HashSet<>();

        for (String mediaId : savedOrder) {
            Media media = mediaById.get(mediaId);

            if (media != null && orderedIds.add(mediaId)) {
                orderedMedia.add(media);
            }
        }

        for (Media media : mediaList) {
            if (orderedIds.add(media.getMediaId())) {
                orderedMedia.add(media);
            }
        }

        return orderedMedia;
    }

    // Saves the order of media IDs independently from the category catalogs.
    public static void saveMediaOrder(List<String> mediaIds) {
        if (mediaIds == null) {
            throw new IllegalArgumentException(
                    "Media order cannot be null.");
        }

        List<String> pendingOrder = new ArrayList<>(mediaIds.size());
        Set<String> uniqueIds = new HashSet<>();

        for (String mediaId : mediaIds) {
            if (mediaId == null || mediaId.isBlank()) {
                throw new IllegalArgumentException(
                        "Media ID cannot be empty.");
            }

            if (!uniqueIds.add(mediaId)) {
                throw new IllegalArgumentException(
                        "Duplicate media ID in order: " + mediaId);
            }

            pendingOrder.add(mediaId);
        }

        instance.writeJsonAtomically(instance.mediaOrderFile, pendingOrder);
        instance.mediaOrder = pendingOrder;
    }

    // Normalizes text for case-insensitive identity comparisons
    private static String normalizeIdentity(String value) {
        if (value == null) {
            return "";
        }

        return value.strip()
                .replaceAll("(?U)\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    // Creates a normalized identity for each media category
    private static List<String> getMediaIdentity(Media media) {

        List<String> identity = new ArrayList<>();
        List<String> creators;

        identity.add(media.getType().name());
        identity.add(normalizeIdentity(media.getTitle()));

        switch (media.getType()) {

            case SONG:
                creators = ((Song) media).getArtists();
                break;

            case BOOK:
                creators = ((Book) media).getAuthors();
                break;

            case MOVIE:
                creators = ((Movie) media).getDirectors();
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported media type.");
        }

        creators.stream()
                .map(MediaStorage::normalizeIdentity)
                .filter(value -> !value.isEmpty())
                .distinct()
                .sorted()
                .forEach(identity::add);

        return List.copyOf(identity);
    }

    // Normalizes ISBN formatting
    private static String normalizeIsbn(String isbn) {
        return normalizeIdentity(isbn)
                .replaceAll("[\\s-]", "");
    }

    // Returns all applicable identity keys
    private static List<List<String>> getIdentityKeys(Media media) {

        List<List<String>> keys = new ArrayList<>();
        keys.add(getMediaIdentity(media));

        if (media instanceof Book) {
            String isbn = normalizeIsbn(((Book) media).getIsbn());

            if (!isbn.isEmpty()) {
                keys.add(List.of("ISBN", isbn));
            }
        }

        return keys;
    }

    // Registers a media object in the identity index
    private void registerIdentity(Media media) {

        for (List<String> key : getIdentityKeys(media)) {
            mediaIdentityIndex
                    .computeIfAbsent(key, k -> new HashSet<>())
                    .add(media.getMediaId());
        }
    }

    // Removes a media object from the identity index
    private void unregisterIdentity(Media media) {

        for (List<String> key : getIdentityKeys(media)) {

            Set<String> ids = mediaIdentityIndex.get(key);

            if (ids != null) {
                ids.remove(media.getMediaId());

                if (ids.isEmpty()) {
                    mediaIdentityIndex.remove(key);
                }
            }
        }
    }

    // Determines whether two known text values differ
    private static boolean differentKnownValues(
            String first, String second) {

        String a = normalizeIdentity(first);
        String b = normalizeIdentity(second);

        return !a.isEmpty() && !b.isEmpty() && !a.equals(b);
    }

    // Determines whether two media objects represent duplicate content
    private static boolean isDuplicate(Media first, Media second) {

        if (first.getType() != second.getType()) {
            return false;
        }

        if (first instanceof Book && second instanceof Book) {

            String firstIsbn = normalizeIsbn(((Book) first).getIsbn());
            String secondIsbn = normalizeIsbn(((Book) second).getIsbn());

            if (!firstIsbn.isEmpty() && firstIsbn.equals(secondIsbn)) {
                return true;
            }
        }

        if (!getMediaIdentity(first).equals(getMediaIdentity(second))) {
            return false;
        }

        switch (first.getType()) {

            case SONG:
                Song firstSong = (Song) first;
                Song secondSong = (Song) second;

                return !differentKnownValues(
                        firstSong.getAlbumName(),
                        secondSong.getAlbumName());

            case BOOK:
                Book firstBook = (Book) first;
                Book secondBook = (Book) second;

                if (differentKnownValues(
                        normalizeIsbn(firstBook.getIsbn()),
                        normalizeIsbn(secondBook.getIsbn()))) {
                    return false;
                }

                return firstBook.getReleaseYear() == null
                        || secondBook.getReleaseYear() == null
                        || Objects.equals(
                                firstBook.getReleaseYear(),
                                secondBook.getReleaseYear());

            case MOVIE:
                Movie firstMovie = (Movie) first;
                Movie secondMovie = (Movie) second;

                return Objects.equals(
                        firstMovie.getReleaseYear(),
                        secondMovie.getReleaseYear());

            default:
                return false;
        }
    }

    // Rejects additions or updates that introduce duplicate content
    private static void validateUniqueMedia(
            Media media, Media previousMedia) {

        Set<String> candidateIds = new HashSet<>();

        for (List<String> key : getIdentityKeys(media)) {

            Set<String> ids = instance.mediaIdentityIndex.get(key);

            if (ids != null) {
                candidateIds.addAll(ids);
            }
        }

        for (String candidateId : candidateIds) {

            // Do not compare an updated object against itself
            if (candidateId.equals(media.getMediaId())) {
                continue;
            }

            Media existing = getMediaById(candidateId);

            if (existing != null && isDuplicate(media, existing)) {

                // Allow edits that do not introduce a new duplicate
                if (previousMedia != null
                        && isDuplicate(previousMedia, existing)) {
                    continue;
                }

                throw new IllegalArgumentException(
                        "Duplicate " +
                                media.getType().name().toLowerCase(Locale.ROOT)
                                + ": " + media.getTitle()
                                + " already exists in the catalog.");
            }
        }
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

        // Reject duplicate content before persistence
        validateUniqueMedia(media, null);

        switch (mediaType) {

            case SONG:
                Song song = (Song) media;

                instance.persistChange(
                        instance.songsChangesFile,
                        instance.songChanges,
                        song);

                instance.songs.add(song);
                instance.songIndex.put(mediaId, song);
                break;

            case BOOK:
                Book book = (Book) media;

                instance.persistChange(
                        instance.booksChangesFile,
                        instance.bookChanges,
                        book);

                instance.books.add(book);
                instance.bookIndex.put(mediaId, book);
                break;

            case MOVIE:
                Movie movie = (Movie) media;

                instance.persistChange(
                        instance.moviesChangesFile,
                        instance.movieChanges,
                        movie);

                instance.movies.add(movie);
                instance.movieIndex.put(mediaId, movie);
                break;
        }

        // Register the identity after successful persistence
        instance.registerIdentity(media);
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

        // Reject updates that introduce duplicate content
        validateUniqueMedia(media, existingMedia);

        switch (media.getType()) {

            case SONG:
                Song song = (Song) media;

                // Permanently save the updated song
                instance.persistChange(
                        instance.songsChangesFile,
                        instance.songChanges,
                        song);

                // Update the master catalog and HashMap index
                replaceMedia(instance.songs, song);
                instance.songIndex.put(mediaId, song);
                break;

            case BOOK:
                Book book = (Book) media;

                // Permanently save the updated book
                instance.persistChange(
                        instance.booksChangesFile,
                        instance.bookChanges,
                        book);

                // Update the master catalog and HashMap index
                replaceMedia(instance.books, book);
                instance.bookIndex.put(mediaId, book);
                break;

            case MOVIE:
                Movie movie = (Movie) media;

                // Permanently save the updated movie
                instance.persistChange(
                        instance.moviesChangesFile,
                        instance.movieChanges,
                        movie);

                // Update the master catalog and HashMap index
                replaceMedia(instance.movies, movie);
                instance.movieIndex.put(mediaId, movie);
                break;
        }

        // Remove the previous identity from the HashMap
        instance.unregisterIdentity(existingMedia);

        // Register the updated identity
        instance.registerIdentity(media);
    }

    // Removes media from both its original catalog and saved changes.
    public static boolean removeMedia(String mediaId) {

        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException(
                    "Media ID cannot be empty.");
        }

        String normalizedId = mediaId.trim();
        Media media = getMediaById(normalizedId);

        if (media == null) {
            return false;
        }

        switch (media.getType()) {

            case SONG:
                instance.removeMediaFromCatalog(
                        instance.songsFile,
                        instance.songsChangesFile,
                        instance.songs,
                        instance.songIndex,
                        instance.songChanges,
                        normalizedId,
                        new TypeReference<List<Song>>() {
                        });
                break;

            case BOOK:
                instance.removeMediaFromCatalog(
                        instance.booksFile,
                        instance.booksChangesFile,
                        instance.books,
                        instance.bookIndex,
                        instance.bookChanges,
                        normalizedId,
                        new TypeReference<List<Book>>() {
                        });
                break;

            case MOVIE:
                instance.removeMediaFromCatalog(
                        instance.moviesFile,
                        instance.moviesChangesFile,
                        instance.movies,
                        instance.movieIndex,
                        instance.movieChanges,
                        normalizedId,
                        new TypeReference<List<Movie>>() {
                        });
                break;
        }

        // Remove the identity after successful catalog removal
        instance.unregisterIdentity(media);

        return true;
    }

    private <T extends Media> void removeMediaFromCatalog(
            File catalogFile,
            File changesFile,
            List<T> catalog,
            Map<String, T> index,
            Map<String, T> changes,
            String mediaId,
            TypeReference<List<T>> type) {

        List<T> originalCatalog = loadCatalog(catalogFile, type);
        boolean removedFromOriginal = originalCatalog.removeIf(
                media -> media.getMediaId().equals(mediaId));

        Map<String, T> pendingChanges = new HashMap<>(changes);
        boolean removedFromChanges = pendingChanges.remove(mediaId) != null;

        if (removedFromOriginal) {
            writeJsonAtomically(catalogFile, originalCatalog);
        }

        if (removedFromChanges) {
            saveChanges(changesFile, pendingChanges);
        }

        catalog.removeIf(media -> media.getMediaId().equals(mediaId));
        index.remove(mediaId);
        changes.clear();
        changes.putAll(pendingChanges);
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

    // Saves a media change before updating the in-memory change map
    private <T extends Media> void persistChange(
            File file,
            Map<String, T> changes,
            T media) {

        // Create a temporary copy of the existing changes
        Map<String, T> pendingChanges = new HashMap<>(changes);

        // Add or replace the media record
        pendingChanges.put(media.getMediaId(), media);

        // Save the updated changes to disk
        saveChanges(file, pendingChanges);

        // Update the in-memory map only after a successful save
        changes.put(media.getMediaId(), media);
    }

    // Permanently saves media additions and modifications to JSON
    private <T extends Media> void saveChanges(
            File file,
            Map<String, T> changes) {

        writeJsonAtomically(file, new ArrayList<>(changes.values()));
    }

    private void writeJsonAtomically(File file, Object value) {

        Path destination = file.toPath().toAbsolutePath();
        Path temporaryFile = null;

        try {

            // Create the changes directory if it does not exist
            Files.createDirectories(destination.getParent());

            // Create a temporary file in the same directory
            temporaryFile = Files.createTempFile(
                    destination.getParent(),
                    file.getName(),
                    ".tmp");

            // Write the complete JSON value before replacing the destination.
            mapper.writerWithDefaultPrettyPrinter().writeValue(
                    temporaryFile.toFile(), value);

            // Replace the previous JSON file after successful writing
            Files.move(
                    temporaryFile,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to save " + file.getName(), e);

        } finally {

            // Remove any temporary file remaining after a failed save
            if (temporaryFile != null) {

                try {
                    Files.deleteIfExists(temporaryFile);

                } catch (IOException e) {
                    temporaryFile.toFile().deleteOnExit();
                }
            }
        }
    }

    // Merges saved additions and modifications into the master catalog
    private <T extends Media> List<T> mergeCatalog(
            List<T> originalCatalog,
            Map<String, T> changes) {

        List<T> mergedCatalog = new ArrayList<>();
        Set<String> existingIds = new HashSet<>();

        // Preserve original catalog order and apply modifications
        for (T media : originalCatalog) {

            String mediaId = media.getMediaId();

            if (!existingIds.add(mediaId)) {
                throw new IllegalStateException(
                        "Duplicate media ID: " + mediaId);
            }

            mergedCatalog.add(
                    changes.getOrDefault(mediaId, media));
        }

        // Append newly added media
        for (T media : changes.values()) {

            if (existingIds.add(media.getMediaId())) {
                mergedCatalog.add(media);
            }
        }

        return mergedCatalog;
    }

    // Keeps the first entry for each song identity and album combination.
    private List<Song> filterDuplicateSongs(List<Song> catalog) {
        List<Song> uniqueSongs = new ArrayList<>(catalog.size());
        Map<List<String>, List<Song>> songsByIdentity = new HashMap<>();
        int duplicateCount = 0;

        for (Song song : catalog) {
            List<String> identity = getMediaIdentity(song);
            List<Song> matchingSongs = songsByIdentity.computeIfAbsent(
                    identity, key -> new ArrayList<>());

            if (matchingSongs.stream().anyMatch(
                    existing -> isDuplicate(song, existing))) {
                duplicateCount++;
                continue;
            }

            matchingSongs.add(song);
            uniqueSongs.add(song);
        }

        if (duplicateCount > 0) {
            System.err.println(
                    "Skipped " + duplicateCount
                            + " duplicate song entries while loading.");
        }

        return uniqueSongs;
    }

    // Loads previously saved media additions and modifications
    private <T extends Media> Map<String, T> loadChanges(
            File file,
            TypeReference<List<T>> type) {

        Map<String, T> changes = new HashMap<>();

        // A missing change file means no changes have been saved
        if (!file.exists()) {
            return changes;
        }

        List<T> savedChanges = loadCatalog(file, type);

        // Index saved changes by their unique media IDs
        for (T media : savedChanges) {

            if (media == null) {
                throw new IllegalStateException(
                        "Null media found in " + file.getName());
            }

            if (changes.putIfAbsent(media.getMediaId(), media) != null) {
                throw new IllegalStateException(
                        "Duplicate media ID in " + file.getName()
                                + ": " + media.getMediaId());
            }
        }

        return changes;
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

    private List<String> loadMediaOrder() {
        if (mediaOrder == null) {
            if (!mediaOrderFile.exists()) {
                mediaOrder = new ArrayList<>();
            } else {
                List<String> savedOrder = loadCatalog(
                        mediaOrderFile,
                        new TypeReference<List<String>>() {
                        });
                Set<String> uniqueIds = new HashSet<>();

                for (String mediaId : savedOrder) {
                    if (mediaId == null || mediaId.isBlank()) {
                        throw new IllegalStateException(
                                "Invalid media ID in "
                                        + mediaOrderFile.getName());
                    }

                    if (!uniqueIds.add(mediaId)) {
                        throw new IllegalStateException(
                                "Duplicate media ID in "
                                        + mediaOrderFile.getName()
                                        + ": " + mediaId);
                    }
                }

                mediaOrder = savedOrder;
            }
        }

        return mediaOrder;
    }
}
