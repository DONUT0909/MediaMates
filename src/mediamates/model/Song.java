package mediamates.model;

/** A song's creator is its artist. Duration is stored in seconds. */
public final class Song extends Media {
    private int durationSeconds;
    private String album;

    public Song(String id, String title, String creator, String genre,
            int releaseYear, int durationSeconds, String album) {
        super(id, title, creator, genre, releaseYear);
        this.durationSeconds = requirePositive(durationSeconds, "durationSeconds");
        this.album = optionalText(album);
    }

    public Song(String title, String creator, String genre, int releaseYear,
            int durationSeconds, String album) {
        super(title, creator, genre, releaseYear);
        this.durationSeconds = requirePositive(durationSeconds, "durationSeconds");
        this.album = optionalText(album);
    }

    @Override
    public MediaType getType() {
        return MediaType.SONG;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = requirePositive(durationSeconds, "durationSeconds");
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = optionalText(album);
    }

    @Override
    public String toString() {
        return super.toString() + " | " + durationSeconds + " seconds"
                + (album.isEmpty() ? "" : " | Album: " + album);
    }
}
