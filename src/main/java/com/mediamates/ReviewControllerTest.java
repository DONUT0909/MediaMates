/*
 * MediaMates
 * ReviewControllerTest.java
 * Author: Taylor DeBerry
 *
 * This class tests the review controller.
 */

package com.mediamates;

import manager.ReviewController;
import model.Review;

public class ReviewControllerTest {

    public static void main(String[] args) {

        ReviewController controller = new ReviewController();

        // Clears old test reviews before running.
        controller.deleteReviewsForMedia("TEST001");

        // Tests adding a review.
        controller.addReview(
                "TEST001", "Taylor", 5, "I really enjoyed this!");

        System.out.println("Number of Reviews: "
                + controller.getReviewsForMedia("TEST001").size());

        // Tests the average rating.
        System.out.println("Average Rating: "
                + controller.getAverageRating("TEST001"));

        // Gets the review that was just added.
        Review review = controller.getReviewsForMedia("TEST001").get(0);

        // Tests editing the review.
        controller.editReview(
                review.getReviewId(), 4, "I enjoyed this!");

        System.out.println("Updated Rating: "
                + controller.getReviewById(review.getReviewId()).getRating());

        // Tests deleting the review.
        controller.deleteReview(review.getReviewId());

        System.out.println("Reviews After Deleting: "
                + controller.getReviewsForMedia("TEST001").size());

        // Cleans up the test data.
        controller.deleteReviewsForMedia("TEST001");
    }
}