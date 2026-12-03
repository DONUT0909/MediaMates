package model;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

public final class Song implements Media {

    // Identification
    private final String mediaId;
    private final String trackId;

    // General information
    private final String title;
    private final List<String> artists;
    private final String albumName;
    private final List<String> genres;

    // Track information
    private final List<Integer> popularity;
    private final Integer durationMs;
    private final Boolean explicit;

    // Audio characteristics
    private final Double danceability;
    private final Double energy;
    private final Integer key;
    private final Double loudness;
    private final Integer mode;
    private final Double speechiness;
    private final Double acousticness;
    private final Double instrumentalness;
    private final Double liveness;
    private final Double valence;
    private final Double tempo;
    private final Integer timeSignature;

    // Original dataset information
    private final List<Integer> sourceIndices;
    private final List<SourceRecord> sourceRecords;

    @JsonCreator
    public Song(
            @JsonProperty("mediaId") String mediaId,
            @JsonProperty("trackId") String trackId,
            @JsonProperty("title") String title,
            @JsonProperty("artists") List<String> artists,
            @JsonProperty("albumName") String albumName,
            @JsonProperty("genres") List<String> genres,
            @JsonProperty("popularity") List<Integer> popularity,
            @JsonProperty("durationMs") Integer durationMs,
            @JsonProperty("explicit") Boolean explicit,
            @JsonProperty("danceability") Double danceability,
            @JsonProperty("energy") Double energy,
            @JsonProperty("key") Integer key,
            @JsonProperty("loudness") Double loudness,
            @JsonProperty("mode") Integer mode,
            @JsonProperty("speechiness") Double speechiness,
            @JsonProperty("acousticness") Double acousticness,
            @JsonProperty("instrumentalness") Double instrumentalness,
            @JsonProperty("liveness") Double liveness,
            @JsonProperty("valence") Double valence,
            @JsonProperty("tempo") Double tempo,
            @JsonProperty("timeSignature") Integer timeSignature,
            @JsonProperty("sourceIndices") List<Integer> sourceIndices,
            @JsonProperty("sourceRecords") List<SourceRecord> sourceRecords) {
        this.mediaId = MediaValidation.requireMediaId(mediaId, MediaType.SONG);
        this.trackId = trackId;
        this.title = MediaValidation.requireText(title, "Title");
        this.artists = MediaValidation.requireList(artists, "Artists");
        this.albumName = albumName;
        this.genres = MediaValidation.requireList(genres, "Genres");
        this.popularity = popularity == null
                ? List.of()
                : List.copyOf(popularity);
        this.durationMs = MediaValidation.optionalPositive(durationMs, "Duration");
        this.explicit = explicit;
        this.danceability = danceability;
        this.energy = energy;
        this.key = key;
        this.loudness = loudness;
        this.mode = mode;
        this.speechiness = speechiness;
        this.acousticness = acousticness;
        this.instrumentalness = instrumentalness;
        this.liveness = liveness;
        this.valence = valence;
        this.tempo = tempo;
        this.timeSignature = timeSignature;
        this.sourceIndices = sourceIndices == null
                ? List.of()
                : List.copyOf(sourceIndices);
        this.sourceRecords = sourceRecords == null
                ? List.of()
                : List.copyOf(sourceRecords);

    }

    // Creates a manually added song without requiring Spotify metadata
    public Song(
            String mediaId,
            String title,
            List<String> artists,
            List<String> genres) {

        this(
                mediaId,
                null, // trackId
                title,
                artists,
                null, // albumName
                genres,
                List.of(), // popularity
                null, // durationMs
                null, // explicit
                null, // danceability
                null, // energy
                null, // key
                null, // loudness
                null, // mode
                null, // speechiness
                null, // acousticness
                null, // instrumentalness
                null, // liveness
                null, // valence
                null, // tempo
                null, // timeSignature
                List.of(), // sourceIndices
                List.of() // sourceRecords
        );
    }

    // Identification

    @Override
    @JsonIgnore
    public MediaType getType() {
        return MediaType.SONG;
    }

    @Override
    public String getMediaId() {
        return mediaId;
    }

    public String getTrackId() {
        return trackId;
    }

    // General information

    @Override
    public String getTitle() {
        return title;
    }

    public List<String> getArtists() {
        return artists;
    }

    public String getAlbumName() {
        return albumName;
    }

    @Override
    public List<String> getGenres() {
        return genres;
    }

    // Track information

    public List<Integer> getPopularity() {
        return popularity;
    }

    public Integer getDurationMs() {
        return durationMs;
    }

    public Boolean isExplicit() {
        return explicit;
    }

    // Audio characteristics

    public Double getDanceability() {
        return danceability;
    }

    public Double getEnergy() {
        return energy;
    }

    public Integer getKey() {
        return key;
    }

    public Double getLoudness() {
        return loudness;
    }

    public Integer getMode() {
        return mode;
    }

    public Double getSpeechiness() {
        return speechiness;
    }

    public Double getAcousticness() {
        return acousticness;
    }

    public Double getInstrumentalness() {
        return instrumentalness;
    }

    public Double getLiveness() {
        return liveness;
    }

    public Double getValence() {
        return valence;
    }

    public Double getTempo() {
        return tempo;
    }

    public Integer getTimeSignature() {
        return timeSignature;
    }

    // Original dataset information

    public List<Integer> getSourceIndices() {
        return sourceIndices;
    }

    public List<SourceRecord> getSourceRecords() {
        return sourceRecords;
    }

    // Original dataset record
    public record SourceRecord(
            int sourceIndex,
            int popularity,
            List<String> genres) {
        public SourceRecord {
            genres = List.copyOf(genres);
        }
    }
}