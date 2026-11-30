package mediamates.demo;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mediamates.data.StarterData;
import mediamates.model.Book;
import mediamates.model.Media;
import mediamates.model.MediaType;
import mediamates.model.Movie;
import mediamates.model.Song;

/**
 * Small dependency-free checks for Role 1. Run as a Java Application in Eclipse.
 * These checks throw AssertionError directly, so no -ea option is needed.
 */
public final class ModelSelfTest {
    private static int checks;

    private ModelSelfTest() {
    }

    public static void main(String[] args) {
        testConstructionAndEditing();
        testValidation();
        testIdentityAndDuplicates();
        testStarterData();
        System.out.println("All " + checks + " checks passed.");
    }

    private static void testConstructionAndEditing() {
        Book book = new Book(" BOOK-TEST ", " First Light ", " Dana Park ",
                " Adventure ", 2020, 240, " 978-example ");
        check("BOOK-TEST".equals(book.getId()), "ID is trimmed");
        check("First Light".equals(book.getTitle()), "Title is trimmed");
        check("Dana Park".equals(book.getCreator()), "Creator is trimmed");
        check("Adventure".equals(book.getGenre()), "Genre is trimmed");
        check(book.getReleaseYear() == 2020, "Year is retained");
        check(book.getType() == MediaType.BOOK, "Book reports BOOK");
        check(book.getPageCount() == 240, "Book retains its page count");
        check("978-example".equals(book.getIsbn()), "ISBN text is trimmed");

        book.setTitle(" New Title ");
        book.setCreator(" New Author ");
        book.setGenre(" Mystery ");
        book.setReleaseYear(2025);
        book.setPageCount(300);
        book.setIsbn(null);
        check("New Title".equals(book.getTitle()), "Title can be edited");
        check("New Author".equals(book.getCreator()), "Creator can be edited");
        check("Mystery".equals(book.getGenre()), "Genre can be edited");
        check(book.getReleaseYear() == 2025, "Year can be edited");
        check(book.getPageCount() == 300, "Page count can be edited");
        check("".equals(book.getIsbn()), "Missing ISBN becomes empty text");
        check("BOOK-TEST".equals(book.getId()), "Editing keeps the same ID");

        Movie movie = new Movie("MOVIE-TEST", "The Tower", "Lee Reed", "Mystery",
                2021, 95, null);
        check(movie.getType() == MediaType.MOVIE, "Movie reports MOVIE");
        check(movie.getDurationMinutes() == 95, "Movie duration uses minutes");
        check("".equals(movie.getContentRating()), "Missing content rating becomes empty");
        movie.setDurationMinutes(105);
        movie.setContentRating(" Not Rated ");
        check(movie.getDurationMinutes() == 105, "Movie duration can be edited");
        check("Not Rated".equals(movie.getContentRating()), "Content rating is trimmed");

        Song song = new Song("SONG-TEST", "Blue Window", "Rae Vale", "Adventure",
                2022, 210, null);
        check(song.getType() == MediaType.SONG, "Song reports SONG");
        check(song.getDurationSeconds() == 210, "Song duration uses seconds");
        check("".equals(song.getAlbum()), "Missing album becomes empty text");
        song.setDurationSeconds(225);
        song.setAlbum(" Open Roads ");
        check(song.getDurationSeconds() == 225, "Song duration can be edited");
        check("Open Roads".equals(song.getAlbum()), "Album text is trimmed");
    }

    private static void testValidation() {
        expectInvalid(() -> new Book(null, "Title", "Author", "Genre", 2020, 10, ""),
                "Null IDs are rejected");
        expectInvalid(() -> new Book("  ", "Title", "Author", "Genre", 2020, 10, ""),
                "Blank IDs are rejected");
        expectInvalid(() -> new Book("B", null, "Author", "Genre", 2020, 10, ""),
                "Null titles are rejected");
        expectInvalid(() -> new Book("B", " \t ", "Author", "Genre", 2020, 10, ""),
                "Blank titles are rejected");
        expectInvalid(() -> new Book("B", "Title", null, "Genre", 2020, 10, ""),
                "Null creators are rejected");
        expectInvalid(() -> new Book("B", "Title", "Author", " ", 2020, 10, ""),
                "Blank genres are rejected");
        expectInvalid(() -> new Book("B", "Title", "Author", "Genre", 0, 10, ""),
                "Year zero is rejected");
        expectInvalid(() -> new Book("B", "Title", "Author", "Genre", 10000, 10, ""),
                "Years above 9999 are rejected");
        expectInvalid(() -> new Book("B", "Title", "Author", "Genre", 2020, 0, ""),
                "Zero pages are rejected");
        expectInvalid(() -> new Movie("M", "Title", "Director", "Genre", 2020, -1, ""),
                "Negative movie duration is rejected");
        expectInvalid(() -> new Song("S", "Title", "Artist", "Genre", 2020, 0, ""),
                "Zero song duration is rejected");

        Book book = new Book("B", "Title", "Author", "Genre", 2020, 10, "");
        expectInvalid(() -> book.setTitle(" "), "Invalid title edit is rejected");
        check("Title".equals(book.getTitle()), "Rejected title edit retains the old value");
        expectInvalid(() -> book.setCreator(null), "Invalid creator edit is rejected");
        check("Author".equals(book.getCreator()), "Rejected creator edit retains the old value");
        expectInvalid(() -> book.setGenre(""), "Invalid genre edit is rejected");
        check("Genre".equals(book.getGenre()), "Rejected genre edit retains the old value");
        expectInvalid(() -> book.setReleaseYear(-1), "Invalid year edit is rejected");
        check(book.getReleaseYear() == 2020, "Rejected year edit retains the old value");
        expectInvalid(() -> book.setPageCount(-5), "Invalid page edit is rejected");
        check(book.getPageCount() == 10, "Rejected page edit retains the old value");
        book.setReleaseYear(1);
        check(book.getReleaseYear() == 1, "Year 1 is accepted");
        book.setReleaseYear(9999);
        check(book.getReleaseYear() == 9999, "Year 9999 is accepted");

        Movie movie = new Movie("M", "Title", "Director", "Genre", 2020, 90, "");
        expectInvalid(() -> movie.setDurationMinutes(0), "Invalid movie edit is rejected");
        check(movie.getDurationMinutes() == 90, "Rejected movie edit retains the old value");
        Song song = new Song("S", "Title", "Artist", "Genre", 2020, 180, "");
        expectInvalid(() -> song.setDurationSeconds(-1), "Invalid song edit is rejected");
        check(song.getDurationSeconds() == 180, "Rejected song edit retains the old value");
    }

    private static void testIdentityAndDuplicates() {
        Book first = new Book("SAME-ID", "First Title", "Author", "Mystery", 2020, 10, "");
        Book sameId = new Book("SAME-ID", "Other Title", "Other Author", "Adventure", 2021, 20, "");
        Movie sameIdOtherType = new Movie("SAME-ID", "A Movie", "Director", "Mystery", 2022, 90, "");
        check(first.equals(first), "Equality is reflexive");
        check(first.equals(sameId) && sameId.equals(first), "Matching IDs are equal symmetrically");
        check(first.hashCode() == sameId.hashCode(), "Equal objects have equal hash codes");
        check(first.equals(sameIdOtherType), "IDs identify media globally across types");
        check(!first.equals(null), "Media is unequal to null");
        check(!first.equals("SAME-ID"), "Media is unequal to a String");
        Set<Media> identities = new HashSet<Media>();
        identities.add(first);
        first.setTitle("Edited Title");
        check(identities.contains(first), "Editing metadata does not break hashed identity");
        check(identities.contains(sameId), "An equal ID locates the same hashed identity");

        Book titleA = new Book("A", "The   Last Lantern", "Dana  Park", "Mystery", 2020, 10, "");
        Book titleB = new Book("B", " the last lantern ", " DANA PARK ", "Adventure", 2025, 20, "");
        check(titleA.hasSameTitleTypeAndCreatorAs(titleB),
                "Possible duplicates ignore case, spacing, year, and genre");
        check(titleB.hasSameTitleTypeAndCreatorAs(titleA), "Duplicate matching is symmetric");
        check(!titleA.equals(titleB), "Possible duplicates with different IDs remain distinct");
        titleB.setCreator("Another Author");
        check(!titleA.hasSameTitleTypeAndCreatorAs(titleB), "Different creators are allowed");
        titleB.setCreator("Dana Park");
        titleB.setTitle("A Different Story");
        check(!titleA.hasSameTitleTypeAndCreatorAs(titleB), "Different titles are allowed");
        Movie otherType = new Movie("C", "The Last Lantern", "Dana Park", "Mystery", 2020, 90, "");
        check(!titleA.hasSameTitleTypeAndCreatorAs(otherType), "The same title across types is allowed");
        check(!titleA.hasSameTitleTypeAndCreatorAs(null), "Null is not a possible duplicate");

        Book generatedBook = new Book("Title", "Author", "Genre", 2020, 10, "");
        Book anotherBook = new Book("Title", "Author", "Genre", 2020, 10, "");
        Movie generatedMovie = new Movie("Title", "Director", "Genre", 2020, 90, "");
        Song generatedSong = new Song("Title", "Artist", "Genre", 2020, 180, "");
        Set<String> generatedIds = new HashSet<String>();
        for (Media media : new Media[] { generatedBook, anotherBook, generatedMovie, generatedSong }) {
            check(media.getId() != null && !media.getId().trim().isEmpty(), "Generated ID is not blank");
            check(generatedIds.add(media.getId()), "Generated ID is unique in this sample");
        }
    }

    private static void testStarterData() {
        List<Media> first = StarterData.createMedia();
        List<Media> second = StarterData.createMedia();
        check(first.size() == 18, "Starter data has 18 media items");
        check(first != second, "Each factory call returns a new list");
        Set<String> ids = new HashSet<String>();
        Map<MediaType, Integer> counts = new EnumMap<MediaType, Integer>(MediaType.class);
        for (MediaType type : MediaType.values()) {
            counts.put(type, 0);
        }
        for (int i = 0; i < first.size(); i++) {
            Media media = first.get(i);
            check(ids.add(media.getId()), "Starter ID is unique: " + media.getId());
            check(media != second.get(i), "Starter objects are independent: " + media.getId());
            check(media.equals(second.get(i)), "Starter IDs are stable: " + media.getId());
            counts.put(media.getType(), counts.get(media.getType()) + 1);
            for (int j = i + 1; j < first.size(); j++) {
                if (media.hasSameTitleTypeAndCreatorAs(first.get(j))) {
                    throw new AssertionError("Unexpected starter duplicate: " + media.getId());
                }
            }
        }
        for (MediaType type : MediaType.values()) {
            check(counts.get(type) == 6, "Starter data has six items of type " + type);
        }
        String originalTitle = second.get(0).getTitle();
        first.get(0).setTitle("Edited in one list");
        check(originalTitle.equals(second.get(0).getTitle()), "Editing one seed copy leaves another unchanged");
        first.clear();
        check(first.isEmpty(), "Starter list supports manager changes");
        check(second.size() == 18, "Clearing one seed list leaves another unchanged");
        check(StarterData.createMedia().size() == 18, "Later factory calls still return all items");
    }

    private static void expectInvalid(Runnable operation, String message) {
        try {
            operation.run();
        } catch (IllegalArgumentException expected) {
            checks++;
            return;
        }
        throw new AssertionError(message + ": expected IllegalArgumentException");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }
}
