package model;

// Inherits ID, title and genre from Media.
public class Book extends Media {
    private String author;

    public Book(String mediaId, String title, String genre, String author) {
        // Initialize the shared attributes.
        super(mediaId, title, genre);
        this.author = author;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    @Override
    public String getCreator() { return author; }

    @Override
    public String getMediaType() { return "Book"; }
}
