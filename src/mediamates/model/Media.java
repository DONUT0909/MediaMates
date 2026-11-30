package mediamates.model;

import java.util.Locale;
import java.util.UUID;

/**
 * Shared fields for books, movies, and songs. Creator means author, director,
 * or artist, depending on the media type. This class has no GUI or file logic.
 */
public abstract class Media {
    private final String id;
    private String title;
    private String creator;
    private String genre;
    private int releaseYear;

    /** Use an existing ID when rebuilding an item from saved data. */
    protected Media(String id, String title, String creator, String genre,
            int releaseYear) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
        this.creator = requireText(creator, "creator");
        this.genre = requireText(genre, "genre");
        this.releaseYear = requireYear(releaseYear);
    }

    /** Create a new item with an automatically generated UUID. */
    protected Media(String title, String creator, String genre, int releaseYear) {
        this(UUID.randomUUID().toString(), title, creator, genre, releaseYear);
    }

    public final String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = requireText(title, "title");
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = requireText(creator, "creator");
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = requireText(genre, "genre");
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = requireYear(releaseYear);
    }

    /** The concrete class fixes the type; there is no type setter. */
    public abstract MediaType getType();

    /**
     * Flags a possible duplicate, ignoring case and extra whitespace in title
     * and creator. Matching items are allowed; MediaManager decides whether
     * to warn the user. Identity is determined separately by ID.
     */
    public boolean hasSameTitleTypeAndCreatorAs(Media other) {
        return other != null
                && getType() == other.getType()
                && duplicateText(title).equals(duplicateText(other.title))
                && duplicateText(creator).equals(duplicateText(other.creator));
    }

    private static String duplicateText(String value) {
        return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    protected static String optionalText(String value) {
        return value == null ? "" : value.trim();
    }

    protected static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than 0.");
        }
        return value;
    }

    private static int requireYear(int value) {
        if (value < 1 || value > 9999) {
            throw new IllegalArgumentException("releaseYear must be between 1 and 9999.");
        }
        return value;
    }

    /** IDs must be globally unique across all media types. */
    @Override
    public final boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Media)) {
            return false;
        }
        Media other = (Media) object;
        return id.equals(other.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return getType() + " [" + id + "] " + title + " by " + creator
                + " (" + releaseYear + ", " + genre + ")";
    }
}
