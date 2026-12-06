# MediaMates — Backend Storage API Documentation

**Developer:** Alejandro Perez  
**Role:** Storage, Backend Integration, and Testing  
**Version:** 1.0  
**Language:** Java  
**Storage Format:** JSON  

---

## 1. Overview

The MediaMates backend provides a centralized storage system for managing books, movies, songs, and their associated information.

The purpose of this system is to provide a consistent interface that allows developers to retrieve, search, sort, create, modify, and reference media without directly interacting with the underlying JSON files.

The storage system implements:

- Singleton design pattern
- Encapsulation
- Immutable media objects
- Lazy loading
- In-memory caching
- HashMap-based media ID indexing
- ArrayList-based working collections
- JSON serialization and deserialization
- Persistent media additions and modifications
- Atomic media changes file replacement
- Input validation
- Integration with media management, reviews, and recommendations

Developers should access media through the public API described in this document rather than directly modifying the original datasets.

---

## 2. Development Environment

| Technology | Version |
|---|---|
| Java | 17 |
| JavaFX | 21.0.2 |
| Jackson Databind | 2.18.3 |
| Jackson JavaTimeModule | 2.18.3 |
| Maven Compiler Plugin | 3.11.0 |
| JavaFX Maven Plugin | 0.0.8 |
| Source Encoding | UTF-8 |

The application entry point is:

```java
com.mediamates.Main
```

Dependencies are managed through `pom.xml`.

The current VS Code JavaFX launch configuration uses Windows-specific JavaFX libraries located in the user's local Maven repository.

---

## 3. Storage Architecture

The media storage architecture consists of three primary components.

### 3.1 Master Catalog

The master catalog is the authoritative in-memory collection of media objects.

Each media category maintains its own master catalog:

- Songs
- Books
- Movies

The master catalog is private and cannot be directly modified by external components.

Permanent additions and modifications must be performed through MediaStorage.

### 3.2 Read-Only Catalog

The read-only catalog provides an unmodifiable view of the master catalog.

Developers can retrieve and iterate through media objects but cannot directly add, remove, replace, or reorder elements in this view.

The read-only view reflects successful additions and modifications made to the underlying master catalog.

### 3.3 Modifiable Catalog

The modifiable catalog is an independent ArrayList containing references to immutable media objects.

Developers can:

- Sort media
- Filter media
- Search media
- Remove media from working collections
- Create temporary recommendation collections
- Construct playlists and favorites collections

Changes to the structure of a modifiable collection do not affect the master catalog.

A modifiable collection is a working copy, not a separate authoritative catalog.

Existing working copies should be refreshed when permanent additions or modifications need to be reflected.

### 3.4 Architecture Diagram

```mermaid
flowchart TD
    A[Original JSON Catalogs] --> C[MediaStorage]
    B[Saved Changes JSON] --> C
    C --> D[Master Catalogs]
    D --> E[Read-Only Catalog Views]
    D --> F[Modifiable Working Copies]
    D --> G[HashMap ID Indexes]
    H[Application Components] --> E
    H --> F
    H --> G
    H --> I[Create and Update Methods]
    I --> C
    C --> B
```

---

## 4. Project Structure

```text
MediaMates/
|
|-- data/
|   |-- books.json
|   |-- movies.json
|   |-- songs.json
|   |-- users.json
|   |
|   |-- changes/
|       |-- books_changes.json
|       |-- movies_changes.json
|       |-- songs_changes.json
|
|-- docs/
|   |-- MEDIA_STORAGE_API.md
|
|-- src/main/java/
|   |
|   |-- model/
|   |   |-- Media.java
|   |   |-- MediaType.java
|   |   |-- MediaValidation.java
|   |   |-- Book.java
|   |   |-- Movie.java
|   |   |-- Song.java
|   |   |-- Review.java
|   |
|   |-- manager/
|   |   |-- MediaStorage.java
|   |   |-- MediaManager.java
|   |   |-- ReviewManager.java
|   |   |-- ReviewController.java
|   |   |-- ReviewStorage.java
|   |   |-- MediaStorageTest.java
|   |   |-- MediaPersistenceTest.java
|   |   |-- MediaRestartTest.java
|   |   |-- BackendIntegrationTest.java
|   |   |-- RecommendationIntegrationTest.java
|   |
|   |-- recommendation/
|   |   |-- RecommendationEngine.java
|   |
|   |-- com/mediamates/
|       |-- Main.java
|       |-- ReviewControllerTest.java
|
|-- reviews.json
|-- pom.xml
|-- .gitignore
```

The changes directory and its JSON files are created automatically when media changes are successfully saved.

The `users.json` file is initialized as an empty JSON array.

All default storage paths are relative to the application's working directory. The application should normally be launched from the project root.

---

## 5. Required Imports

Depending on the functionality being implemented, developers may need the following imports:

```java
import manager.MediaStorage;
import manager.MediaManager;
import manager.ReviewManager;
import manager.ReviewController;

import model.Media;
import model.MediaType;
import model.Book;
import model.Movie;
import model.Song;
import model.Review;

import recommendation.RecommendationEngine;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
```

Only import the classes required by your component.

---

## 6. Shared Media Interface

All media categories implement the same Media interface.

```java
public interface Media {

    String getMediaId();

    String getTitle();

    List<String> getGenres();

    MediaType getType();
}
```

This allows books, movies, and songs to be handled through a common Media reference.

Example:

```java
Media media = MediaStorage.getMediaById(mediaId);

if (media != null) {
    System.out.println(media.getTitle());
    System.out.println(media.getGenres());
    System.out.println(media.getType());
}
```

Category-specific attributes can be accessed through the corresponding Book, Movie, or Song class.

The shared Media interface does not contain category-specific creator, duration, or release-year methods.

---

## 7. Media Types

The MediaType enumeration identifies the supported media categories.

```java
public enum MediaType {
    SONG,
    BOOK,
    MOVIE
}
```

Example:

```java
ArrayList<Media> books =
    MediaStorage.getMediaByType(MediaType.BOOK);
```

Each media object returns its corresponding MediaType through `getType()`.

The media type is determined by the Java class and is not serialized as an additional JSON property.

---

## 8. Media Object Attributes

### 8.1 Common Media Attributes

| Method | Return Type | Description |
|---|---|---|
| `getMediaId()` | String | Unique media identifier |
| `getTitle()` | String | Media title |
| `getGenres()` | List&lt;String&gt; | Associated genres |
| `getType()` | MediaType | Media category |

### 8.2 Book Attributes

| Method | Return Type |
|---|---|
| `getMediaId()` | String |
| `getTitle()` | String |
| `getAuthors()` | List&lt;String&gt; |
| `getGenres()` | List&lt;String&gt; |
| `getType()` | MediaType |
| `getReleaseYear()` | Integer |
| `getPageCount()` | Integer |
| `getIsbn()` | String |
| `getAverageRating()` | Double |

The book's catalog average rating is separate from the average rating calculated using MediaMates user reviews.

### 8.3 Movie Attributes

| Method | Return Type |
|---|---|
| `getMediaId()` | String |
| `getTitle()` | String |
| `getDirectors()` | List&lt;String&gt; |
| `getGenres()` | List&lt;String&gt; |
| `getType()` | MediaType |
| `getReleaseYear()` | Integer |
| `getDurationMinutes()` | Integer |
| `getContentRating()` | String |

Movie duration is measured in minutes.

### 8.4 Song Attributes

| Method | Return Type |
|---|---|
| `getMediaId()` | String |
| `getTrackId()` | String |
| `getTitle()` | String |
| `getArtists()` | List&lt;String&gt; |
| `getAlbumName()` | String |
| `getGenres()` | List&lt;String&gt; |
| `getType()` | MediaType |
| `getPopularity()` | List&lt;Integer&gt; |
| `getDurationMs()` | Integer |
| `isExplicit()` | Boolean |
| `getDanceability()` | Double |
| `getEnergy()` | Double |
| `getKey()` | Integer |
| `getLoudness()` | Double |
| `getMode()` | Integer |
| `getSpeechiness()` | Double |
| `getAcousticness()` | Double |
| `getInstrumentalness()` | Double |
| `getLiveness()` | Double |
| `getValence()` | Double |
| `getTempo()` | Double |
| `getTimeSignature()` | Integer |
| `getSourceIndices()` | List&lt;Integer&gt; |
| `getSourceRecords()` | List&lt;Song.SourceRecord&gt; |

Song duration is measured in milliseconds.

Songs may contain multiple genres, artists, popularity values, and original dataset references.

The Song model does not currently contain a release-year attribute.

### 8.5 Original Dataset Records

Song.SourceRecord preserves information associated with individual records from the original Spotify dataset.

```java
public record SourceRecord(
    int sourceIndex,
    int popularity,
    List<String> genres
)
```

Available accessors:

| Method | Return Type |
|---|---|
| `sourceIndex()` | int |
| `popularity()` | int |
| `genres()` | List&lt;String&gt; |

These attributes are primarily intended for dataset preservation and advanced media analysis.

---

## 9. Required and Optional Attributes

| Attribute | Book | Movie | Song |
|---|---|---|---|
| Media ID | Required | Required | Required |
| Title | Required | Required | Required |
| Genres | Required | Required | Required |
| Authors | Required | N/A | N/A |
| Directors | N/A | Required | N/A |
| Artists | N/A | N/A | Required |
| Release year | Optional | Required | Not supported |
| Page count | Optional | N/A | N/A |
| ISBN | Optional | N/A | N/A |
| Catalog average rating | Optional | N/A | N/A |
| Duration | N/A | Required | Optional |
| Content rating | N/A | Optional | N/A |
| Album name | N/A | N/A | Optional |
| Spotify track ID | N/A | N/A | Optional |
| Spotify metadata | N/A | N/A | Optional |

Optional scalar attributes may return null.

Optional song lists are initialized as empty immutable lists when no values are provided.

Developers must account for nullable attributes when displaying or processing media.

Example:

```java
Integer duration = song.getDurationMs();

if (duration != null) {
    System.out.println(duration / 1000 + " seconds");
} else {
    System.out.println("Duration unavailable");
}
```

The `isExplicit()` method returns a nullable Boolean.

```java
if (Boolean.TRUE.equals(song.isExplicit())) {
    System.out.println("Explicit content");
}
```

A null value indicates that explicit-content information is unavailable.

---

## 10. MediaStorage Public API

All public MediaStorage methods are static.

Developers do not need to construct a MediaStorage object before accessing the API.

### 10.1 Storage and Catalog Methods

| Method | Return Type |
|---|---|
| `getInstance()` | MediaStorage |
| `loadSongs()` | List&lt;Song&gt; |
| `loadBooks()` | List&lt;Book&gt; |
| `loadMovies()` | List&lt;Movie&gt; |
| `getMediaByType(MediaType mediaType)` | ArrayList&lt;Media&gt; |

### 10.2 Media Retrieval Methods

| Method | Return Type |
|---|---|
| `getSongById(String mediaId)` | Song |
| `getBookById(String mediaId)` | Book |
| `getMovieById(String mediaId)` | Movie |
| `getMediaById(String mediaId)` | Media |

### 10.3 Media Creation Methods

```java
public static String generateMediaId(
    MediaType mediaType
);
```

```java
public static Song createSong(
    String title,
    List<String> artists,
    List<String> genres
);
```

```java
public static Book createBook(
    String title,
    List<String> authors,
    List<String> genres,
    Integer releaseYear,
    Integer pageCount,
    String isbn
);
```

```java
public static Movie createMovie(
    String title,
    List<String> directors,
    List<String> genres,
    Integer releaseYear,
    Integer durationMinutes,
    String contentRating
);
```

### 10.4 Permanent Modification Methods

```java
public static void addMedia(Media media);
```

```java
public static void updateMedia(Media media);
```

---

## 11. Accessing Read-Only Catalogs

Use the following methods when media only needs to be displayed, retrieved, or inspected.

```java
List<Song> songs = MediaStorage.loadSongs();

List<Book> books = MediaStorage.loadBooks();

List<Movie> movies = MediaStorage.loadMovies();
```

Example:

```java
for (Book book : books) {
    System.out.println(book.getTitle());
}
```

The returned lists are unmodifiable views of the corresponding master catalogs.

The following operation is not supported:

```java
books.clear();
```

Attempting to modify an unmodifiable catalog will result in an UnsupportedOperationException.

Repeated calls to a loaded catalog return its cached view rather than rereading the JSON file.

---

## 12. Accessing Modifiable Catalogs

Use `getMediaByType()` when implementing functionality that requires modifying the structure or ordering of a collection.

```java
ArrayList<Media> songs =
    MediaStorage.getMediaByType(MediaType.SONG);

ArrayList<Media> books =
    MediaStorage.getMediaByType(MediaType.BOOK);

ArrayList<Media> movies =
    MediaStorage.getMediaByType(MediaType.MOVIE);
```

Example:

```java
books.sort(
    Comparator.comparing(Media::getTitle)
);
```

Example of removing an item from a working collection:

```java
books.removeIf(
    media -> media.getMediaId().equals(mediaId)
);
```

These operations do not modify the master catalog or its JSON files.

The media objects contained within the working collections remain immutable.

Calling `getMediaByType(null)` returns an empty ArrayList.

---

## 13. Media Immutability

Book, Movie, and Song are immutable classes.

Their attributes cannot be directly modified after construction.

The implementation uses:

- Final classes
- Private final attributes
- No setter methods
- Immutable copies of attribute lists

The following operation is not supported:

```java
song.getGenres().add("Rock");
```

To modify a temporary list of genres:

```java
ArrayList<String> genres =
    new ArrayList<>(song.getGenres());

genres.add("Rock");
```

This changes only the independent list.

To permanently modify a media object, construct a replacement object with the original media ID and submit it through `MediaStorage.updateMedia()`.

---

## 14. Retrieving Media by ID

Every media object has a unique media ID.

Media IDs use category-specific prefixes:

```text
SONG_
BOOK_
MOVIE_
```

Examples:

```text
SONG_4qPNDBW1i3p13qLCt0Ki3A
BOOK_example-id
MOVIE_example-id
```

The universal lookup method automatically determines the appropriate catalog from the media ID prefix.

```java
Media media =
    MediaStorage.getMediaById(mediaId);
```

Category-specific retrieval is also supported.

```java
Song song =
    MediaStorage.getSongById(songId);

Book book =
    MediaStorage.getBookById(bookId);

Movie movie =
    MediaStorage.getMovieById(movieId);
```

If the requested media does not exist, the lookup returns null, assuming the required catalog loads successfully.

Universal lookup also returns null for null IDs, blank IDs, and unrecognized prefixes.

Media ID matching is exact and case-sensitive.

Example:

```java
Media media =
    MediaStorage.getMediaById(mediaId);

if (media != null) {
    System.out.println(media.getTitle());
} else {
    System.out.println("Media not found.");
}
```

Media ID lookups use HashMap indexes, providing average O(1) lookup time after the relevant catalog has been loaded.

---

## 15. Searching Media

The storage system provides access to media collections for developers implementing search algorithms.

The following examples demonstrate how to access and search media. They are not additional built-in MediaStorage methods.

### 15.1 Searching by Title

```java
ArrayList<Media> books =
    MediaStorage.getMediaByType(MediaType.BOOK);

ArrayList<Media> results = new ArrayList<>();

String searchTitle = "Dune";

for (Media media : books) {

    if (media.getTitle().equalsIgnoreCase(searchTitle)) {
        results.add(media);
    }
}
```

Titles are not guaranteed to be unique.

Search results should retain the original media objects so the correct media ID can be retrieved when an item is selected.

### 15.2 Searching by Genre

Media objects may contain multiple genres.

Developers should iterate through the genre list rather than treating genre as a single String.

```java
ArrayList<Media> songs =
    MediaStorage.getMediaByType(MediaType.SONG);

ArrayList<Media> results = new ArrayList<>();

String searchGenre = "Rock";

for (Media media : songs) {

    for (String genre : media.getGenres()) {

        if (genre.equalsIgnoreCase(searchGenre)) {
            results.add(media);
            break;
        }
    }
}
```

The break statement prevents the same media object from being added multiple times when multiple genre entries match.

### 15.3 Sorting Media

```java
ArrayList<Media> media =
    MediaStorage.getMediaByType(MediaType.MOVIE);

media.sort(
    Comparator.comparing(
        Media::getTitle,
        String.CASE_INSENSITIVE_ORDER
    )
);
```

Developers may implement their own sorting algorithms using these working collections.

Sorting does not change the master catalog.

---

## 16. Accessing Category-Specific Attributes

The Media interface provides common attributes.

Use category-specific classes when additional information is required.

```java
Media media =
    MediaStorage.getMediaById(mediaId);

if (media instanceof Book book) {

    System.out.println(book.getAuthors());
    System.out.println(book.getPageCount());

} else if (media instanceof Movie movie) {

    System.out.println(movie.getDirectors());
    System.out.println(movie.getDurationMinutes());

} else if (media instanceof Song song) {

    System.out.println(song.getArtists());
    System.out.println(song.getAlbumName());
}
```

This allows developers to work with a common Media collection while still accessing category-specific information.

---

## 17. Creating New Media

MediaStorage provides simplified creation methods that automatically:

1. Generate a media ID.
2. Construct the media object.
3. Validate its required attributes.
4. Save the new media to the appropriate changes file.
5. Add the media to the master catalog.
6. Update the HashMap index.
7. Return the created media object.

### 17.1 Creating a Song

```java
Song song = MediaStorage.createSong(
    "Example Song",
    List.of("Example Artist"),
    List.of("Rock", "Alternative")
);
```

Spotify metadata is not required when manually creating a song.

### 17.2 Creating a Book

```java
Book book = MediaStorage.createBook(
    "Example Book",
    List.of("Example Author"),
    List.of("Fantasy", "Adventure"),
    2026,
    350,
    null
);
```

Release year, page count, and ISBN may be null.

The catalog average rating is initialized to null when using this creation method.

### 17.3 Creating a Movie

```java
Movie movie = MediaStorage.createMovie(
    "Example Movie",
    List.of("Example Director"),
    List.of("Action", "Adventure"),
    2026,
    120,
    "PG-13"
);
```

Movie release year and duration are required.

Content rating may be null.

### Important

The creation methods automatically save and add the new media.

Do not call `addMedia()` again on an object returned by `createSong()`, `createBook()`, or `createMovie()`.

Doing so will result in a duplicate media ID exception.

---

## 18. Manually Constructing and Adding Media

Developers may construct media objects directly when additional attributes need to be provided.

### 18.1 Generating a Media ID

```java
String mediaId =
    MediaStorage.generateMediaId(MediaType.BOOK);
```

The method generates a UUID-based identifier with the appropriate media type prefix and checks whether the identifier already exists.

Generating an ID does not reserve it or add media to the catalog.

### 18.2 Book Constructor

```java
Book book = new Book(
    mediaId,
    "Example Book",
    List.of("Example Author"),
    List.of("Fantasy"),
    2026,
    300,
    null,
    4.5
);

MediaStorage.addMedia(book);
```

Constructor parameter order:

```java
Book(
    String mediaId,
    String title,
    List<String> authors,
    List<String> genres,
    Integer releaseYear,
    Integer pageCount,
    String isbn,
    Double averageRating
)
```

### 18.3 Movie Constructor

```java
Movie(
    String mediaId,
    String title,
    List<String> directors,
    List<String> genres,
    Integer releaseYear,
    Integer durationMinutes,
    String contentRating
)
```

### 18.4 Simplified Song Constructor

```java
Song(
    String mediaId,
    String title,
    List<String> artists,
    List<String> genres
)
```

### 18.5 Complete Song Constructor

```java
Song(
    String mediaId,
    String trackId,
    String title,
    List<String> artists,
    String albumName,
    List<String> genres,
    List<Integer> popularity,
    Integer durationMs,
    Boolean explicit,
    Double danceability,
    Double energy,
    Integer key,
    Double loudness,
    Integer mode,
    Double speechiness,
    Double acousticness,
    Double instrumentalness,
    Double liveness,
    Double valence,
    Double tempo,
    Integer timeSignature,
    List<Integer> sourceIndices,
    List<Song.SourceRecord> sourceRecords
)
```

The complete constructor is primarily intended for dataset loading and media containing additional metadata.

### 18.6 Duplicate Handling

MediaStorage rejects duplicate media IDs.

Duplicate titles are permitted because different media objects may have the same title.

Any additional duplicate-title warnings or creator-based duplicate detection should be implemented by the media management component.

---

## 19. Permanently Modifying Media

Media objects are immutable. Existing objects cannot be modified using setter methods.

To permanently modify media:

1. Retrieve the existing media.
2. Construct a replacement object.
3. Preserve the original media ID.
4. Preserve the original media type.
5. Preserve any attributes that are not being changed.
6. Submit the replacement object through `updateMedia()`.

Example:

```java
Book originalBook =
    MediaStorage.getBookById(bookId);

if (originalBook != null) {

    Book updatedBook = new Book(
        originalBook.getMediaId(),
        "Updated Book Title",
        originalBook.getAuthors(),
        originalBook.getGenres(),
        originalBook.getReleaseYear(),
        originalBook.getPageCount(),
        originalBook.getIsbn(),
        originalBook.getAverageRating()
    );

    MediaStorage.updateMedia(updatedBook);
}
```

The update method automatically:

- Saves the replacement object to the changes file.
- Replaces the object in the master catalog.
- Updates the corresponding HashMap entry.

Existing reviews and personal collection references remain associated with the same media ID.

Developers holding older object references or working collections must retrieve the updated object or refresh their collections.

When updating a song containing Spotify metadata, use the complete constructor or another suitable reconstruction approach to preserve attributes that are not being modified.

Using the simplified constructor to replace an existing Spotify song would discard its optional metadata.

---

## 20. Media Deletion

Permanent deletion from the master catalog is not currently implemented.

The proposed design is to preserve the shared media catalog while allowing users to remove media from personal collections such as:

- Favorites
- Playlists
- Personal libraries
- Temporary search results
- Temporary recommendation collections

Example:

```java
favorites.removeIf(
    media -> media.getMediaId().equals(mediaId)
);
```

This operation removes media from the personal collection without removing the original media from MediaStorage.

Associated reviews and other users' references remain available.

The original project plan includes global media deletion and associated review deletion. Replacing global deletion with personal collection removal remains subject to group and assignment approval.

Personal collection removal must not be represented as permanent master catalog deletion.

---

## 21. Personal Collections and User Information

The file `data/users.json` is provided as a starting point for user-related persistence.

Its initial contents are:

```json
[]
```

The user management and personal collection components are responsible for defining and maintaining the user data structure.

MediaStorage does not currently provide a user management API.

### 21.1 Recommended Reference-Based Storage

Personal collections should store media IDs rather than complete copies of media objects.

An illustrative user structure is:

```json
[
    {
        "username": "ExampleUser",
        "favorites": [
            "SONG_example-id",
            "BOOK_example-id"
        ],
        "playlists": [
            {
                "name": "Example Playlist",
                "mediaIds": [
                    "SONG_example-id"
                ]
            }
        ]
    }
]
```

This structure is an example, not an enforced user schema.

Developers responsible for user information and personal collections should coordinate their final schema.

### 21.2 Adding Media to a Personal Collection

```java
ArrayList<String> favoriteIds =
    new ArrayList<>();

Media selectedMedia =
    MediaStorage.getMediaById(mediaId);

if (selectedMedia != null) {

    String selectedId =
        selectedMedia.getMediaId();

    if (!favoriteIds.contains(selectedId)) {
        favoriteIds.add(selectedId);
    }
}
```

The user management component is responsible for saving the updated collection.

### 21.3 Reconstructing Personal Collections

```java
ArrayList<Media> favorites =
    new ArrayList<>();

for (String mediaId : favoriteIds) {

    Media media =
        MediaStorage.getMediaById(mediaId);

    if (media != null) {
        favorites.add(media);
    }
}
```

This retrieves the current media objects from the master catalog without searching the entire dataset for each item.

### 21.4 Removing Media from Personal Collections

```java
favoriteIds.remove(mediaId);
```

The updated list must then be saved through the user management component.

Removing an ID from a personal collection does not delete the media from MediaStorage.

---

## 22. JavaFX Integration

JavaFX components should retain references to actual Media objects whenever possible.

For example, a TableView containing Media objects can retrieve the selected object directly.

```java
Media selectedMedia =
    mediaTable.getSelectionModel().getSelectedItem();

if (selectedMedia != null) {

    String mediaId =
        selectedMedia.getMediaId();

    System.out.println(mediaId);
}
```

The selected media ID can then be used for:

- Adding reviews
- Retrieving reviews
- Adding favorites
- Adding playlist entries
- Retrieving detailed media information
- Permanently updating media

Developers should not attempt to reconstruct media IDs from displayed titles.

Multiple media objects may have identical titles.

JavaFX collections should be refreshed when permanent changes need to be displayed.

---

## 23. MediaManager Integration

MediaManager provides an additional interface to the shared MediaStorage system.

```java
MediaManager mediaManager =
    new MediaManager();
```

### Public Methods

| Method | Return Type |
|---|---|
| `addMedia(Media media)` | void |
| `getMediaList()` | ArrayList&lt;Media&gt; |
| `findMediaById(String mediaId)` | Media |
| `getMediaByType(MediaType mediaType)` | ArrayList&lt;Media&gt; |

### Retrieving All Media

```java
ArrayList<Media> allMedia =
    mediaManager.getMediaList();
```

This creates a working collection containing books, movies, and songs in that order.

Calling this method loads all three catalogs if they have not already been loaded.

When only one media category is needed, use `getMediaByType()` instead.

### Retrieving Media by ID

```java
Media media =
    mediaManager.findMediaById(mediaId);
```

MediaManager delegates retrieval and storage operations to MediaStorage.

Multiple MediaManager instances access the same shared media catalogs.

---

## 24. Review System Integration

Reviews are associated with media through their media IDs.

Reviews are stored separately from media in:

```text
reviews.json
```

### 24.1 ReviewManager Public API

| Method | Return Type |
|---|---|
| `addReview(Review review)` | void |
| `getReviewsForMedia(String mediaId)` | List&lt;Review&gt; |
| `getAllReviews()` | List&lt;Review&gt; |
| `getReviewById(String reviewId)` | Review |
| `editReview(String reviewId, int rating, String comment)` | boolean |
| `deleteReview(String reviewId)` | boolean |
| `deleteReviewsForMedia(String mediaId)` | void |
| `getAverageRating(String mediaId)` | double |

### 24.2 ReviewController Public API

ReviewController exposes the same review retrieval, modification, and deletion operations.

Its review creation method accepts individual review attributes:

```java
public void addReview(
    String mediaId,
    String username,
    int rating,
    String comment
);
```

### 24.3 Shared ReviewManager Instance

Unlike MediaStorage, ReviewManager is not a singleton.

The application should create one shared ReviewManager instance and pass it to components that require review access.

```java
MediaManager mediaManager =
    new MediaManager();

ReviewManager reviewManager =
    new ReviewManager();

ReviewController reviewController =
    new ReviewController(reviewManager);

RecommendationEngine recommendationEngine =
    new RecommendationEngine();
```

Avoid creating independent ReviewManager instances throughout the application.

The default ReviewController constructor creates a new ReviewManager internally.

Using multiple independent ReviewManager instances can result in outdated review information and conflicting saves.

### 24.4 Adding a Review

```java
Media media =
    MediaStorage.getMediaById(mediaId);

if (media != null) {

    reviewController.addReview(
        media.getMediaId(),
        "ExampleUser",
        5,
        "Excellent media."
    );
}
```

Ratings must be integers between 1 and 5.

Media ID, username, and comment must not be null or blank.

The review system does not independently verify whether a media ID exists in MediaStorage. Developers should retrieve and validate the media before submitting a review.

### 24.5 Retrieving Reviews

```java
List<Review> reviews =
    reviewManager.getReviewsForMedia(mediaId);
```

### 24.6 Retrieving Average Ratings

```java
double averageRating =
    reviewManager.getAverageRating(mediaId);
```

If no reviews exist for the media, the method returns `0.0`.

This rating is calculated from MediaMates user reviews, not external dataset ratings.

### 24.7 Editing Reviews

```java
boolean edited =
    reviewController.editReview(
        reviewId,
        4,
        "Updated review."
    );
```

The method returns false if the review ID does not exist.

### 24.8 Deleting Reviews

```java
boolean deleted =
    reviewController.deleteReview(reviewId);
```

To delete every review associated with a media ID:

```java
reviewController.deleteReviewsForMedia(mediaId);
```

Bulk review deletion does not delete the associated media object.

It should not be called when removing media from a user's favorites or playlists.

### 24.9 Review Attributes

| Method | Return Type |
|---|---|
| `getReviewId()` | String |
| `getMediaId()` | String |
| `getUsername()` | String |
| `getRating()` | int |
| `getComment()` | String |
| `getDate()` | LocalDateTime |

Unlike media objects, Review objects are mutable.

Review collections returned by the manager are shallow copies containing references to existing Review objects.

Developers should use the review manager or controller methods when editing reviews to ensure changes are saved.

Directly calling `setRating()` or `setComment()` does not automatically save the changes.

### 24.10 Review Persistence Limitations

ReviewStorage writes directly to `reviews.json`.

The review system modifies its in-memory collection before saving.

Consequently, review persistence does not currently provide the same atomic replacement and failed-save recovery protections as MediaStorage.

---

## 25. Recommendation Engine Integration

The RecommendationEngine uses MediaManager and ReviewManager to retrieve media and review information.

```java
RecommendationEngine recommendationEngine =
    new RecommendationEngine();
```

### 25.1 Favorite Genre Method

```java
public String favoriteGenre(
    MediaManager mediaManager,
    ReviewManager reviewManager,
    String currentUser,
    MediaType mediaType
);
```

Example:

```java
String favoriteGenre =
    recommendationEngine.favoriteGenre(
        mediaManager,
        reviewManager,
        currentUser,
        MediaType.SONG
    );
```

The method identifies the most frequently reviewed eligible genre for the current user.

If no eligible personal preference exists, it may select a random eligible genre.

If no eligible genre exists, it returns null.

### 25.2 Recommendation Method

```java
public ArrayList<Media> recommendMedia(
    MediaManager mediaManager,
    ReviewManager reviewManager,
    String currentUser,
    MediaType mediaType
);
```

Example:

```java
ArrayList<Media> recommendations =
    recommendationEngine.recommendMedia(
        mediaManager,
        reviewManager,
        currentUser,
        MediaType.SONG
    );
```

### 25.3 Current Recommendation Behavior

The recommendation engine:

- Supports media containing multiple genres.
- Normalizes genre text using trimming and lowercase conversion.
- Restricts results to the requested media category.
- Uses the current user's review history.
- Counts reviewed genres regardless of the rating assigned.
- Considers genres with existing review activity.
- Excludes media already reviewed by the current user.
- Selects up to three eligible media objects based on average review ratings.
- Uses random eligible genres as a fallback.
- Returns an empty collection when no eligible genre exists.

Recommendations are not guaranteed to be returned in descending rating order.

Media without reviews has an average review rating of `0.0`.

The engine does not currently return a separate explanation for each recommendation.

Recommendation explanations and additional recommendation behavior remain the responsibility of the recommendation component.

---

## 26. Persistent Media Storage

MediaStorage maintains separate files for original media and saved changes.

### Original Catalogs

```text
data/songs.json
data/books.json
data/movies.json
```

### Changes Files

```text
data/changes/songs_changes.json
data/changes/books_changes.json
data/changes/movies_changes.json
```

The original catalogs are preserved.

When a media category is loaded for the first time, MediaStorage:

1. Reads the original JSON catalog.
2. Reads the corresponding changes file, if present.
3. Matches existing records by media ID.
4. Replaces original records with saved modifications.
5. Appends newly added media.
6. Builds the HashMap index.
7. Stores the merged catalog in memory.
8. Creates an unmodifiable catalog view.

A missing changes file is treated as an empty collection of changes.

A missing or unreadable original catalog causes loading to fail.

The original catalog order is preserved during merging. The order of newly added media after restarting is not guaranteed because saved changes are maintained in HashMaps.

---

## 27. Saving Media Changes

Permanent media changes are saved automatically when using:

```java
MediaStorage.createSong(...);

MediaStorage.createBook(...);

MediaStorage.createMovie(...);

MediaStorage.addMedia(...);

MediaStorage.updateMedia(...);
```

A separate save call is not required.

### 27.1 Save Procedure

When saving a media addition or modification:

1. A temporary copy of the existing changes map is created.
2. The new or modified media record is inserted.
3. A temporary JSON file is created in the destination directory.
4. The updated changes collection is serialized into the temporary file.
5. The previous changes file is replaced using an atomic move.
6. The in-memory changes map is updated.
7. The master catalog and HashMap index are updated.

If the file-saving operation fails, an exception is thrown before the corresponding in-memory media update is performed.

Atomic replacement requires support from the underlying filesystem.

The implementation does not provide database transaction guarantees or guaranteed recovery from every possible system or power failure.

### 27.2 Configurable Changes Directory

The default changes directory can be overridden using the Java system property:

```text
mediamates.changesDirectory
```

Example:

```java
System.setProperty(
    "mediamates.changesDirectory",
    "temporary-test-directory"
);
```

The property must be configured before MediaStorage is initialized.

This functionality is primarily intended for isolated testing.

---

## 28. Input Validation and Error Handling

Media objects validate required attributes during construction.

### 28.1 Validation Rules

| Attribute | Validation |
|---|---|
| Media ID | Nonblank, correct category prefix, nonblank identifier |
| Title | Non-null and nonblank |
| Required creator lists | At least one nonblank value |
| Genres | At least one nonblank value |
| Release year | Between 1 and 9999 when provided or required |
| Page count | Greater than zero when provided |
| Movie duration | Required and greater than zero |
| Song duration | Greater than zero when provided |
| Review rating | Integer between 1 and 5 |
| Review username | Non-null and nonblank |
| Review comment | Non-null and nonblank |

Invalid media constructor inputs generally result in an IllegalArgumentException.

Media validation does not automatically trim text, remove duplicate genres, validate ISBN formats, or validate all optional Spotify metadata ranges.

### 28.2 Storage Errors

| Situation | Behavior |
|---|---|
| Unknown media ID | Returns null |
| Null or blank universal lookup ID | Returns null |
| Null media type in `getMediaByType()` | Returns empty ArrayList |
| Null media type in `generateMediaId()` | IllegalArgumentException |
| Duplicate media ID during addition | IllegalArgumentException |
| Updating nonexistent media | IllegalArgumentException |
| Attempting to change media type | IllegalArgumentException |
| Modifying an unmodifiable collection | UnsupportedOperationException |
| Duplicate IDs within a loaded catalog | IllegalStateException |
| Missing or unreadable original JSON | Loading exception |
| JSON read or write I/O failure | RuntimeException |

Example:

```java
try {

    Book book = MediaStorage.createBook(
        title,
        authors,
        genres,
        releaseYear,
        pageCount,
        isbn
    );

    System.out.println("Book saved successfully.");

} catch (IllegalArgumentException e) {

    System.out.println(
        "Invalid input: " + e.getMessage()
    );

} catch (RuntimeException e) {

    System.out.println(
        "Storage error: " + e.getMessage()
    );
}
```

Application components should display appropriate error messages rather than reporting unsuccessful operations as successful.

---

## 29. Data Structures and Time Complexity

MediaStorage uses several data structures to support efficient media access.

### ArrayList

Used for:

- Master media catalogs
- Working collections
- Ordered search results
- Recommendation results
- Iteration and sorting

### HashMap

Used for:

- Media ID indexes
- Saved media changes
- Efficient ID-based retrieval

### HashSet

Used during catalog merging to detect duplicate media IDs and distinguish new media from existing records.

### Time Complexity

Let:

- n = number of media objects in the relevant catalog
- c = number of saved media changes
- g = number of genres associated with a media object
- k = number of media IDs in a personal collection

| Operation | Time Complexity |
|---|---|
| Cached catalog retrieval | O(1) |
| Cached media ID lookup | O(1) average |
| Creating a working collection | O(n) |
| Linear title search | O(n) |
| Linear genre search | O(n × g), using maximum genres per item |
| Comparison-based list sorting | O(n log n) |
| Catalog merging | O(n + c) average |
| Building a media ID index | O(n) average |
| Replacing an existing catalog object | O(n) |
| Retrieving k personal collection references | O(k) average |

These complexities describe the relevant in-memory operations.

Initial catalog loading additionally requires JSON parsing, disk access, merging, and index construction.

Persistent additions and modifications require copying and serializing the saved changes collection. Therefore, the complete persistent write operation is not O(1).

Review lookups and recommendation processing also have their own iteration costs.

### Example

A personal collection containing 20 media IDs can retrieve its media through approximately 20 HashMap lookups after the required catalogs are loaded.

This avoids repeatedly scanning the entire media catalog for each personal collection entry.

---

## 30. Testing and Verification

The backend includes standalone Java test classes.

### 30.1 MediaStorageTest

Tests storage and model functionality, including:

- Singleton behavior
- Catalog loading
- Cached retrieval
- Media ID lookups
- Working collection independence
- Media ID generation
- Media validation
- JSON serialization and deserialization
- Media creation and modification

### 30.2 MediaPersistenceTest

Tests persistent storage behavior, including:

- Loading saved media additions
- Loading saved media modifications
- JSON changes file creation
- Permanent media additions
- Permanent media modifications
- Restart recovery
- Failed-save handling
- Recovery following a failed save

Persistence testing uses a configurable temporary changes directory.

### 30.3 MediaRestartTest

Verifies that saved media additions and modifications can be recovered in a fresh JVM.

This test is intended to be executed through MediaPersistenceTest with the appropriate testing directory supplied.

### 30.4 BackendIntegrationTest

Tests:

- MediaManager access to MediaStorage
- Media ID retrieval
- Shared media object references
- Shared catalogs across manager instances
- Protection of the master catalog from working collection modifications

This test uses read-only access to the production media catalog.

### 30.5 RecommendationIntegrationTest

Contains 33 automated checks covering:

| Testing Category | Automated Checks |
|---|---:|
| Media and recommendation integration | 14 |
| Shared review access | 3 |
| Bulk review deletion | 5 |
| Invalid review inputs | 11 |
| Total | 33 |

The test also executes ReviewControllerTest within its isolated testing environment.

RecommendationIntegrationTest creates a temporary working directory containing independent media and review JSON files.

A child JVM executes the tests from that directory.

The parent process verifies the child exit code and removes the temporary files afterward.

### 30.6 ReviewControllerTest

Tests:

- Review creation
- Average rating calculation
- Review modification
- Review deletion

**Important:** Running ReviewControllerTest directly from the production project directory writes to the production `reviews.json` file.

Use RecommendationIntegrationTest to execute this test within an isolated environment.

### 30.7 Testing Limitations

- Some tests depend on specific dataset sizes and Spotify records.
- Dataset-dependent expectations must be updated when the book and movie catalogs are populated.
- Some older tests require manual inspection of printed Boolean results.
- RecommendationIntegrationTest currently uses a Windows-specific Java executable path.
- Recommendation testing primarily covers song recommendations and category isolation.
- Bulk review deletion tests do not test global media deletion.
- Testing does not establish thread safety or protection against every possible storage failure.

The existing tests have previously been executed during backend development. This documentation review verified the current production interfaces and inspected available test source code, but did not rerun the complete test suite.

The latest test source review did not include the complete MediaStorageTest or the beginning of MediaPersistenceTest.

---

## 31. Developer Responsibilities

### Media Management Component

Responsible for:

- Search algorithms
- Sorting algorithms
- Media display logic
- Additional duplicate detection
- User-facing media creation and modification workflows

Use MediaStorage or MediaManager to retrieve and persist media.

### Review Component

Responsible for:

- Review creation
- Review modification
- Review deletion
- Review retrieval
- Rating calculations

Use the shared ReviewManager instance and associate reviews with valid media IDs.

### Recommendation Component

Responsible for:

- Recommendation algorithms
- Genre preference analysis
- Review-based recommendations
- Recommendation explanations

Use the shared MediaManager and ReviewManager interfaces.

### User and Personal Collection Components

Responsible for:

- Defining the user data schema
- Loading and saving user information
- Favorites
- Playlists
- Personal media references

Use media IDs to reference objects in the shared catalog.

### JavaFX Component

Responsible for:

- Application navigation
- User interface controls
- Displaying media and reviews
- Handling selected media objects
- Calling backend methods
- Refreshing displayed collections
- Displaying validation and storage errors
- Maintaining shared manager instances

### Storage and Integration Component

Responsible for:

- Media models
- Original media datasets
- Media storage API
- Persistent media changes
- Media ID indexing
- Backend compatibility
- Storage and integration testing

---

## 32. Current Design Limitations

The current backend is designed for a local desktop application with:

- One running application instance
- One active user at a time
- Local JSON storage
- Sequential storage operations
- Shared in-memory media catalogs

The current implementation does not provide:

- Thread-safe storage operations
- Concurrent application instance synchronization
- Network-based storage
- Database transactions
- User authentication
- User authorization
- Automatic synchronization between independent ReviewManager instances
- Permanent global media deletion
- A completed user persistence API
- Automatic refresh of previously created working collections

These limitations define the scope of the current implementation and may be addressed in future development.

---

## 33. General Integration Rules

1. Use the shared `model` package for all media classes.
2. Use `getMediaId()` rather than `getId()`.
3. Treat genres and creators as lists rather than single Strings.
4. Use MediaStorage or MediaManager to retrieve media.
5. Do not directly modify the original media JSON files during normal application operation.
6. Use modifiable working collections for searching, sorting, filtering, and temporary removal.
7. Use the appropriate creation method or `addMedia()` to permanently add media.
8. Use `updateMedia()` to permanently replace existing media.
9. Preserve media IDs when modifying media.
10. Do not add media again after using a creation method.
11. Store media IDs in personal collections instead of duplicating complete media objects.
12. Check for null media lookup results.
13. Handle nullable optional attributes.
14. Share one ReviewManager instance across application components.
15. Use review manager or controller methods when modifying reviews.
16. Refresh working collections when permanent media changes must be reflected.
17. Do not run production-writing tests against actual user data.
18. Do not assume that removing media from a working collection deletes it from the master catalog.

---

## 34. Current Integration Status

The media storage API and shared media models are implemented.

MediaManager, ReviewController, ReviewManager, and RecommendationEngine have been integrated with the shared backend interfaces.

The song catalog contains 89,740 unique media records from the prepared Spotify dataset.

The book and movie catalogs are currently awaiting population.

The user JSON file has been initialized, but its final schema and persistence implementation remain the responsibility of the corresponding application components.

Remaining project considerations include:

- Populating the book and movie datasets.
- Updating dataset-dependent test expectations.
- Executing final backend and application integration tests.
- Confirming the global media deletion requirement.
- Confirming whether release year is mandatory for songs.
- Completing teammate-owned search, sorting, recommendation explanation, and personal collection functionality.
- Connecting the completed backend functionality to JavaFX.

---

## 35. Conclusion

The MediaMates storage system provides a centralized and consistent backend interface for accessing and maintaining media information.

The combination of immutable media objects, shared catalogs, independent working collections, HashMap indexing, and persistent JSON changes allows application components to operate without directly managing the underlying media files.

Developers should use the public interfaces documented above to maintain compatibility across the application.

The storage system is responsible for maintaining media information. Application components are responsible for determining how that information is searched, sorted, displayed, reviewed, recommended, and organized into personal collections.

This separation allows individual components to be developed independently while maintaining a shared source of media information.