# Role 1 model contract

This is a proposed shared interface based on the group plan. Confirm the package,
fields, duplicate rule, and JSON format with the group before integrating.
JSON still needs team/instructor approval. These Role 1 model files do not require JavaFX or an external library.
The separate friends package contains a standalone Eclipse demo project.

## Files and ownership

| File / package | Purpose |
| --- | --- |
| `mediamates.model.Media` | Abstract base; common data and validation |
| `mediamates.model.Book` | Book fields; creator means author |
| `mediamates.model.Movie` | Movie fields; creator means director |
| `mediamates.model.Song` | Song fields; creator means artist |
| `mediamates.model.MediaType` | `BOOK`, `MOVIE`, `SONG` |
| `mediamates.data.StarterData` | `public static List<Media> createMedia()` |
| `data/media.json` | Proposed flat JSON array of the same 18 fictional items |
| `mediamates.demo` | Optional console demo and model checks |

Managers, reviews, recommendation logic, JavaFX screens, and file loading/saving
belong to the other roles. They are not implemented in this project.

## Fields and accessors

| Class | Field | Java type | Accessors / constraints |
| --- | --- | --- | --- |
| Media | id | String | `getId()` only; immutable, trimmed, nonblank |
| Media | title | String | `getTitle()`, `setTitle(String)`; trimmed, nonblank |
| Media | creator | String | `getCreator()`, `setCreator(String)`; trimmed, nonblank |
| Media | genre | String | `getGenre()`, `setGenre(String)`; trimmed, nonblank |
| Media | releaseYear | int | `getReleaseYear()`, `setReleaseYear(int)`; 1 through 9999 |
| Media | type | MediaType | `getType()`; determined by the concrete class |
| Book | pageCount | int | `getPageCount()`, `setPageCount(int)`; greater than zero |
| Book | isbn | String | `getIsbn()`, `setIsbn(String)`; optional |
| Movie | durationMinutes | int | `getDurationMinutes()`, `setDurationMinutes(int)`; greater than zero |
| Movie | contentRating | String | `getContentRating()`, `setContentRating(String)`; optional |
| Song | durationSeconds | int | `getDurationSeconds()`, `setDurationSeconds(int)`; greater than zero |
| Song | album | String | `getAlbum()`, `setAlbum(String)`; optional |

Invalid required values throw `IllegalArgumentException`. A failed individual
setter leaves its field unchanged. Optional strings are trimmed and null becomes
`""`. ISBN is stored as optional text; checksum validation is not implemented.
Content rating is metadata such as `"Not Rated"`, not a review's numeric rating.
Future release years are allowed within the documented range. Text case and
internal spacing are preserved for display.

## Constructors

Use these public constructors when loading existing IDs:

```java
Book(String id, String title, String creator, String genre,
     int releaseYear, int pageCount, String isbn)

Movie(String id, String title, String creator, String genre,
      int releaseYear, int durationMinutes, String contentRating)

Song(String id, String title, String creator, String genre,
     int releaseYear, int durationSeconds, String album)
```

Each class also has a constructor with the same parameter order but without the
first `id` argument. It generates a UUID for a new user-created item. `Media` is
abstract, so instantiate a `Book`, `Movie`, or `Song`.

```java
import mediamates.model.Book;
import mediamates.model.Media;

Media newBook = new Book("A New Beginning", "Casey Rowan", "Adventure",
        2026, 240, "");
String mediaIdForReview = newBook.getId();
```

## Identity and possible duplicates

- Every ID must be globally unique across books, movies, and songs. IDs are
  case-sensitive. The manager/storage layer must reject conflicting IDs on add
  or load; individual objects cannot check an entire collection.
- `equals()` and `hashCode()` use only the ID, so editing a title does not change
  identity. Two objects with the same ID compare equal, even across types; this
  is why global ID uniqueness must be checked.
- `a.hasSameTitleTypeAndCreatorAs(b)` flags a possible duplicate when title,
  type, and creator match. Title/creator comparisons ignore case and collapse
  extra whitespace. Null returns false. Different IDs can be possible duplicates.
- Matching titles across different types or different creators are allowed.
  Role 2 should warn on a possible duplicate and allow Cancel/Continue as the
  plan requests. The models do not automatically block matching titles.
- Reviews should reference `getId()`. Role 2/3 handle removing connected reviews
  when an item is deleted.

## Proposed JSON format for Role 6

The root is an array. `type` is an uppercase string matching a `MediaType` name;
it is computed by `getType()` in Java rather than stored in a mutable model field.

| JSON type | Common fields | Additional fields |
| --- | --- | --- |
| BOOK | id, type, title, creator, genre, releaseYear | pageCount, isbn |
| MOVIE | id, type, title, creator, genre, releaseYear | durationMinutes, contentRating |
| SONG | id, type, title, creator, genre, releaseYear | durationSeconds, album |

Required text and integers follow the model constraints. Optional text can be
absent, null, or empty; the loader should pass null/empty to the constructor.
Each record should contain only its type's fields. Match the discriminator to
the appropriate concrete constructor. Because `Media` is abstract and its ID is
final, use explicit mapping or a suitable JSON adapter rather than assuming
default reflection can deserialize `List<Media>`. Unknown types, missing required
fields, duplicate IDs, malformed JSON, and file errors must be handled by Role 6.

`StarterData.createMedia()` creates a new mutable list and new objects every call.
It is a Java alternative to the starter JSON, not a JSON reader. Use one seed
source on the first run only. On later starts load the saved dataset, including
an intentionally empty one, so edits/deletions survive. Do not combine the seed
list with the JSON or re-add it at every launch. The Role 1 demo creates temporary
in-memory data and does not save changes.

The 18 fictional records have stable IDs (`BOOK-001` through `BOOK-006`, and the
same pattern for MOVIE/SONG). There are six records per type and repeated genres
within each type. The book and movie titled `Signal at Dawn` illustrate allowed
matching titles across types. No reviews or actual ISBNs are provided.

## Integration notes

Keep the model/data packages separate from GUI code. JavaFX controls can call
the standard getters or use lambdas to read values; these models do not expose
JavaFX observable properties. Refresh the view after model edits as appropriate.
Role 2 should validate a complete edit before applying several setters, because
individual setters do not make a multi-field edit atomic. The numeric setters
take integers; parsing text input and displaying errors belong to the GUI/manager.

Copy `mediamates.model` and `mediamates.data` into the existing team's source
folder, keeping package declarations consistent. Copy the proposed JSON if the
team chooses it. Do not replace the team's `MainApp`, module descriptor, Eclipse
settings, or build configuration with the standalone project's settings.
