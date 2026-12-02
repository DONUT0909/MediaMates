package model;

// Inherits ID, title and genre from Media.
public class Song extends Media {
    private String artist;
    private String album;

    public Song(String mediaId, String title, String genre, String artist, String album) {
        // Initialize the shared attributes.
        super(mediaId, title, genre);
        this.artist = artist;
        this.album = album;
    }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }
    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    @Override
    public String getCreator() { return artist; }

    @Override
    public String getMediaType() { return "Song"; }
}
