/*
 * MediaMates
 * ReviewController.java
 * Author: Taylor DeBerry
 *
 * This class connects the review system to the JavaFX interface.
 */

package manager;

import java.util.List;
import model.Review;

public class ReviewController {

    // Handles all review operations and JSON storage.
    private ReviewManager reviewManager;

    // Creates the review controller.
    public ReviewController() {
        this(new ReviewManager());
    }

    // Allows backend components to share an existing review manager.
    public ReviewController(ReviewManager reviewManager) {
        if (reviewManager == null) {
            throw new IllegalArgumentException(
                    "ReviewManager cannot be null.");
        }

        this.reviewManager = reviewManager;
    }

        // Gets all reviews for a specific book, movie, or song.
    public List<Review> getReviewsForMedia(String mediaId) {
        return reviewManager.getReviewsForMedia(mediaId);
    }

    // Creates and saves a new review.
    public void addReview(String mediaId, String username, int rating, String comment) {
        Review review = new Review(mediaId, username, rating, comment);
        reviewManager.addReview(review);
    }

        // Edits an existing review.
    public boolean editReview(String reviewId, int rating, String comment) {
        return reviewManager.editReview(reviewId, rating, comment);
    }

    // Deletes a specific review.
    public boolean deleteReview(String reviewId) {
        return reviewManager.deleteReview(reviewId);
    }

    // Deletes all reviews connected to a book, movie, or song.
    public void deleteReviewsForMedia(String mediaId) {
        reviewManager.deleteReviewsForMedia(mediaId);
    }

        // Finds a review using its ID.
    public Review getReviewById(String reviewId) {
        return reviewManager.getReviewById(reviewId);
    }

    // Gets the average rating for a book, movie, or song.
    public double getAverageRating(String mediaId) {
        return reviewManager.getAverageRating(mediaId);
    }

        // Gets every review saved in MediaMates.
    public List<Review> getAllReviews() {
        return reviewManager.getAllReviews();
    }
}