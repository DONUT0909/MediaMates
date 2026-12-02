package model;

// Inherits ID, title and genre from Media.
public class Movie extends Media {
    private String director;
    private int releaseYear;

    public Movie(String mediaId, String title, String genre, String director, int releaseYear) {
        // Initialize the shared attributes.
        super(mediaId, title, genre);
        this.director = director;
        this.releaseYear = releaseYear;
    }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    @Override
    public String getCreator() { return director; }

    @Override
    public String getMediaType() { return "Movie"; }
}
