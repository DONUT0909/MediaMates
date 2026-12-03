package model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

public final class Book implements Media {

    private final String mediaId;
    private final String title;
    private final List<String> authors;
    private final List<String> genres;
    private final Integer releaseYear;
    private final Integer pageCount;
    private final String isbn;
    private final Double averageRating;

    @JsonCreator
    public Book(
        @JsonProperty("mediaId") String mediaId,
        @JsonProperty("title") String title,
        @JsonProperty("authors") List<String> authors,
        @JsonProperty("genres") List<String> genres,
        @JsonProperty("releaseYear") Integer releaseYear,
        @JsonProperty("pageCount") Integer pageCount,
        @JsonProperty("isbn") String isbn,
        @JsonProperty("averageRating") Double averageRating
    ) {
        this.mediaId = mediaId;
        this.title = title;
        this.authors = List.copyOf(authors);
        this.genres = List.copyOf(genres);
        this.releaseYear = releaseYear;
        this.pageCount = pageCount;
        this.isbn = isbn;
        this.averageRating = averageRating;
    }

    @Override
    public String getMediaId() {
        return mediaId;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public List<String> getAuthors() {
        return authors;
    }

    @Override
    public List<String> getGenres() {
        return genres;
    }

    @Override
    @JsonIgnore
    public MediaType getType() {
        return MediaType.BOOK;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public String getIsbn() {
        return isbn;
    }

    public Double getAverageRating() {
        return averageRating;
    }
}