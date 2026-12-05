
/*
 * MediaMates
 * Review.java
 * Author: Taylor DeBerry
 *
 * This class stores information about a review.
 * A review can be written for a book, movie, or song.
 * It keeps track of who wrote the review, what they rated,
 * their comment, and when they created it.
 */

package model;

import java.time.LocalDateTime;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Review {

    // Stores a unique ID for each review so we can tell them apart.
    private String reviewId;

    // Stores the ID of the book, movie, or song being reviewed.
    private String mediaId;

    // Stores the username of the person who wrote the review.
    private String username;

    // Stores the star rating the user gave the item.
    // Ratings must be between 1 and 5.
    private int rating;

    // Stores the written comment that the user leaves.
    private String comment;

    // Keeps track of when the review was first created.
    private LocalDateTime date;


    /*
     * Constructor
     *
     * Creates a new Review object and stores the information.
     * The review ID and date are automatically generated.
     *
     * Before creating the review, we validate the information
     * to make sure it is usable.
     */
    public Review(String mediaId, String username, int rating, String comment) {

        // Makes sure the media ID is not empty.
        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException("Media ID cannot be empty.");
        }

        // Makes sure the username is not empty.
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        // Makes sure the rating is between 1 and 5.
        validateRating(rating);

        // Makes sure the comment is not empty.
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty.");
        }

        // Creates a unique ID for this review.
        this.reviewId = UUID.randomUUID().toString();

        // Connects the review to the correct media item.
        this.mediaId = mediaId.trim();

        // Saves the username of the person writing the review.
        this.username = username.trim();

        // Saves the star rating.
        this.rating = rating;

        // Saves the written comment.
        this.comment = comment.trim();

        // Records the current date and time.
        this.date = LocalDateTime.now();
    }


    /*
     * This constructor is used when loading a review from JSON.
     * It keeps the original review ID and date instead of
     * generating new ones.
     */
      @JsonCreator
    public Review(
            @JsonProperty("reviewId") String reviewId,
            @JsonProperty("mediaId") String mediaId,
            @JsonProperty("username") String username,
            @JsonProperty("rating") int rating,
            @JsonProperty("comment") String comment,
            @JsonProperty("date") LocalDateTime date) {

        // Makes sure the review ID isn't empty.
        if (reviewId == null || reviewId.isBlank()) {
            throw new IllegalArgumentException("Review ID cannot be empty.");
        }

        // Makes sure the media ID isn't empty.
        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException("Media ID cannot be empty.");
        }

        // Makes sure the username isn't empty.
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        // Checks that the rating is between 1 and 5.
        validateRating(rating);

        // Makes sure the comment isn't empty.
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty.");
        }

        // Restores the information from the saved review.
        this.reviewId = reviewId.trim();
        this.mediaId = mediaId.trim();
        this.username = username.trim();
        this.rating = rating;
        this.comment = comment.trim();

        // Uses the saved date, or the current date if one is missing.
        this.date = (date == null) ? LocalDateTime.now() : date;
    }


    /*
     * validateRating()
     *
     * Checks that a rating follows our 1-to-5 star system.
     * This method is also used when someone edits a review.
     */
    private void validateRating(int rating) {

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                "Rating must be between 1 and 5."
            );
        }
    }


    /*
     * Getter Methods
     *
     * These methods let other classes access the information
     * stored in this Review object.
     */

    // Returns the unique ID of the review.
    public String getReviewId() {
        return reviewId;
    }

    // Returns the ID of the book, movie, or song being reviewed.
    public String getMediaId() {
        return mediaId;
    }

    // Returns the username of the person who wrote the review.
    public String getUsername() {
        return username;
    }

    // Returns the star rating.
    public int getRating() {
        return rating;
    }

    // Returns the written comment.
    public String getComment() {
        return comment;
    }

    // Returns the date and time the review was created.
    public LocalDateTime getDate() {
        return date;
    }


    /*
     * Setter Methods
     *
     * These let us update certain parts of an existing review.
     */

    // Changes the rating after checking that it is valid.
    public void setRating(int rating) {

        validateRating(rating);

        this.rating = rating;
    }

    // Changes the written comment after checking that it is valid.
    public void setComment(String comment) {

        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException(
                "Comment cannot be empty."
            );
        }

        this.comment = comment.trim();
    }
}
