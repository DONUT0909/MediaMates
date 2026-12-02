package model;

// Shared attributes for every media type.
public abstract class Media {
    private final String mediaId;
    private String title;
    private String genre;

    public Media(String mediaId, String title, String genre) {
        this.mediaId = mediaId;
        this.title = title;
        this.genre = genre;
    }

    public String getMediaId() { return mediaId; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }

    // Each subclass supplies its own category and creator.
    public abstract String getMediaType();
    public abstract String getCreator();

    @Override
    public String toString() {
        return getMediaType() + " - " + title + " by " + getCreator()
                + ", Genre: " + genre + ", ID: " + mediaId;
    }
}
