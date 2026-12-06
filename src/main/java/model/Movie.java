package model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

public final class Movie implements Media {

    private final String mediaId;
    private final String title;
    private final List<String> directors;
    private final List<String> genres;
    private final Integer releaseYear;
    private final Integer durationMinutes;
    private final String contentRating;

    // Creates a movie and validates its required attributes
    @JsonCreator
    public Movie(
            @JsonProperty("mediaId") String mediaId,
            @JsonProperty("title") String title,
            @JsonProperty("directors") List<String> directors,
            @JsonProperty("genres") List<String> genres,
            @JsonProperty("releaseYear") Integer releaseYear,
            @JsonProperty("durationMinutes") Integer durationMinutes,
            @JsonProperty("contentRating") String contentRating) {
        this.mediaId = MediaValidation.requireMediaId(mediaId, MediaType.MOVIE);
        this.title = MediaValidation.requireText(title, "Title");
        this.directors = MediaValidation.requireList(directors, "Directors");
        this.genres = MediaValidation.requireList(genres, "Genres");
        this.releaseYear = MediaValidation.requireYear(releaseYear);
        this.durationMinutes = MediaValidation.requirePositive(durationMinutes, "Duration");
        this.contentRating = contentRating;
    }

    @Override
    public String getMediaId() {
        return mediaId;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public List<String> getDirectors() {
        return directors;
    }

    @Override
    public List<String> getGenres() {
        return genres;
    }

    @Override
    @JsonIgnore
    public MediaType getType() {
        return MediaType.MOVIE;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public String getContentRating() {
        return contentRating;
    }
}