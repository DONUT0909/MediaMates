
/*
 * MediaMates
 * ReviewManager.java
 * Author: Taylor DeBerry
 *
 * This class keeps track of all the reviews in MediaMates.
 * It lets users add, view, edit, and delete reviews.
 * It also calculates the average rating for each book, movie, or song.
 */

package manager;

import java.util.ArrayList;
import java.util.List;

import model.Review;

public class ReviewManager {

    // This is where we keep all the reviews.
    private List<Review> reviews;

    // Handles saving and loading reviews from the JSON file.
    private ReviewStorage storage;

    // Loads saved reviews when MediaMates starts.
    public ReviewManager() {

        // Sets up the storage class.
        storage = new ReviewStorage();

        // Loads any reviews already saved in reviews.json.
        reviews = storage.loadReviews();
    }

    /*
     * Adds a review to the list.
     * Makes sure the review isn't empty and has a valid rating first.
     */
    public void addReview(Review review) {

        // Makes sure we actually have a review to add.
        if (review == null) {
            throw new IllegalArgumentException("Review cannot be null.");
        }

        // Checks that the rating is between 1 and 5.
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }

        // Adds the review.
        reviews.add(review);
        storage.saveReviews(reviews);
    }

    /*
     * Finds all the reviews for a certain book, movie, or song.
     * We use the media ID so we get reviews for the right item.
     */
    public List<Review> getReviewsForMedia(String mediaId) {

        // Makes sure a media ID was provided.
        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException("Media ID cannot be empty.");
        }

        // Makes a new list for the reviews we find.
        List<Review> mediaReviews = new ArrayList<>();

        // Goes through all the reviews.
        for (Review review : reviews) {

            // Checks if this review belongs to the item we're looking for.
            if (review.getMediaId().equals(mediaId.trim())) {
                mediaReviews.add(review);
            }
        }

        // Returns the reviews we found.
        return mediaReviews;
    }

    /*
     * Gets every review in the list.
     * Returns a copy so other classes don't directly change our original list.
     */
    public List<Review> getAllReviews() {
        return new ArrayList<>(reviews);
    }

    /*
     * Finds one review using its review ID.
     * Returns the review if we find it, or null if it doesn't exist.
     */
    public Review getReviewById(String reviewId) {

        // Makes sure a review ID was provided.
        if (reviewId == null || reviewId.isBlank()) {
            throw new IllegalArgumentException("Review ID cannot be empty.");
        }

        // Looks through all the reviews to find the matching ID.
        for (Review review : reviews) {
            if (review.getReviewId().equals(reviewId.trim())) {
                return review;
            }
        }

        // Returns null if we couldn't find the review.
        return null;
    }

    /*
     * Finds a review and changes its rating and comment.
     * Returns true if it was edited and false if it wasn't found.
     */
    public boolean editReview(String reviewId, int rating, String comment) {

        // Makes sure a review ID was provided.
        if (reviewId == null || reviewId.isBlank()) {
            throw new IllegalArgumentException("Review ID cannot be empty.");
        }

        // Checks that the new rating is between 1 and 5.
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }

        // Makes sure the new comment isn't empty.
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty.");
        }

        // Looks through the list for the review we want to edit.
        for (Review review : reviews) {

            if (review.getReviewId().equals(reviewId.trim())) {

                // Updates the rating and comment.
                review.setRating(rating);
                review.setComment(comment);

                // Saves the updated review.
                storage.saveReviews(reviews);

                return true;
            }
        }

        // The review wasn't found.
        return false;
    }

    /*
     * Deletes one review using its review ID.
     * Returns true if it was deleted and false if it wasn't found.
     */
    public boolean deleteReview(String reviewId) {

        // Makes sure a review ID was provided.
        if (reviewId == null || reviewId.isBlank()) {
            throw new IllegalArgumentException("Review ID cannot be empty.");
        }

        // Removes the review with the matching ID.
        boolean deleted = reviews.removeIf(
                review -> review.getReviewId().equals(reviewId.trim()));

        // Saves the list if a review was deleted.
        if (deleted) {
            storage.saveReviews(reviews);
        }

        return deleted;
    }

    /*
     * Deletes all reviews connected to a certain book, movie, or song.
     * This will be used if someone deletes that item from MediaMates.
     */
    public void deleteReviewsForMedia(String mediaId) {

        // Makes sure a media ID was provided.
        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException("Media ID cannot be empty.");
        }

        // Removes all reviews connected to this media item.
        reviews.removeIf(
                review -> review.getMediaId().equals(mediaId.trim()));

        // Saves the updated list.
        storage.saveReviews(reviews);
    }

    /*
     * Calculates the average rating for a book, movie, or song.
     * If there aren't any reviews yet, it returns 0.0.
     */
    public double getAverageRating(String mediaId) {

        // Gets all the reviews for this item.
        List<Review> mediaReviews = getReviewsForMedia(mediaId);

        // Checks if there are any reviews to calculate.
        if (mediaReviews.isEmpty()) {
            return 0.0;
        }

        // Adds up all the ratings.
        int total = 0;

        for (Review review : mediaReviews) {
            total += review.getRating();
        }

        // Divides the total by the number of reviews to get the average.
        return (double) total / mediaReviews.size();
    }
}
