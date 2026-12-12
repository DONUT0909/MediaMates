
/*
 * MediaMates
 * Main.java
 * Author: Taylor DeBerry
 *
 * This is where the program starts.
 */

package com.mediamates;

import manager.ReviewManager;
import manager.UserManager;
import model.MediaCollection;
import model.MediaType;
import recommendation.RecommendationEngine;
import model.Book;
import model.Media;
import model.Song;
import model.Movie;
import model.Review;
import manager.ReviewController;
import manager.MediaManager;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.control.ListView;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class Main extends Application {

    private Stage primaryStage;
    private String username;
    // Shared review objects used throughout the application.
    private ReviewManager reviewManager = new ReviewManager();
    private MediaManager mediaManager = new MediaManager();
    private ReviewController reviewController = new ReviewController(reviewManager);
    private RecommendationEngine recommendationEngine = new RecommendationEngine();

    public static void main(String[] args) {
        // Starts the JavaFX application.
        launch(args);
    }
    // Xandra Quevedo + Copilot for assistance with GUI functionality
    // GUI code
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("MediaMates");

        // Begin with welcome screen
        primaryStage.setScene(showWelcomeScene());
        primaryStage.show();
    }

    private void switchScene(Scene nextScene) {
        Scene currentScene = primaryStage.getScene();
        if (currentScene == null || currentScene == nextScene) {
            primaryStage.setScene(nextScene);
            return;
        }

        Parent nextRoot = nextScene.getRoot();
        nextRoot.setFocusTraversable(true);
        nextScene.setRoot(new Group());
        currentScene.setRoot(nextRoot);
        nextRoot.requestFocus();
    }

    // Welcome screen
    // Formatting complete
    private Scene showWelcomeScene() {
        // Welcome message
        Label welcomeLabel = new Label("Welcome to MediaMates!");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));

        // Prompt, input field
        Label promptLabel = new Label("Enter your name:");
        promptLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        TextField nameInput = new TextField();
        nameInput.setFocusTraversable(false);
        nameInput.setPromptText("Your name...");
        nameInput.setMaxWidth(400);

        // Submit button and action
        Button continueButton = new Button("Continue");
        continueButton.setFocusTraversable(false);
        continueButton.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        continueButton.setDefaultButton(true);
        continueButton.setOnAction(event -> {
            String input = nameInput.getText().trim();
            if (input.isEmpty()) {
                Alert alert = new Alert(AlertType.WARNING);
                alert.setTitle("Username required");
                alert.setHeaderText(null);
                alert.setContentText("Enter a username to continue.");
                alert.showAndWait();
                return;
            }

            try {
                UserManager.getInstance().getOrCreateUser(input);
                this.username = input;
                switchScene(showHomeScene());
            } catch (IllegalStateException e) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Unable to save profile");
                alert.setHeaderText("Your user profile could not be saved.");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        });

        VBox root = new VBox(15, welcomeLabel, promptLabel, nameInput,
                continueButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        return new Scene(root, 800, 600);
    }

    // Home page
    // Formatting complete
    private Scene showHomeScene() {
        Label hiLabel = new Label("Hi, " + username + "!");
        hiLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        hiLabel.setPrefHeight(50);
        Label askLabel = new Label("What would you like to do?");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 36));

        // Navigtion buttons - Split between modify, view, recommendations
        Button changeBtn = new Button("Modify media & reviews");
        changeBtn.setFocusTraversable(false);
        Button viewBtn = new Button("View media & reviews");
        viewBtn.setFocusTraversable(false);
        Button recBtn = new Button("Get recommendations");
        recBtn.setFocusTraversable(false);
        Button collectBtn = new Button("Make collections");
        collectBtn.setFocusTraversable(false);

        // Set same width + font
        changeBtn.setPrefWidth(400);
        changeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        viewBtn.setPrefWidth(400);
        viewBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        recBtn.setPrefWidth(400);
        recBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        collectBtn.setPrefWidth(400);
        collectBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Connect buttons to sub-screens
        changeBtn.setOnAction(event -> switchScene(showModifyPage()));
        viewBtn.setOnAction(event -> switchScene(showViewPage()));
        recBtn.setOnAction(event -> switchScene(showRecPage()));
        collectBtn.setOnAction(event -> switchScene(showCollectPage()));

        VBox root = new VBox(10, hiLabel, askLabel, changeBtn, viewBtn,
            recBtn, collectBtn);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        // Specify added margins for all but hiLabel, so that it's close to askLabel
        VBox.setMargin(askLabel, new Insets(0, 0, 10, 0));
        VBox.setMargin(changeBtn, new Insets(0, 0, 10, 0));
        VBox.setMargin(viewBtn, new Insets(0, 0, 10, 0));
        VBox.setMargin(recBtn, new Insets(0, 0, 10, 0));
        VBox.setMargin(collectBtn, new Insets(0, 0, 10, 0));


        return new Scene(root, 800, 600);
    }

    // --------------------------------------------------------------------------

    // Modify choice page - Choose between media or reviews
    // Formatting complete
    private Scene showModifyPage() {
        Label titleLabel = new Label("Modify media and reviews");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label descLabel = new Label("Add, delete, or edit media and reviews.");
        descLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        Label askLabel = new Label("Would you like to modify media or reviews?");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

        // For aligning labels in corners
        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back to home");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showHomeScene()));
        backBtn.setStyle("-fx-base: #a5cdf3;");

        Button mediaBtn = new Button("Media");
        mediaBtn.setFocusTraversable(false);
        mediaBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        mediaBtn.setOnAction(event -> switchScene(mediaModifyPage()));
        mediaBtn.setPrefWidth(100);
        mediaBtn.setStyle("-fx-base: #a5cdf3;");

        Button reviewsBtn = new Button("Reviews");
        reviewsBtn.setFocusTraversable(false);
        reviewsBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        reviewsBtn.setOnAction(event -> switchScene(reviewModifyPage()));
        reviewsBtn.setPrefWidth(100);
        reviewsBtn.setStyle("-fx-base: #a5cdf3;");

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #90b3d5;");
        topRow.setPadding(new Insets(10));

        HBox belowTop = new HBox(descLabel, topSpacer);
        belowTop.setStyle("-fx-background-color: #a5cdf3;");
        belowTop.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #90b3d5;");

        HBox buttonRow = new HBox(20, mediaBtn, reviewsBtn);
        buttonRow.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, belowTop, askLabel,
                buttonRow, verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #d2e6f9;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85, 0, 0, 0));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    private Scene mediaModifyPage() {
        Label titleLabel = new Label("Add, remove, and edit media");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label askLabel = new Label("What would you like to do?");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

        // For aligning labels in corners
        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-base: #a5cdf3;");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showModifyPage()));

        // Navigtion buttons - Add, remove, edit
        Button addBtn = new Button("Add media");
        addBtn.setStyle("-fx-base: #a5cdf3;");
        addBtn.setFocusTraversable(false);
        Button removeBtn = new Button("Remove media");
        removeBtn.setStyle("-fx-base: #a5cdf3;");
        removeBtn.setFocusTraversable(false);
        Button editBtn = new Button("Edit media");
        editBtn.setStyle("-fx-base: #a5cdf3;");
        editBtn.setFocusTraversable(false);

        // Set same width + font
        addBtn.setPrefWidth(400);
        addBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        removeBtn.setPrefWidth(400);
        removeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        editBtn.setPrefWidth(400);
        editBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Connect buttons to sub-screens
        addBtn.setOnAction(event -> switchScene(changeMediaPage("add")));
        removeBtn.setOnAction(event -> switchScene(changeMediaPage("remove")));
        editBtn.setOnAction(event -> switchScene(changeMediaPage("edit")));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #90b3d5;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #90b3d5;");

        VBox btnColumn = new VBox(15, addBtn, removeBtn, editBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, askLabel, btnColumn,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #d2e6f9;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85, 0, 0, 0));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Change media page - Takes an act and is different depending on it
    private Scene changeMediaPage(String act) {
        // Set up labels so they can be modified in if statements
        Label titleLabel = new Label();
        Label askLabel = new Label();

        // For aligning labels in corners
        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-base: #a5cdf3;");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(mediaModifyPage()));

        // Navigation buttons
        Button bookBtn = new Button("Book");
        bookBtn.setStyle("-fx-base: #a5cdf3;");
        bookBtn.setFocusTraversable(false);
        Button songBtn = new Button("Song");
        songBtn.setStyle("-fx-base: #a5cdf3;");
        songBtn.setFocusTraversable(false);
        Button movieBtn = new Button("Movie");
        movieBtn.setStyle("-fx-base: #a5cdf3;");
        movieBtn.setFocusTraversable(false);

        // Set same width + font
        bookBtn.setPrefWidth(400);
        bookBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        songBtn.setPrefWidth(400);
        songBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        movieBtn.setPrefWidth(400);
        movieBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        if (act.equals("add")) {
            titleLabel.setText("Add media");
            titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
            askLabel.setText("What would you like to add?");
            askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

            // Connect buttons to sub-screens
            bookBtn.setOnAction(event -> switchScene(finalModifyPage("add", "book")));
            songBtn.setOnAction(event -> switchScene(finalModifyPage("add", "song")));
            movieBtn.setOnAction(event -> switchScene(finalModifyPage("add", "movie")));
        }

        if (act.equals("remove")) {
            titleLabel.setText("Remove media");
            titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
            askLabel.setText("What would you like to remove?");
            askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

            // Connect buttons to sub-screens
            bookBtn.setOnAction(event -> switchScene(finalModifyPage("remove", "book")));
            songBtn.setOnAction(event -> switchScene(finalModifyPage("remove", "song")));
            movieBtn.setOnAction(event -> switchScene(finalModifyPage("remove", "movie")));
        }

        if (act.equals("edit")) {
            titleLabel.setText("Edit media");
            titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
            askLabel.setText("What would you like to edit?");
            askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

            // Connect buttons to sub-screens
            bookBtn.setOnAction(event -> switchScene(finalModifyPage("edit", "book")));
            songBtn.setOnAction(event -> switchScene(finalModifyPage("edit", "song")));
            movieBtn.setOnAction(event -> switchScene(finalModifyPage("edit", "movie")));
        }

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #90b3d5;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #90b3d5;");

        VBox btnColumn = new VBox(15, bookBtn, songBtn, movieBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, askLabel, btnColumn,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #d2e6f9;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85, 0, 0, 0));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Review modify page - Choose an add, remove, or edit operation
    // Formatting complete
    private Scene reviewModifyPage() {
        Label titleLabel = new Label("Add, remove, and edit reviews");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label askLabel = new Label("What would you like to do?");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

        // For aligning labels in corners
        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-base: #adadeb;");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showModifyPage()));

        // Navigtion buttons - Add, remove, edit
        Button addBtn = new Button("Add review");
        addBtn.setStyle("-fx-base: #adadeb;");
        addBtn.setFocusTraversable(false);
        Button removeBtn = new Button("Remove review");
        removeBtn.setStyle("-fx-base: #adadeb;");
        removeBtn.setFocusTraversable(false);
        Button editBtn = new Button("Edit review");
        editBtn.setStyle("-fx-base: #adadeb;");
        editBtn.setFocusTraversable(false);

        // Set same width + font
        addBtn.setPrefWidth(400);
        addBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        removeBtn.setPrefWidth(400);
        removeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        editBtn.setPrefWidth(400);
        editBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        addBtn.setOnAction(event -> switchScene(reviewMediaSelectionPage()));
        removeBtn.setOnAction(event -> switchScene(reviewListPage("remove")));
        editBtn.setOnAction(event -> switchScene(reviewListPage("edit")));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #8585e0;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #8585e0;");

        VBox btnColumn = new VBox(15, addBtn, removeBtn, editBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, askLabel, btnColumn,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #d6d6f5;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85, 0, 0, 0));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    private Scene reviewMediaSelectionPage() {
        Label titleLabel = new Label("Add a review");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label askLabel = new Label("Choose the media you want to review.");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        Label infoLabel = new Label("Double-click on an item to add a review.");
        infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

        ObservableList<Media> mediaList = FXCollections.observableArrayList(
                mediaManager.getMediaList());
        FilteredList<Media> filteredList = new FilteredList<>(mediaList, media -> true);
        TextField searchField = new TextField();
        searchField.setFocusTraversable(false);
        searchField.setPromptText("Search by title...");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = newValue == null
                    ? ""
                    : newValue.trim().toLowerCase();
            filteredList.setPredicate(media -> media.getTitle().toLowerCase().contains(query));
        });

        ListView<Media> listView = new ListView<>(filteredList);
        listView.setPrefHeight(300);
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);
                setText(empty || media == null
                        ? null
                        : formatMediaListItem(media));
            }
        });
        listView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Media selectedMedia = listView.getSelectionModel().getSelectedItem();
                if (selectedMedia != null) {
                    switchScene(addReviewForm(selectedMedia));
                }
            }
        });
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-base: #adadeb;");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(reviewModifyPage()));

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #8585e0;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, bottomSpacer);
        bottomRow.setStyle("-fx-background-color: #8585e0;");

        VBox root = new VBox(15, topRow, askLabel, infoLabel, searchField,
                listView, verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #d6d6f5;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });
        return new Scene(root, 800, 600);
    }

    private Scene reviewListPage(String operation) {
        boolean removing = operation.equals("remove");
        String verb = removing ? "Remove" : "Edit";
        Label titleLabel = new Label(verb + " a review");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label askLabel = new Label("Search for a review.");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        Label infoLabel = new Label(
                "Double-click on a review to " + operation + " it.");
        infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

        List<Review> reviews = reviewController.getAllReviews();
        reviews = reviews.stream()
                .filter(review -> review.getUsername().equals(username))
                .toList();
        ObservableList<Review> reviewList = FXCollections.observableArrayList(
                reviews);
        FilteredList<Review> filteredList = new FilteredList<>(reviewList, review -> true);
        TextField searchField = new TextField();
        searchField.setFocusTraversable(false);
        searchField.setPromptText("Search by media or comment...");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = newValue == null
                    ? ""
                    : newValue.trim().toLowerCase();
            filteredList.setPredicate(review -> reviewDisplayText(review).toLowerCase().contains(query));
        });

        ListView<Review> listView = new ListView<>(filteredList);
        listView.setPrefHeight(300);
        listView.setPlaceholder(
                new Label("You have not made any reviews yet."));
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Review review, boolean empty) {
                super.updateItem(review, empty);
                setText(empty || review == null
                        ? null
                        : reviewDisplayText(review));
            }
        });
        listView.setOnMouseClicked(event -> {
            if (event.getClickCount() != 2) {
                return;
            }

            Review selectedReview = listView.getSelectionModel().getSelectedItem();
            if (selectedReview == null) {
                return;
            }

            if (removing) {
                if (reviewController.deleteReview(selectedReview.getReviewId())) {
                    reviewList.remove(selectedReview);
                    showEditSuccess("Review removed successfully!");
                } else {
                    showReviewError("The selected review no longer exists.");
                }
            } else {
                switchScene(editReviewForm(selectedReview));
            }
        });

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-base: #adadeb;");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(reviewModifyPage()));

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #8585e0;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, bottomSpacer);
        bottomRow.setStyle("-fx-background-color: #8585e0;");

        VBox root = new VBox(15, topRow, askLabel, infoLabel, searchField,
                listView, verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #d6d6f5;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });
        return new Scene(root, 800, 600);
    }

    private Scene addReviewForm(Media media) {
        TextField ratingField = new TextField();
        ratingField.setFocusTraversable(false);
        ratingField.setPromptText("Rating (1-5)");

        TextArea commentArea = new TextArea();
        commentArea.setFocusTraversable(false);
        commentArea.setPromptText("Comment");
        commentArea.setWrapText(true);
        commentArea.setPrefRowCount(5);

        Button submitBtn = new Button("Submit");
        submitBtn.setStyle("-fx-base: #adadeb;");
        submitBtn.setFocusTraversable(false);
        submitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        submitBtn.setOnAction(event -> {
            int rating;
            try {
                rating = Integer.parseInt(ratingField.getText().trim());
            } catch (NumberFormatException exception) {
                showReviewError("Rating must be a whole number from 1 to 5.");
                return;
            }

            try {
                reviewController.addReview(
                        media.getMediaId(), username, rating,
                        commentArea.getText());
            } catch (IllegalArgumentException exception) {
                showReviewError(exception.getMessage());
                return;
            }

            showEditSuccess("Review added successfully!");
            switchScene(reviewMediaSelectionPage());
        });

        VBox inputBox = new VBox(10, ratingField, commentArea, submitBtn);
        return reviewFormScene(
                "Add a review",
                "Review: " + media.getTitle(),
                inputBox,
                () -> switchScene(reviewMediaSelectionPage()));
    }

    private Scene editReviewForm(Review review) {
        TextField ratingField = new TextField(
                String.valueOf(review.getRating()));
        ratingField.setFocusTraversable(false);
        ratingField.setPromptText("Rating (1-5)");
        TextArea commentArea = new TextArea(review.getComment());
        commentArea.setFocusTraversable(false);
        commentArea.setPromptText("Comment");
        commentArea.setWrapText(true);
        commentArea.setPrefRowCount(5);

        Button submitBtn = new Button("Submit");
        submitBtn.setStyle("-fx-base: #adadeb;");
        submitBtn.setFocusTraversable(false);
        submitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        submitBtn.setOnAction(event -> {
            int rating;
            try {
                rating = Integer.parseInt(ratingField.getText().trim());
            } catch (NumberFormatException exception) {
                showReviewError("Rating must be a whole number from 1 to 5.");
                return;
            }

            try {
                if (!reviewController.editReview(
                        review.getReviewId(), rating, commentArea.getText())) {
                    showReviewError("The selected review no longer exists.");
                    return;
                }
            } catch (IllegalArgumentException exception) {
                showReviewError(exception.getMessage());
                return;
            }

            showEditSuccess("Review edited successfully!");
            switchScene(reviewListPage("edit"));
        });

        VBox inputBox = new VBox(10, ratingField, commentArea, submitBtn);
        return reviewFormScene(
                "Edit a review",
                "Review: " + reviewMediaTitle(review),
                inputBox,
                () -> switchScene(reviewListPage("edit")));
    }

    private String reviewDisplayText(Review review) {
        return reviewMediaTitle(review) + " - " + review.getRating()
                + "/5 by " + review.getUsername() + ": "
                + review.getComment();
    }

    private String reviewMediaTitle(Review review) {
        Media media = mediaManager.findMediaById(review.getMediaId());
        return media == null ? review.getMediaId() : media.getTitle();
    }

    private void showReviewError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Invalid review");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Final modify page - Takes an act + choice and is different depending on them
    private Scene finalModifyPage(String act, String choice) {
        // Set up labels so they can be modified in if statements
        Label titleLabel = new Label();
        Label askLabel = new Label();
        Label infoLabel = new Label();

        // For aligning labels in corners
        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-base: #a5cdf3;");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #90b3d5;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #90b3d5;");

        // To add media
        if (act.equals("add")) {
            backBtn.setOnAction(event -> switchScene(changeMediaPage("add")));
            // Adding book
            if (choice.equals("book")) {
                TextField titleField = new TextField();
                titleField.setFocusTraversable(false);
                titleField.setPromptText("Title");
                TextField authorsField = new TextField();
                authorsField.setFocusTraversable(false);
                authorsField.setPromptText("Authors (comma-separated)");
                TextField genresField = new TextField();
                genresField.setFocusTraversable(false);
                genresField.setPromptText("Genres (comma-separated)");
                TextField yearField = new TextField();
                yearField.setFocusTraversable(false);
                yearField.setPromptText("Year");
                TextField pagesField = new TextField();
                pagesField.setFocusTraversable(false);
                pagesField.setPromptText("Number of pages");
                TextField isbnField = new TextField();
                isbnField.setFocusTraversable(false);
                isbnField.setPromptText("ISBN");

                Button submitBtn = new Button("Submit");
                submitBtn.setStyle("-fx-base: #a5cdf3;");
                submitBtn.setFocusTraversable(false);
                submitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                submitBtn.setOnAction(event -> {
                    String title = titleField.getText().trim();
                    List<String> authors = Arrays.asList(authorsField.getText().trim().split(","));
                    List<String> genres = Arrays.asList(genresField.getText().trim().split(","));
                    String yearStr = yearField.getText().trim();
                    String pagesStr = pagesField.getText().trim();
                    String isbn = isbnField.getText().trim();

                    // Validate inputs
                    if (title.isEmpty() || authors.isEmpty() || genres.isEmpty() ||
                            yearStr.isEmpty() || pagesStr.isEmpty() || isbn.isEmpty()) {
                        // Show error message or handle invalid input
                        return;
                    }

                    try {
                        // Parse numerical values
                        Integer year = Integer.parseInt(yearStr);
                        Integer pages = Integer.parseInt(pagesStr);

                        // Generate a unique media ID
                        String mediaID = "BOOK_" + UUID.randomUUID().toString();

                        // Create and add the book
                        Book book = new Book(mediaID, title, authors, genres,
                                year, pages, isbn, 0.0);

                        mediaManager.addMedia(book);

                    } catch (NumberFormatException exception) {
                        Alert errorAlert = new Alert(AlertType.ERROR);
                        errorAlert.setTitle("Invalid Input");
                        errorAlert.setHeaderText(null);
                        errorAlert.setContentText("Year and page count must be valid integers.");
                        errorAlert.showAndWait();
                        return;

                    } catch (IllegalArgumentException exception) {
                        Alert errorAlert = new Alert(AlertType.ERROR);
                        errorAlert.setTitle("Unable to Add Book");
                        errorAlert.setHeaderText(null);
                        errorAlert.setContentText(exception.getMessage());
                        errorAlert.showAndWait();
                        return;
                    }

                    Alert alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Notice");
                    alert.setHeaderText(null); // Optional: removes the header area
                    alert.setContentText("Book added successfully!");

                    // Blocks interaction with other windows until closed
                    alert.showAndWait();

                    // Go back to the previous page after adding
                    switchScene(changeMediaPage("add"));
                });
                // Create a VBox to hold the input fields and submit button
                VBox inputBox = new VBox(10, titleField, authorsField, genresField, yearField, pagesField, isbnField,
                        submitBtn);
                return mediaFormScene("Add a book",
                        "Please enter the book's information.", inputBox,
                        () -> switchScene(changeMediaPage("add")));
            }
            // Adding song
            if (choice.equals("song")) {
                TextField titleField = new TextField();
                titleField.setFocusTraversable(false);
                titleField.setPromptText("Title");
                TextField artistsField = new TextField();
                artistsField.setFocusTraversable(false);
                artistsField.setPromptText("Artists (comma-separated)");
                TextField genresField = new TextField();
                genresField.setFocusTraversable(false);
                genresField.setPromptText("Genres (comma-separated)");

                Button submitBtn = new Button("Submit");
                submitBtn.setStyle("-fx-base: #a5cdf3;");
                submitBtn.setFocusTraversable(false);
                submitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                submitBtn.setOnAction(event -> {
                    String title = titleField.getText().trim();
                    List<String> artists = Arrays.asList(artistsField.getText().trim().split(","));
                    List<String> genres = Arrays.asList(genresField.getText().trim().split(","));

                    // Generate a unique media ID for the song
                    String mediaID = "SONG_" + UUID.randomUUID().toString();

                    // Create and add the song to the media manager
                    try {
                        Song song = new Song(mediaID, title, artists, genres);
                        mediaManager.addMedia(song);

                    } catch (IllegalArgumentException exception) {
                        Alert errorAlert = new Alert(AlertType.ERROR);
                        errorAlert.setTitle("Unable to Add Song");
                        errorAlert.setHeaderText(null);
                        errorAlert.setContentText(exception.getMessage());
                        errorAlert.showAndWait();
                        return;
                    }

                    Alert alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Notice");
                    alert.setHeaderText(null); // Optional: removes the header area
                    alert.setContentText("Song added successfully!");

                    // Blocks interaction with other windows until closed
                    alert.showAndWait();

                    // Go back to the previous page after adding
                    switchScene(changeMediaPage("add"));
                });
                // Create a VBox to hold the input fields and submit button
                VBox inputBox = new VBox(10, titleField, artistsField, genresField, submitBtn);
                return mediaFormScene("Add a song",
                        "Please enter the song's information.", inputBox,
                        () -> switchScene(changeMediaPage("add")));
            }
            // Adding movie
            if (choice.equals("movie")) {
                TextField titleField = new TextField();
                titleField.setPromptText("Title");
                titleField.setFocusTraversable(false);
                TextField directorsField = new TextField();
                directorsField.setFocusTraversable(false);
                directorsField.setPromptText("Directors (comma-separated)");
                TextField genresField = new TextField();
                genresField.setFocusTraversable(false);
                genresField.setPromptText("Genres (comma-separated)");
                TextField yearField = new TextField();
                yearField.setFocusTraversable(false);
                yearField.setPromptText("Year");
                TextField durationField = new TextField();
                durationField.setFocusTraversable(false);
                durationField.setPromptText("Duration (minutes)");
                TextField contentRatingField = new TextField();
                contentRatingField.setFocusTraversable(false);
                contentRatingField.setPromptText("Content rating");

                Button submitBtn = new Button("Submit");
                submitBtn.setStyle("-fx-base: #a5cdf3;");
                submitBtn.setFocusTraversable(false);
                submitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                submitBtn.setOnAction(event -> {
                    String title = titleField.getText().trim();
                    List<String> directors = Arrays.asList(directorsField.getText().trim().split(","));
                    List<String> genres = Arrays.asList(genresField.getText().trim().split(","));
                    String yearStr = yearField.getText().trim();
                    String durationStr = durationField.getText().trim();
                    String contentRating = contentRatingField.getText().trim();

                    // Validate inputs
                    if (title.isEmpty() || directors.isEmpty() || genres.isEmpty() ||
                            yearStr.isEmpty() || durationStr.isEmpty() || contentRating.isEmpty()) {
                        // Show error message or handle invalid input
                        return;
                    }

                    try {
                        // Parse numerical values
                        Integer year = Integer.parseInt(yearStr);
                        Integer duration = Integer.parseInt(durationStr);

                        // Generate a unique media ID
                        String mediaID = "MOVIE_" + UUID.randomUUID().toString();

                        // Create and add the movie
                        Movie movie = new Movie(mediaID, title, directors, genres,
                                year, duration, contentRating);

                        mediaManager.addMedia(movie);

                    } catch (NumberFormatException exception) {
                        Alert errorAlert = new Alert(AlertType.ERROR);
                        errorAlert.setTitle("Invalid Input");
                        errorAlert.setHeaderText(null);
                        errorAlert.setContentText("Year and duration must be valid integers.");
                        errorAlert.showAndWait();
                        return;

                    } catch (IllegalArgumentException exception) {
                        Alert errorAlert = new Alert(AlertType.ERROR);
                        errorAlert.setTitle("Unable to Add Movie");
                        errorAlert.setHeaderText(null);
                        errorAlert.setContentText(exception.getMessage());
                        errorAlert.showAndWait();
                        return;
                    }

                    Alert alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Notice");
                    alert.setHeaderText(null); // Optional: removes the header area
                    alert.setContentText("Movie added successfully!");

                    // Blocks interaction with other windows until closed
                    alert.showAndWait();

                    // Go back to the previous page after adding
                    switchScene(changeMediaPage("add"));
                });
                // Create a VBox to hold the input fields and submit button
                VBox inputBox = new VBox(10, titleField, directorsField, genresField, yearField,
                        durationField, contentRatingField, submitBtn);
                return mediaFormScene("Add a movie",
                        "Please enter the movie's information.", inputBox,
                        () -> switchScene(changeMediaPage("add")));
            }
        }

        // To remove and edit media, reuse search functionality to find the media item,
        // then remove or edit it
        if (act.equals("remove")) {
            backBtn.setOnAction(event -> switchScene(changeMediaPage("remove")));
            // Removing book
            if (choice.equals("book")) {
                titleLabel.setText("Remove a book");
                titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
                askLabel.setText("Please search for the book you want to remove.");
                askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
                infoLabel.setText("Double-click on a book to remove it.");
                infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

                // Place all books in an observable list for the ListView
                ObservableList<Media> bookList = FXCollections
                        .observableArrayList(mediaManager.getMediaByType(MediaType.BOOK));

                // Wrap in a filtered list
                FilteredList<Media> filteredList = new FilteredList<>(bookList, p -> true);

                // Search bar
                TextField searchField = new TextField();
                searchField.setFocusTraversable(false);
                searchField.setPromptText("Search by title...");

                // Update the filter predicate whenever the search field changes
                searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                    filteredList.setPredicate(media -> {
                        // If filter text is empty, display all media
                        if (newValue == null || newValue.isEmpty()) {
                            return true;
                        }
                        return media.getTitle().toLowerCase().contains(newValue.toLowerCase());
                    });
                });

                // List view to display filtered results
                ListView<Media> listView = new ListView<>(filteredList);
                listView.setPrefHeight(300);
                listView.setCellFactory(param -> new ListCell<>() {
                    @Override
                    protected void updateItem(Media media, boolean empty) {
                        super.updateItem(media, empty);
                        if (empty || media == null) {
                            setText(null);
                        } else {
                            setText(formatMediaListItem(media));
                        }
                    }
                });

                // Select a media item to remove
                listView.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2) { // Double-click to remove
                        Media selectedMedia = listView.getSelectionModel().getSelectedItem();
                        if (selectedMedia != null) {
                            String mediaId = selectedMedia.getMediaId();
                            if (mediaManager.removeMedia(mediaId)) {
                                reviewManager.deleteReviewsForMedia(mediaId);
                                bookList.remove(selectedMedia);
                                Alert alert = new Alert(AlertType.INFORMATION);
                                alert.setTitle("Notice");
                                alert.setHeaderText(null);
                                alert.setContentText("Book removed successfully!");
                                alert.showAndWait();
                            } else {
                                Alert alert = new Alert(AlertType.WARNING);
                                alert.setTitle("Notice");
                                alert.setHeaderText(null);
                                alert.setContentText("The selected book no longer exists.");
                                alert.showAndWait();
                            }
                        }
                    }
                });

                VBox searchAndList = new VBox(10, searchField, listView);
                searchAndList.setAlignment(Pos.CENTER);
                VBox root = new VBox(15, topRow, askLabel, infoLabel,
                        searchAndList, verticalSpacer, bottomRow);
                root.setStyle("-fx-background-color: #d2e6f9;");
                root.setAlignment(Pos.CENTER);
                root.setPadding(new Insets(25));

                root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.getCode() == KeyCode.ESCAPE) {
                        event.consume();
                        backBtn.fire();
                    }
                });

                return new Scene(root, 800, 600);
            }
            // Removing song
            if (choice.equals("song")) {
                titleLabel.setText("Remove a song");
                titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
                askLabel.setText("Please search for the song you want to remove.");
                askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
                infoLabel.setText("Double-click on a song to remove it.");
                infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

                // Place all songs in an observable list for the ListView
                ObservableList<Media> songList = FXCollections
                        .observableArrayList(mediaManager.getMediaByType(MediaType.SONG));

                // Wrap in a filtered list
                FilteredList<Media> filteredList = new FilteredList<>(songList, p -> true);

                // Search bar
                TextField searchField = new TextField();
                searchField.setFocusTraversable(false);
                searchField.setPromptText("Search by title...");

                // Update the filter predicate whenever the search field changes
                searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                    filteredList.setPredicate(media -> {
                        // If filter text is empty, display all media
                        if (newValue == null || newValue.isEmpty()) {
                            return true;
                        }
                        return media.getTitle().toLowerCase().contains(newValue.toLowerCase());
                    });
                });

                // List view to display filtered results
                ListView<Media> listView = new ListView<>(filteredList);
                listView.setPrefHeight(300);
                listView.setCellFactory(param -> new ListCell<>() {
                    @Override
                    protected void updateItem(Media media, boolean empty) {
                        super.updateItem(media, empty);
                        if (empty || media == null) {
                            setText(null);
                        } else {
                            setText(formatMediaListItem(media));
                        }
                    }
                });

                // Select a media item to remove
                listView.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2) { // Double-click to remove
                        Media selectedMedia = listView.getSelectionModel().getSelectedItem();
                        if (selectedMedia != null) {
                            String mediaId = selectedMedia.getMediaId();
                            if (mediaManager.removeMedia(mediaId)) {
                                reviewManager.deleteReviewsForMedia(mediaId);
                                songList.remove(selectedMedia);
                                Alert alert = new Alert(AlertType.INFORMATION);
                                alert.setTitle("Notice");
                                alert.setHeaderText(null);
                                alert.setContentText("Song removed successfully!");
                                alert.showAndWait();
                            } else {
                                Alert alert = new Alert(AlertType.WARNING);
                                alert.setTitle("Notice");
                                alert.setHeaderText(null);
                                alert.setContentText("The selected song no longer exists.");
                                alert.showAndWait();
                            }
                        }
                    }
                });

                VBox searchAndList = new VBox(10, searchField, listView);
                searchAndList.setAlignment(Pos.CENTER);
                VBox root = new VBox(15, topRow, askLabel, infoLabel,
                        searchAndList, verticalSpacer, bottomRow);
                root.setStyle("-fx-background-color: #d2e6f9;");
                root.setAlignment(Pos.CENTER);
                root.setPadding(new Insets(25));

                root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.getCode() == KeyCode.ESCAPE) {
                        event.consume();
                        backBtn.fire();
                    }
                });

                return new Scene(root, 800, 600);
            }
            // Removing movie
            if (choice.equals("movie")) {
                titleLabel.setText("Remove a movie");
                titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
                askLabel.setText("Please search for the movie you want to remove.");
                askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
                infoLabel.setText("Double-click on a movie to remove it.");
                infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

                // Place all movies in an observable list for the ListView
                ObservableList<Media> movieList = FXCollections
                        .observableArrayList(mediaManager.getMediaByType(MediaType.MOVIE));

                // Wrap in a filtered list
                FilteredList<Media> filteredList = new FilteredList<>(movieList, p -> true);

                // Search bar
                TextField searchField = new TextField();
                searchField.setFocusTraversable(false);
                searchField.setPromptText("Search by title...");

                // Update the filter predicate whenever the search field changes
                searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                    filteredList.setPredicate(media -> {
                        // If filter text is empty, display all media
                        if (newValue == null || newValue.isEmpty()) {
                            return true;
                        }
                        return media.getTitle().toLowerCase().contains(newValue.toLowerCase());
                    });
                });

                // List view to display filtered results
                ListView<Media> listView = new ListView<>(filteredList);
                listView.setPrefHeight(300);
                listView.setCellFactory(param -> new ListCell<>() {
                    @Override
                    protected void updateItem(Media media, boolean empty) {
                        super.updateItem(media, empty);
                        if (empty || media == null) {
                            setText(null);
                        } else {
                            setText(formatMediaListItem(media));
                        }
                    }
                });

                // Select a media item to remove
                listView.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2) { // Double-click to remove
                        Media selectedMedia = listView.getSelectionModel().getSelectedItem();
                        if (selectedMedia != null) {
                            String mediaId = selectedMedia.getMediaId();
                            if (mediaManager.removeMedia(mediaId)) {
                                reviewManager.deleteReviewsForMedia(mediaId);
                                movieList.remove(selectedMedia);
                                Alert alert = new Alert(AlertType.INFORMATION);
                                alert.setTitle("Notice");
                                alert.setHeaderText(null);
                                alert.setContentText("Movie removed successfully!");
                                alert.showAndWait();
                            } else {
                                Alert alert = new Alert(AlertType.WARNING);
                                alert.setTitle("Notice");
                                alert.setHeaderText(null);
                                alert.setContentText("The selected movie no longer exists.");
                                alert.showAndWait();
                            }
                        }
                    }
                });

                VBox searchAndList = new VBox(10, searchField, listView);
                searchAndList.setAlignment(Pos.CENTER);
                VBox root = new VBox(15, topRow, askLabel, infoLabel,
                        searchAndList, verticalSpacer, bottomRow);
                root.setStyle("-fx-background-color: #d2e6f9;");
                root.setAlignment(Pos.CENTER);
                root.setPadding(new Insets(25));

                root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.getCode() == KeyCode.ESCAPE) {
                        event.consume();
                        backBtn.fire();
                    }
                });

                return new Scene(root, 800, 600);
            }
        }
        if (act.equals("edit")) {
            backBtn.setOnAction(event -> switchScene(changeMediaPage("edit")));
            // Editing book
            if (choice.equals("book")) {
                titleLabel.setText("Edit a book");
                titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
                askLabel.setText("Please search for the book you want to edit.");
                askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
                infoLabel.setText("Double-click on a book to edit it.");
                infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

                // Place all books in an observable list for the ListView
                ObservableList<Media> bookList = FXCollections
                        .observableArrayList(mediaManager.getMediaByType(MediaType.BOOK));

                // Wrap in a filtered list
                FilteredList<Media> filteredList = new FilteredList<>(bookList, p -> true);

                // Search bar
                TextField searchField = new TextField();
                searchField.setFocusTraversable(false);
                searchField.setPromptText("Search by title...");

                // Update the filter predicate whenever the search field changes
                searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                    filteredList.setPredicate(media -> {
                        // If filter text is empty, display all media
                        if (newValue == null || newValue.isEmpty()) {
                            return true;
                        }
                        return media.getTitle().toLowerCase().contains(newValue.toLowerCase());
                    });
                });

                // List view to display filtered results
                ListView<Media> listView = new ListView<>(filteredList);
                listView.setPrefHeight(300);
                listView.setCellFactory(param -> new ListCell<>() {
                    @Override
                    protected void updateItem(Media media, boolean empty) {
                        super.updateItem(media, empty);
                        if (empty || media == null) {
                            setText(null);
                        } else {
                            setText(formatMediaListItem(media));
                        }
                    }
                });

                // Select a book to edit
                listView.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2) { // Double-click to edit
                        Book selectedMedia = (Book) listView.getSelectionModel().getSelectedItem();
                        if (selectedMedia != null) {
                            TextField titleField = new TextField();
                            titleField.setFocusTraversable(false);
                            titleField.setText(selectedMedia.getTitle());
                            TextField authorsField = new TextField();
                            authorsField.setFocusTraversable(false);
                            authorsField.setText(String.join(", ", selectedMedia.getAuthors()));
                            TextField genresField = new TextField();
                            genresField.setFocusTraversable(false);
                            genresField.setText(String.join(", ", selectedMedia.getGenres()));
                            TextField yearField = new TextField();
                            yearField.setFocusTraversable(false);
                            if (selectedMedia.getReleaseYear() != null) {
                                yearField.setText(
                                        String.valueOf(selectedMedia.getReleaseYear()));
                            }
                            TextField pagesField = new TextField();
                            pagesField.setFocusTraversable(false);
                            if (selectedMedia.getPageCount() != null) {
                                pagesField.setText(
                                        String.valueOf(selectedMedia.getPageCount()));
                            }
                            TextField isbnField = new TextField();
                            isbnField.setFocusTraversable(false);
                            isbnField.setText(selectedMedia.getIsbn());

                            Button submitBtn = new Button("Submit");
                            submitBtn.setStyle("-fx-base: #a5cdf3;");
                            submitBtn.setFocusTraversable(false);
                            submitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                            submitBtn.setOnAction(e -> {
                                String title = titleField.getText().trim();
                                List<String> authors = Arrays.stream(
                                        authorsField.getText().split(","))
                                        .map(String::trim)
                                        .filter(author -> !author.isEmpty())
                                        .toList();
                                List<String> genres = Arrays.stream(
                                        genresField.getText().split(","))
                                        .map(String::trim)
                                        .filter(genre -> !genre.isEmpty())
                                        .toList();
                                String yearStr = yearField.getText().trim();
                                String pagesStr = pagesField.getText().trim();
                                String isbn = isbnField.getText().trim();

                                if (title.isEmpty() || authors.isEmpty()
                                        || genres.isEmpty()) {
                                    Alert alert = new Alert(AlertType.ERROR);
                                    alert.setTitle("Invalid book");
                                    alert.setHeaderText(null);
                                    alert.setContentText(
                                            "Title, authors, and genres are required.");
                                    alert.showAndWait();
                                    return;
                                }

                                Integer year;
                                Integer pages;
                                try {
                                    year = yearStr.isEmpty()
                                            ? null
                                            : Integer.valueOf(yearStr);
                                    pages = pagesStr.isEmpty()
                                            ? null
                                            : Integer.valueOf(pagesStr);
                                } catch (NumberFormatException exception) {
                                    Alert alert = new Alert(AlertType.ERROR);
                                    alert.setTitle("Invalid book");
                                    alert.setHeaderText(null);
                                    alert.setContentText(
                                            "Year and page count must be whole numbers.");
                                    alert.showAndWait();
                                    return;
                                }

                                try {
                                    Book updatedBook = new Book(
                                            selectedMedia.getMediaId(),
                                            title,
                                            authors,
                                            genres,
                                            year,
                                            pages,
                                            isbn.isEmpty() ? null : isbn,
                                            selectedMedia.getAverageRating());
                                    mediaManager.updateMedia(updatedBook);
                                } catch (IllegalArgumentException exception) {
                                    Alert alert = new Alert(AlertType.ERROR);
                                    alert.setTitle("Invalid book");
                                    alert.setHeaderText(null);
                                    alert.setContentText(exception.getMessage());
                                    alert.showAndWait();
                                    return;
                                }

                                Alert alert = new Alert(AlertType.INFORMATION);
                                alert.setTitle("Notice");
                                alert.setHeaderText(null);
                                alert.setContentText("Book edited successfully!");
                                alert.showAndWait();
                                switchScene(
                                        finalModifyPage("edit", "book"));
                            });

                            VBox inputBox = new VBox(10, titleField,
                                    authorsField, genresField, yearField,
                                    pagesField, isbnField, submitBtn);
                            switchScene(mediaFormScene(
                                    "Edit a book",
                                    "Update the book's information.",
                                    inputBox,
                                    () -> switchScene(
                                            finalModifyPage("edit", "book"))));
                        }
                    }
                });
                VBox root = new VBox(15, topRow, askLabel, infoLabel,
                        searchField, listView, verticalSpacer, bottomRow);
                root.setStyle("-fx-background-color: #d2e6f9;");
                root.setAlignment(Pos.CENTER);
                root.setPadding(new Insets(25));
                root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.getCode() == KeyCode.ESCAPE) {
                        event.consume();
                        backBtn.fire();
                    }
                });
                return new Scene(root, 800, 600);
            }
            if (choice.equals("song")) {
                return editMediaSearchPage(MediaType.SONG);
            }
            if (choice.equals("movie")) {
                return editMediaSearchPage(MediaType.MOVIE);
            }
        }

        VBox root = new VBox(15, topRow, askLabel,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #d2e6f9;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85, 0, 0, 0));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    private Scene editMediaSearchPage(MediaType mediaType) {
        String mediaName = switch (mediaType) {
            case SONG -> "song";
            case MOVIE -> "movie";
            case BOOK -> throw new IllegalArgumentException(
                    "Book editing uses its existing edit screen.");
        };

        Label titleLabel = new Label("Edit a " + mediaName);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label askLabel = new Label(
                "Please search for the " + mediaName + " you want to edit.");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        Label infoLabel = new Label(
                "Double-click on a " + mediaName + " to edit it.");
        infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #90b3d5;");
        topRow.setPadding(new Insets(10));

        ObservableList<Media> mediaList = FXCollections.observableArrayList(
                mediaManager.getMediaByType(mediaType));
        FilteredList<Media> filteredList = new FilteredList<>(mediaList, media -> true);

        TextField searchField = new TextField();
        searchField.setFocusTraversable(false);
        searchField.setPromptText("Search by title...");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = newValue == null
                    ? ""
                    : newValue.trim().toLowerCase();
            filteredList.setPredicate(media -> media.getTitle().toLowerCase().contains(query));
        });

        ListView<Media> listView = new ListView<>(filteredList);
        listView.setPrefHeight(300);
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);
                setText(empty || media == null
                        ? null
                        : formatMediaListItem(media));
            }
        });
        listView.setOnMouseClicked(event -> {
            if (event.getClickCount() != 2) {
                return;
            }

            Media selectedMedia = listView.getSelectionModel().getSelectedItem();
            if (selectedMedia instanceof Song song) {
                switchScene(editSongForm(song));
            } else if (selectedMedia instanceof Movie movie) {
                switchScene(editMovieForm(movie));
            }
        });

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-base: #a5cdf3;");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(changeMediaPage("edit")));
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);
        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
        HBox bottomRow = new HBox(backBtn, bottomSpacer);
        bottomRow.setStyle("-fx-background-color: #90b3d5;");

        VBox root = new VBox(15, topRow, askLabel, infoLabel,
                searchField, listView, verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #d2e6f9;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    private Scene editSongForm(Song song) {
        TextField titleField = new TextField(song.getTitle());
        titleField.setFocusTraversable(false);
        titleField.setPromptText("Title");
        TextField artistsField = new TextField(String.join(", ", song.getArtists()));
        artistsField.setFocusTraversable(false);
        artistsField.setPromptText("Artists (comma-separated)");
        TextField genresField = new TextField(String.join(", ", song.getGenres()));
        genresField.setFocusTraversable(false);
        genresField.setPromptText("Genres (comma-separated)");

        Button submitBtn = new Button("Submit");
        submitBtn.setStyle("-fx-base: #a5cdf3;");
        submitBtn.setFocusTraversable(false);
        submitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        submitBtn.setOnAction(event -> {
            String title = titleField.getText().trim();
            List<String> artists = parseCommaSeparated(artistsField.getText());
            List<String> genres = parseCommaSeparated(genresField.getText());
            if (title.isEmpty() || artists.isEmpty() || genres.isEmpty()) {
                showEditError("Title, artists, and genres are required.");
                return;
            }

            try {
                Song updatedSong = new Song(
                        song.getMediaId(),
                        song.getTrackId(),
                        title,
                        artists,
                        song.getAlbumName(),
                        genres,
                        song.getPopularity(),
                        song.getDurationMs(),
                        song.isExplicit(),
                        song.getDanceability(),
                        song.getEnergy(),
                        song.getKey(),
                        song.getLoudness(),
                        song.getMode(),
                        song.getSpeechiness(),
                        song.getAcousticness(),
                        song.getInstrumentalness(),
                        song.getLiveness(),
                        song.getValence(),
                        song.getTempo(),
                        song.getTimeSignature(),
                        song.getSourceIndices(),
                        song.getSourceRecords());
                mediaManager.updateMedia(updatedSong);
            } catch (IllegalArgumentException exception) {
                showEditError(exception.getMessage());
                return;
            }

            showEditSuccess("Song edited successfully!");
            switchScene(editMediaSearchPage(MediaType.SONG));
        });

        VBox inputBox = new VBox(10, titleField, artistsField, genresField,
                submitBtn);
        return mediaFormScene("Edit a song",
                "Update the song's information.", inputBox,
                () -> switchScene(
                        editMediaSearchPage(MediaType.SONG)));
    }

    private Scene editMovieForm(Movie movie) {
        TextField titleField = new TextField(movie.getTitle());
        titleField.setFocusTraversable(false);
        titleField.setPromptText("Title");
        TextField directorsField = new TextField(String.join(", ", movie.getDirectors()));
        directorsField.setFocusTraversable(false);
        directorsField.setPromptText("Directors (comma-separated)");
        TextField genresField = new TextField(String.join(", ", movie.getGenres()));
        genresField.setFocusTraversable(false);
        genresField.setPromptText("Genres (comma-separated)");
        TextField yearField = new TextField(
                String.valueOf(movie.getReleaseYear()));
        yearField.setFocusTraversable(false);
        yearField.setPromptText("Year");
        TextField durationField = new TextField(
                String.valueOf(movie.getDurationMinutes()));
        durationField.setFocusTraversable(false);
        durationField.setPromptText("Duration (minutes)");
        TextField contentRatingField = new TextField(movie.getContentRating());
        contentRatingField.setFocusTraversable(false);
        contentRatingField.setPromptText("Content rating");

        Button submitBtn = new Button("Submit");
        submitBtn.setStyle("-fx-base: #a5cdf3;");
        submitBtn.setFocusTraversable(false);
        submitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        submitBtn.setOnAction(event -> {
            String title = titleField.getText().trim();
            List<String> directors = parseCommaSeparated(directorsField.getText());
            List<String> genres = parseCommaSeparated(genresField.getText());
            String yearValue = yearField.getText().trim();
            String durationValue = durationField.getText().trim();
            String contentRating = contentRatingField.getText().trim();

            if (title.isEmpty() || directors.isEmpty() || genres.isEmpty()) {
                showEditError("Title, directors, and genres are required.");
                return;
            }

            final int year;
            final int duration;
            try {
                year = Integer.parseInt(yearValue);
                duration = Integer.parseInt(durationValue);
            } catch (NumberFormatException exception) {
                showEditError("Year and duration must be whole numbers.");
                return;
            }

            try {
                mediaManager.updateMedia(new Movie(
                        movie.getMediaId(),
                        title,
                        directors,
                        genres,
                        year,
                        duration,
                        contentRating.isEmpty() ? null : contentRating));
            } catch (IllegalArgumentException exception) {
                showEditError(exception.getMessage());
                return;
            }

            showEditSuccess("Movie edited successfully!");
            switchScene(editMediaSearchPage(MediaType.MOVIE));
        });

        VBox inputBox = new VBox(10, titleField, directorsField, genresField,
                yearField, durationField, contentRatingField, submitBtn);
        return mediaFormScene("Edit a movie",
                "Update the movie's information.", inputBox,
                () -> switchScene(
                        editMediaSearchPage(MediaType.MOVIE)));
    }

    private Scene mediaFormScene(
            String title, String prompt, VBox inputBox, Runnable backAction) {
        return createFormScene(
                title, prompt, inputBox, backAction,
                "#90b3d5", "#d2e6f9", "#a5cdf3");
    }

    private Scene reviewFormScene(
            String title, String prompt, VBox inputBox, Runnable backAction) {
        return createFormScene(
                title, prompt, inputBox, backAction,
                "#8585e0", "#d6d6f5", "#adadeb");
    }

    private Scene createFormScene(
            String title,
            String prompt,
            VBox inputBox,
            Runnable backAction,
            String rowColor,
            String backgroundColor,
            String buttonColor) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label promptLabel = new Label(prompt);
        promptLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: " + rowColor + ";");
        topRow.setPadding(new Insets(10));

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-base: " + buttonColor + ";");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> backAction.run());
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);
        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
        HBox bottomRow = new HBox(backBtn, bottomSpacer);
        bottomRow.setStyle("-fx-background-color: " + rowColor + ";");

        VBox root = new VBox(15, topRow, promptLabel, inputBox,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: " + backgroundColor + ";");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });
        return new Scene(root, 800, 600);
    }

    private List<String> parseCommaSeparated(String value) {
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }

    private void showEditError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Invalid media");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showEditSuccess(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Notice");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // --------------------------------------------------------------------------

    // View page - Contains print, search, sort
    // Formatting complete
    private Scene showViewPage() {
        Label titleLabel = new Label("View media and reviews");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label descLabel = new Label("Look through media and reviews.");
        descLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        Label askLabel = new Label("What would you like to do?");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back to home");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showHomeScene()));
        backBtn.setFocusTraversable(false);
        backBtn.setStyle("-fx-base: #eeddaa;");

        // Navigtion buttons - View all, search, sort
        Button viewBtn = new Button("View all media and reviews");
        viewBtn.setFocusTraversable(false);
        Button searchBtn = new Button("Search for media");
        searchBtn.setFocusTraversable(false);
        Button sortBtn = new Button("Sort media by parameter");
        sortBtn.setFocusTraversable(false);

        // Set same width + font
        viewBtn.setPrefWidth(400);
        viewBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        viewBtn.setStyle("-fx-base: #eeddaa;");
        searchBtn.setPrefWidth(400);
        searchBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        searchBtn.setStyle("-fx-base: #eeddaa;");
        sortBtn.setPrefWidth(400);
        sortBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        sortBtn.setStyle("-fx-base: #eeddaa;");

        // Connect buttons to sub-screens
        viewBtn.setOnAction(event -> switchScene(viewAllPage()));
        searchBtn.setOnAction(event -> switchScene(searchPage()));
        sortBtn.setOnAction(event -> switchScene(sortPage()));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #e6cc7f;");
        topRow.setPadding(new Insets(10));

        HBox belowTop = new HBox(descLabel, topSpacer);
        belowTop.setStyle("-fx-background-color: #eeddaa;");
        belowTop.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e6cc7f;");

        VBox btnColumn = new VBox(15, viewBtn, searchBtn, sortBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, belowTop, askLabel, btnColumn,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #f7eed5;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85, 0, 0, 0));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Formatting complete
    private Scene viewAllPage() {
        Label titleLabel = new Label("View all media and reviews");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label infoLabel = new Label(
                "Double-click on a media item to view its details and reviews.");
        infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

        // Place all media and reviews in a list view
        ListView<Media> listView = new ListView<>();
        listView.setItems(FXCollections.observableArrayList(mediaManager.getMediaList()));
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);
                if (empty || media == null) {
                    setText(null);
                } else {
                    setText(formatMediaListItem(media));
                }
            }
        });
        listView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Media selectedMedia = listView.getSelectionModel().getSelectedItem();
                if (selectedMedia != null) {
                    showMediaDetails(selectedMedia, true);
                }
            }
        });
        double rowHeight = 24.0;
        listView.setFixedCellSize(rowHeight);
        listView.setPrefHeight(rowHeight * 15 + 2);
        listView.setMaxHeight(rowHeight * 15 + 2);

        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showViewPage()));
        backBtn.setStyle("-fx-base: #eeddaa;");

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #e6cc7f;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e6cc7f;");

        VBox root = new VBox(15, topRow, infoLabel, listView,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #f7eed5;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    private String formatMediaTitleAndCreator(Media media) {
        return media.getTitle() + " - " + getMediaCreators(media);
    }

    private String formatMediaListItem(Media media) {
        return formatMediaTitleAndCreator(media)
                + " (" + media.getType() + ")";
    }

    private String getMediaCreators(Media media) {
        if (media instanceof Book book) {
            return String.join(", ", book.getAuthors());
        }
        if (media instanceof Movie movie) {
            return String.join(", ", movie.getDirectors());
        }
        if (media instanceof Song song) {
            return String.join(", ", song.getArtists());
        }

        throw new IllegalArgumentException(
                "Unsupported media type: " + media.getClass().getName());
    }

    // Media details page
    private void showMediaDetails(Media media, boolean includeReviews) {
        StringBuilder details = new StringBuilder();
        appendMediaDetail(details, "Title", media.getTitle());
        if (!(media instanceof Song)) {
            appendMediaDetail(details, "Type", media.getType());
        }
        appendMediaDetail(details, "Genres", media.getGenres());
        appendMediaDetail(
                details,
                "Current review average",
                String.format(
                        java.util.Locale.ROOT,
                        "%.1f/5",
                        reviewManager.getAverageRating(media.getMediaId())));

        if (media instanceof Book book) {
            appendMediaDetail(details, "Authors", book.getAuthors());
            appendMediaDetail(details, "Release year", book.getReleaseYear());
            appendMediaDetail(details, "Page count", book.getPageCount());
            appendMediaDetail(details, "ISBN", book.getIsbn());
            appendMediaDetail(
                    details, "Catalog average rating", book.getAverageRating());
        } else if (media instanceof Movie movie) {
            appendMediaDetail(details, "Directors", movie.getDirectors());
            appendMediaDetail(details, "Release year", movie.getReleaseYear());
            appendMediaDetail(
                    details, "Duration (minutes)", movie.getDurationMinutes());
            appendMediaDetail(
                    details, "Content rating", movie.getContentRating());
        } else if (media instanceof Song song) {
            appendMediaDetail(details, "Artists", song.getArtists());
            appendMediaDetail(details, "Album", song.getAlbumName());
        }

        if (includeReviews) {
            details.append("\nReviews\n");
            List<Review> reviews = reviewManager.getReviewsForMedia(media.getMediaId());
            if (reviews.isEmpty()) {
                details.append("No reviews yet.\n");
            } else {
                for (Review review : reviews) {
                    details.append("\nUsername: ")
                            .append(review.getUsername())
                            .append("\nRating: ")
                            .append(review.getRating())
                            .append("/5\nComment: ")
                            .append(review.getComment())
                            .append("\nDate: ")
                            .append(review.getDate().format(
                                    DateTimeFormatter.ofPattern(
                                            "MMMM d, yyyy",
                                            java.util.Locale.ROOT)))
                            .append('\n');
                }
            }
        }

        TextArea detailsArea = new TextArea(details.toString());
        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefColumnCount(60);
        detailsArea.setPrefRowCount(20);

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(includeReviews ? "Media details and reviews" : "Media details");
        alert.setHeaderText(media.getTitle());
        alert.getDialogPane().setContent(detailsArea);
        alert.getDialogPane().setPrefSize(640, 500);
        alert.setResizable(true);
        alert.showAndWait();
    }

    private void appendMediaDetail(
            StringBuilder details, String label, Object value) {
        details.append(label)
                .append(": ")
                .append(value == null ? "Not provided" : value)
                .append('\n');
    }

    // Search page - Contains search features
    // Formatting complete
    private Scene searchPage() {
        Label titleLabel = new Label("Search for media");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label infoLabel = new Label(
                "Double-click on a media item to view its details.");
        infoLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

        // Place all media in an observable list for searching
        ObservableList<Media> mediaList = FXCollections.observableArrayList(mediaManager.getMediaList());

        // Wrap in a filtered list
        FilteredList<Media> filteredList = new FilteredList<>(mediaList, p -> true);

        // Search bar
        TextField searchField = new TextField();
        searchField.setFocusTraversable(false);
        searchField.setPromptText("Search by title...");

        // Update the filter predicate whenever the search field changes
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(media -> {
                // If filter text is empty, display all media
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                return media.getTitle().toLowerCase().contains(newValue.toLowerCase());
            });
        });

        // List view to display filtered results
        ListView<Media> listView = new ListView<>(filteredList);
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);
                if (empty || media == null) {
                    setText(null);
                } else {
                    setText(formatMediaListItem(media));
                }
            }
        });
        listView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Media selectedMedia = listView.getSelectionModel().getSelectedItem();
                if (selectedMedia != null) {
                    showMediaDetails(selectedMedia, true);
                }
            }
        });

        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setFocusTraversable(false);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showViewPage()));
        backBtn.setStyle("-fx-base: #eeddaa;");

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #e6cc7f;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e6cc7f;");

        VBox root = new VBox(15, topRow, infoLabel, searchField, listView,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #f7eed5;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Sort page - Contains sort features
    // Formatting complete
    private Scene sortPage() {
        Label titleLabel = new Label("Sort media by parameter");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label askLabel = new Label("What parameter would you like to sort by?");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showViewPage()));
        backBtn.setFocusTraversable(false);
        backBtn.setStyle("-fx-base: #eeddaa;");

        Button titleBtn = new Button("Sort by title");
        titleBtn.setFocusTraversable(false);
        Button typeBtn = new Button("Sort by type");
        typeBtn.setFocusTraversable(false);
        Button ratingBtn = new Button("Sort by rating");
        ratingBtn.setFocusTraversable(false);

        // Set same width + font
        titleBtn.setPrefWidth(400);
        titleBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleBtn.setStyle("-fx-base: #eeddaa;");
        typeBtn.setPrefWidth(400);
        typeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        typeBtn.setStyle("-fx-base: #eeddaa;");
        ratingBtn.setPrefWidth(400);
        ratingBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        ratingBtn.setStyle("-fx-base: #eeddaa;");

        titleBtn.setOnAction(event ->
                sortAndSave(mediaManager::sortByTitle));
        typeBtn.setOnAction(event ->
                sortAndSave(mediaManager::sortByType));
        ratingBtn.setOnAction(event ->
                sortAndSave(() -> mediaManager.sortByRating(reviewManager)));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #e6cc7f;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e6cc7f;");

        VBox btnColumn = new VBox(15, titleBtn, typeBtn, ratingBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, askLabel, btnColumn,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #f7eed5;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85, 0, 0, 0));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    private void sortAndSave(Supplier<ArrayList<Media>> sorter) {
        ArrayList<Media> mediaList = sorter.get();
        mediaManager.saveMediaOrder(mediaList);

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Notice");
        alert.setHeaderText(null);
        alert.setContentText("Media sorted and saved successfully!");
        alert.showAndWait();
    }

    // --------------------------------------------------------------------------

    // Recomendations page - Contains recomendation features
    // Formatting complete
    private Scene showRecPage() {
        Label titleLabel = new Label("Get recommendations");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label descLabel = new Label("Get personalized recommendations.");
        descLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        Label askLabel = new Label("What kind of recommendation would you like?");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back to home");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showHomeScene()));
        backBtn.setFocusTraversable(false);
        backBtn.setStyle("-fx-base: #eeaaaa;");

        Button bookBtn = new Button("A book recommendation");
        bookBtn.setFocusTraversable(false);
        Button songBtn = new Button("A song recommendation");
        songBtn.setFocusTraversable(false);
        Button movieBtn = new Button("A movie recommendation");
        movieBtn.setFocusTraversable(false);

        // Set same width + font
        bookBtn.setPrefWidth(400);
        bookBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        bookBtn.setStyle("-fx-base: #eeaaaa;");
        songBtn.setPrefWidth(400);
        songBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        songBtn.setStyle("-fx-base: #eeaaaa;");
        movieBtn.setPrefWidth(400);
        movieBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        movieBtn.setStyle("-fx-base: #eeaaaa;");

        // Connect each category to its recommendations.
        bookBtn.setOnAction(event -> switchScene(getRecPage(MediaType.BOOK)));
        songBtn.setOnAction(event -> switchScene(getRecPage(MediaType.SONG)));
        movieBtn.setOnAction(event -> switchScene(getRecPage(MediaType.MOVIE)));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #e67f7f;");
        topRow.setPadding(new Insets(10));

        HBox belowTop = new HBox(descLabel, topSpacer);
        belowTop.setStyle("-fx-background-color: #eeaaaa;");
        belowTop.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e67f7f;");

        VBox btnColumn = new VBox(15, bookBtn, songBtn, movieBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, belowTop, askLabel, btnColumn,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #f7d5d5;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85, 0, 0, 0));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }// end showRecPage

    // Formatting completed
    private Scene getRecPage(MediaType mediaType) {

        String mediaName = switch (mediaType) {
            case BOOK -> "book";
            case SONG -> "song";
            case MOVIE -> "movie";
        };
        Label titleLabel = new Label(
                Character.toUpperCase(mediaName.charAt(0))
                        + mediaName.substring(1) + " recommendations");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label askLabel = new Label(
                "Recommendations based on your review activity.");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

        ArrayList<Media> recommendations = recommendationEngine.recommendMedia(
                mediaManager, reviewManager, username, mediaType);
        Label emptyLabel = new Label(
                "No recommendations are available yet. Add reviews for this media type: "
                        + mediaType + ", or try another category.");
        emptyLabel.setWrapText(true);
        ListView<Media> listView = new ListView<>(
                FXCollections.observableArrayList(recommendations));
        listView.setPrefHeight(300);
        listView.setPlaceholder(emptyLabel);
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);
                if (empty || media == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                Label nameLabel = new Label(formatMediaTitleAndCreator(media));
                nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                Label detailsLabel = new Label(
                        media.getType() + " | Genres: "
                                + String.join(", ", media.getGenres())
                                + " | Average review: "
                                + String.format(
                                        java.util.Locale.ROOT, "%.1f/5",
                                        reviewManager.getAverageRating(
                                                media.getMediaId())));
                detailsLabel.setWrapText(true);
                VBox cellContent = new VBox(3, nameLabel, detailsLabel);
                setText(null);
                setGraphic(cellContent);
            }
        });

        // For aligning labels in corners
        // Horizontal spacers push left and right labels apart
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Vertical spacer pushes top and bottom HBoxes apart
        Region verticalSpacer = new Region();
        VBox.setVgrow(verticalSpacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> switchScene(showRecPage()));
        backBtn.setFocusTraversable(false);
        backBtn.setStyle("-fx-base: #eeaacc;");

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #e67fb3;");
        topRow.setPadding(new Insets(10));

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e67fb3;");

        VBox root = new VBox(15, topRow, askLabel, listView,
                verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #f7d5e6;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }// end getRecPage

    // --------------------------------------------------------------------------

    private Scene showCollectPage() {
        Label titleLabel = new Label("Your collections");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 40));

        Label promptLabel = new Label("Create a collection to organize media.");
        promptLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 20));

        TextField nameInput = new TextField();
        nameInput.setPromptText("Collection name");
        nameInput.setMaxWidth(360);

        ListView<MediaCollection> collectionList = new ListView<>();
        collectionList.setPlaceholder(new Label("You have no collections yet."));
        collectionList.setPrefHeight(250);
        collectionList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(MediaCollection collection, boolean empty) {
                super.updateItem(collection, empty);
                setText(empty || collection == null
                        ? null
                        : collection.getName());
            }
        });
        collectionList.setOnMouseClicked(event -> {
            if (event.getClickCount() != 2) {
                return;
            }

            MediaCollection selectedCollection = collectionList
                    .getSelectionModel().getSelectedItem();
            if (selectedCollection == null) {
                return;
            }

            ListView<Media> collectionMediaList = new ListView<>(
                    FXCollections.observableArrayList(
                            UserManager.getInstance().getCollectionMedia(
                                    username, selectedCollection.getName())));
            collectionMediaList.setPlaceholder(
                    new Label("This collection is empty."));
            collectionMediaList.setPrefSize(400, 280);
            collectionMediaList.setCellFactory(list -> new ListCell<>() {
                @Override
                protected void updateItem(Media media, boolean empty) {
                    super.updateItem(media, empty);
                    setText(empty || media == null
                            ? null
                            : formatMediaListItem(media));
                }
            });
            collectionMediaList.setOnMouseClicked(mediaEvent -> {
                if (mediaEvent.getClickCount() != 2) {
                    return;
                }

                Media selectedMedia = collectionMediaList
                        .getSelectionModel().getSelectedItem();
                if (selectedMedia == null) {
                    return;
                }

                try {
                    boolean removed = UserManager.getInstance()
                            .removeFromCollection(
                                    username,
                                    selectedCollection.getName(),
                                    selectedMedia.getMediaId());
                    if (removed) {
                        collectionMediaList.getItems().remove(selectedMedia);
                    } else {
                        Alert warning = new Alert(AlertType.WARNING);
                        warning.setTitle("Media not in collection");
                        warning.setHeaderText(null);
                        warning.setContentText(
                                "That media item is no longer in this collection.");
                        warning.showAndWait();
                    }
                } catch (IllegalStateException e) {
                    Alert error = new Alert(AlertType.ERROR);
                    error.setTitle("Unable to save collection");
                    error.setHeaderText(
                            "The media could not be removed from the collection.");
                    error.setContentText(e.getMessage());
                    error.showAndWait();
                }
            });

            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Collection contents");
            alert.setHeaderText(selectedCollection.getName());
            VBox dialogContent = new VBox(
                    8,
                    new Label("Double-click a media item to remove it."),
                    collectionMediaList);
            alert.getDialogPane().setContent(dialogContent);
            alert.showAndWait();
        });
        collectionList.setItems(FXCollections.observableArrayList(
                UserManager.getInstance().getCollections(username)));
        collectionList.getSelectionModel().selectFirst();

        Button createButton = new Button("Create collection");
        createButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        createButton.setOnAction(event -> {
            String name = nameInput.getText().trim();
            if (name.isEmpty()) {
                Alert alert = new Alert(AlertType.WARNING);
                alert.setTitle("Collection name required");
                alert.setHeaderText(null);
                alert.setContentText("Enter a name for your collection.");
                alert.showAndWait();
                return;
            }

            try {
                boolean created = UserManager.getInstance()
                        .createCollection(username, name);
                if (!created) {
                    Alert alert = new Alert(AlertType.WARNING);
                    alert.setTitle("Collection already exists");
                    alert.setHeaderText(null);
                    alert.setContentText(
                            "Choose a different name for your collection.");
                    alert.showAndWait();
                    return;
                }

                collectionList.setItems(FXCollections.observableArrayList(
                        UserManager.getInstance().getCollections(username)));
                collectionList.getSelectionModel()
                        .select(collectionList.getItems().size() - 1);
                nameInput.clear();
            } catch (IllegalArgumentException e) {
                Alert alert = new Alert(AlertType.WARNING);
                alert.setTitle("Invalid collection name");
                alert.setHeaderText(null);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            } catch (IllegalStateException e) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Unable to save collection");
                alert.setHeaderText("Your collection could not be saved.");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        });
        nameInput.setOnAction(event -> createButton.fire());

        HBox createRow = new HBox(10, nameInput, createButton);
        createRow.setAlignment(Pos.CENTER);

        Label collectionsLabel = new Label("Select a collection");
        ObservableList<Media> catalogMedia = FXCollections.observableArrayList(
                mediaManager.getMediaList());
        FilteredList<Media> filteredMedia = new FilteredList<>(
                catalogMedia, media -> true);
        TextField mediaSearchField = new TextField();
        mediaSearchField.setFocusTraversable(false);
        mediaSearchField.setPromptText("Search media by title...");

        ListView<Media> mediaList = new ListView<>(filteredMedia);
        mediaList.setPlaceholder(new Label("No matching media found."));
        mediaList.setPrefHeight(210);
        mediaList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);
                setText(empty || media == null
                        ? null
                        : formatMediaListItem(media));
            }
        });
        mediaSearchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    String query = newValue == null
                            ? ""
                            : newValue.trim().toLowerCase();
                    filteredMedia.setPredicate(media -> media.getTitle()
                            .toLowerCase().contains(query));
                    mediaList.getSelectionModel().clearSelection();
                });

        Label mediaLabel = new Label("Select media to add");
        VBox collectionsPane = new VBox(6, collectionsLabel, collectionList);
        VBox mediaPane = new VBox(6, mediaLabel, mediaSearchField, mediaList);
        HBox selectionRow = new HBox(12, collectionsPane, mediaPane);
        HBox.setHgrow(mediaPane, Priority.ALWAYS);

        Label addStatusLabel = new Label();
        Button addMediaButton = new Button("Add selected media");
        addMediaButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        addMediaButton.setOnAction(event -> {
            MediaCollection selectedCollection = collectionList
                    .getSelectionModel().getSelectedItem();
            Media selectedMedia = mediaList.getSelectionModel()
                    .getSelectedItem();
            if (selectedCollection == null || selectedMedia == null) {
                Alert alert = new Alert(AlertType.WARNING);
                alert.setTitle("Select collection and media");
                alert.setHeaderText(null);
                alert.setContentText(
                        "Choose a collection and a media item to continue.");
                alert.showAndWait();
                return;
            }

            try {
                boolean added = UserManager.getInstance().addToCollection(
                        username,
                        selectedCollection.getName(),
                        selectedMedia.getMediaId());
                if (!added) {
                    Alert alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Media already in collection");
                    alert.setHeaderText(null);
                    alert.setContentText(
                            "That media item is already in this collection.");
                    alert.showAndWait();
                    return;
                }

                addStatusLabel.setText("Added \"" + selectedMedia.getTitle()
                        + "\" to \"" + selectedCollection.getName() + "\".");
            } catch (IllegalArgumentException e) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Unable to add media");
                alert.setHeaderText("The selected media could not be added.");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            } catch (IllegalStateException e) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Unable to save collection");
                alert.setHeaderText("Your collection could not be saved.");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        });

        Button backButton = new Button("Back to home");
        backButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        backButton.setOnAction(event -> switchScene(showHomeScene()));

        VBox root = new VBox(10, titleLabel, promptLabel, createRow,
                selectionRow, addMediaButton, addStatusLabel, backButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                backButton.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

}
