
/*
 * MediaMates
 * Main.java
 * Author: Taylor DeBerry
 *
 * This is where the program starts.
 * For now, we're using it to test the review system.
 */

package com.mediamates;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import manager.ReviewManager;
import model.Review;

public class Main extends Application {

    
public static void main(String[] args) {

    // XQ - Uncomment this to test the JavaFX launcher
    launch(args);

    // Creates the review manager.
    ReviewManager reviewManager = new ReviewManager();

    // Clears old test reviews before running the tests again.
reviewManager.deleteReviewsForMedia("BOOK001");

    // Tests loading reviews from reviews.json.
System.out.println("\nTesting Loading Reviews:");
System.out.println("Number of Saved Reviews: "
    + reviewManager.getAllReviews().size());

    // Creates three reviews for the same book.
    Review review1 = new Review(
        "BOOK001",
        "Taylor",
        5,
        "I really enjoyed this book!"
    );

    Review review2 = new Review(
        "BOOK001",
        "Alex",
        4,
        "It was a really good book."
    );

    Review review3 = new Review(
        "BOOK001",
        "Jordan",
        3,
        "It was okay, but a little slow."
    );

    // Adds all three reviews.
    reviewManager.addReview(review1);
    reviewManager.addReview(review2);
    reviewManager.addReview(review3);

    // Prints the reviews and average rating.
    System.out.println("MediaMates Review Test");
    System.out.println("----------------------");

    System.out.println("Number of Reviews: "
        + reviewManager.getReviewsForMedia("BOOK001").size());

    System.out.println("Average Rating: "
        + reviewManager.getAverageRating("BOOK001"));

    // Tests editing the first review.
    reviewManager.editReview(
        review1.getReviewId(),
        4,
        "I enjoyed this book!"
    );

    System.out.println("\nAfter Editing Taylor's Review:");
    System.out.println("New Average Rating: "
        + reviewManager.getAverageRating("BOOK001"));

    
    // Tests finding a review using its ID.
    Review foundReview = reviewManager.getReviewById(review1.getReviewId());

    System.out.println("\nTesting Find Review:");
    if (foundReview != null) {
        System.out.println("Found review by: " + foundReview.getUsername());
        System.out.println("Comment: " + foundReview.getComment());
    } else {
        System.out.println("Review not found.");
    }


    // Tests deleting the second review.
    reviewManager.deleteReview(review2.getReviewId());

    System.out.println("\nAfter Deleting Alex's Review:");
    System.out.println("Number of Reviews: "
        + reviewManager.getReviewsForMedia("BOOK001").size());

    System.out.println("New Average Rating: "
        + reviewManager.getAverageRating("BOOK001"));

    
    // Tests deleting all reviews for a book.
    //reviewManager.deleteReviewsForMedia("BOOK001");

    System.out.println("\nAfter Deleting All Reviews for BOOK001:");
    System.out.println("Number of Reviews: "
        + reviewManager.getAllReviews().size());

    System.out.println("Average Rating: "
        + reviewManager.getAverageRating("BOOK001"));

    // Tests deleting reviews when a media item is deleted.
System.out.println("\nTesting Deleting Reviews for Media:");

reviewManager.deleteReviewsForMedia("BOOK001");

System.out.println("Remaining Reviews: "
    + reviewManager.getReviewsForMedia("BOOK001").size());

    
    // Tests what happens when someone enters an invalid rating.
    System.out.println("\nTesting Invalid Rating:");

    try {
        Review badReview = new Review(
            "BOOK001",
            "Chris",
            6,
            "Testing an invalid rating."
        );

        reviewManager.addReview(badReview);

    } catch (IllegalArgumentException e) {
        System.out.println("Invalid rating caught: " + e.getMessage());
    }


    // Tests what happens when someone leaves the comment empty.
    System.out.println("\nTesting Empty Comment:");

    try {
        Review badComment = new Review(
            "BOOK001",
            "Chris",
            5,
            "   "
        );

        reviewManager.addReview(badComment);

    } catch (IllegalArgumentException e) {
        System.out.println("Empty comment caught: " + e.getMessage());
    }


    // Tests what happens when someone leaves the username empty.
    System.out.println("\nTesting Empty Username:");

    try {
        Review badUsername = new Review(
            "BOOK001",
            "   ",
            5,
            "This is a test review."
        );

        reviewManager.addReview(badUsername);

    } catch (IllegalArgumentException e) {
        System.out.println("Empty username caught: " + e.getMessage());
    }




}


    @Override
    public void start(Stage stage) {
        Label label = new Label("Welcome to MediaMates!");
        Scene scene = new Scene(new StackPane(label), 400, 250);
        stage.setTitle("JavaFX Demo");
        stage.setScene(scene);
        stage.show();
    }
}
