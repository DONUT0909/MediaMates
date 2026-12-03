package mediamates.model;

/** A movie's creator is its director. Content rating is optional metadata. */
public final class Movie extends Media {
    private int durationMinutes;
    private String contentRating;

    public Movie(String id, String title, String creator, String genre,
            int releaseYear, int durationMinutes, String contentRating) {
        super(id, title, creator, genre, releaseYear);
        this.durationMinutes = requirePositive(durationMinutes, "durationMinutes");
        this.contentRating = optionalText(contentRating);
    }

    public Movie(String title, String creator, String genre, int releaseYear,
            int durationMinutes, String contentRating) {
        super(title, creator, genre, releaseYear);
        this.durationMinutes = requirePositive(durationMinutes, "durationMinutes");
        this.contentRating = optionalText(contentRating);
    }

    @Override
    public MediaType getType() {
        return MediaType.MOVIE;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = requirePositive(durationMinutes, "durationMinutes");
    }

    public String getContentRating() {
        return contentRating;
    }

    public void setContentRating(String contentRating) {
        this.contentRating = optionalText(contentRating);
    }

    @Override
    public String toString() {
        return super.toString() + " | " + durationMinutes + " minutes"
                + (contentRating.isEmpty() ? "" : " | Content rating: " + contentRating);
    }
}
