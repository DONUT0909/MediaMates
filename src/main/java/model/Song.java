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
    private final int durationMs;
    private final boolean explicit;

    // Audio characteristics
    private final double danceability;
    private final double energy;
    private final int key;
    private final double loudness;
    private final int mode;
    private final double speechiness;
    private final double acousticness;
    private final double instrumentalness;
    private final double liveness;
    private final double valence;
    private final double tempo;
    private final int timeSignature;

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
        @JsonProperty("durationMs") int durationMs,
        @JsonProperty("explicit") boolean explicit,
        @JsonProperty("danceability") double danceability,
        @JsonProperty("energy") double energy,
        @JsonProperty("key") int key,
        @JsonProperty("loudness") double loudness,
        @JsonProperty("mode") int mode,
        @JsonProperty("speechiness") double speechiness,
        @JsonProperty("acousticness") double acousticness,
        @JsonProperty("instrumentalness") double instrumentalness,
        @JsonProperty("liveness") double liveness,
        @JsonProperty("valence") double valence,
        @JsonProperty("tempo") double tempo,
        @JsonProperty("timeSignature") int timeSignature,
        @JsonProperty("sourceIndices") List<Integer> sourceIndices,
        @JsonProperty("sourceRecords") List<SourceRecord> sourceRecords
    ) {
        this.mediaId = mediaId;
        this.trackId = trackId;
        this.title = title;
        this.artists = List.copyOf(artists);
        this.albumName = albumName;
        this.genres = List.copyOf(genres);
        this.popularity = List.copyOf(popularity);
        this.durationMs = durationMs;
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
        this.sourceIndices = List.copyOf(sourceIndices);
        this.sourceRecords = List.copyOf(sourceRecords);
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

    public int getDurationMs() {
        return durationMs;
    }

    public boolean isExplicit() {
        return explicit;
    }

    // Audio characteristics

    public double getDanceability() {
        return danceability;
    }

    public double getEnergy() {
        return energy;
    }

    public int getKey() {
        return key;
    }

    public double getLoudness() {
        return loudness;
    }

    public int getMode() {
        return mode;
    }

    public double getSpeechiness() {
        return speechiness;
    }

    public double getAcousticness() {
        return acousticness;
    }

    public double getInstrumentalness() {
        return instrumentalness;
    }

    public double getLiveness() {
        return liveness;
    }

    public double getValence() {
        return valence;
    }

    public double getTempo() {
        return tempo;
    }

    public int getTimeSignature() {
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
        List<String> genres
    ) {
        public SourceRecord {
            genres = List.copyOf(genres);
        }
    }
}