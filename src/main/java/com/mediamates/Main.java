
/*
 * MediaMates
 * Main.java
 * Author: Taylor DeBerry
 *
 * This is where the program starts.
 */

package com.mediamates;

import manager.ReviewManager;
import model.MediaType;
import recommendation.RecommendationEngine;
import model.Media;
import manager.ReviewController;
import manager.MediaManager;

import java.util.ArrayList;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;

public class Main extends Application {

    private Stage primaryStage;
    private String username;
    // Shared review objects used throughout the application.
    private ReviewManager reviewManager = new ReviewManager();
    private MediaManager mediaManager = new MediaManager();
    private ReviewController reviewController =
        new ReviewController(reviewManager);
    private RecommendationEngine recommendationEngine = new RecommendationEngine();
    public static void main(String[] args) {
        //Starts the JavaFX application.
        launch(args);
    }

    // Xandra Quevedo
    // GUI code
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("MediaMates");

        //Begin with welcome screen
        primaryStage.setScene(showWelcomeScene());
        primaryStage.show();
    }

    // 1 - Welcome screen
    private Scene showWelcomeScene() {
        // Welcome message
        Label welcomeLabel = new Label("Welcome to MediaMates!");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));

        // Prompt, input field
        Label promptLabel = new Label("Enter your name:");
        promptLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        TextField nameInput = new TextField();
        nameInput.setPromptText("Your name...");
        nameInput.setMaxWidth(400);

        //Submit button and action
        Button continueButton = new Button("Continue");
        continueButton.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        continueButton.setDefaultButton(true);
        continueButton.setOnAction(event -> {
            String input = nameInput.getText().trim();
            if (!input.isEmpty()) {
                this.username = input;
                // Transition to home page
                primaryStage.setScene(showHomeScene());
            }
        });

        VBox root = new VBox(15, welcomeLabel, promptLabel, nameInput, 
            continueButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        
        return new Scene(root, 800, 600);
    }

    // 2 - Home page
    private Scene showHomeScene() {
        Label hiLabel = new Label("Hi, " + username + "!");
        hiLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        hiLabel.setPrefHeight(50);
        Label askLabel = new Label("What would you like to do?");
        askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 36));

        // Navigtion buttons - Split between modify, view, recommendations
        Button changeBtn = new Button("Modify media & reviews");
        Button viewBtn = new Button("View media & reviews");
        Button recBtn = new Button("Get recommendations");

        // Set same width + font
        changeBtn.setPrefWidth(400);
        changeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        viewBtn.setPrefWidth(400);
        viewBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        recBtn.setPrefWidth(400);
        recBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Connect buttons to sub-screens
        changeBtn.setOnAction(event -> primaryStage.setScene(showModifyPage()));
        viewBtn.setOnAction(event -> primaryStage.setScene(showViewPage()));
        recBtn.setOnAction(event -> primaryStage.setScene(showRecPage()));

        VBox root = new VBox(10, hiLabel, askLabel, changeBtn, viewBtn, recBtn);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        // Specify added margins for all but hiLabel, so that it's close to askLabel
        VBox.setMargin(askLabel, new Insets(0,0,10,0));
        VBox.setMargin(changeBtn, new Insets(0,0,10,0));
        VBox.setMargin(viewBtn, new Insets(0,0,10,0));
        VBox.setMargin(recBtn, new Insets(0,0,10,0));

        return new Scene(root, 800, 600);
    }

    //--------------------------------------------------------------------------

    // Modify choice page - Choose between media or reviews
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
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> primaryStage.setScene(showHomeScene()));

        Button mediaBtn = new Button("Media");
        mediaBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        mediaBtn.setOnAction(event -> primaryStage.setScene(mediaModifyPage()));
        mediaBtn.setPrefWidth(100);
        Button reviewsBtn = new Button("Reviews");
        reviewsBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        reviewsBtn.setOnAction(event -> primaryStage.setScene(reviewModifyPage()));
        reviewsBtn.setPrefWidth(100);

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #78b2ec;");

        HBox belowTop = new HBox(descLabel, topSpacer);
        belowTop.setStyle("-fx-background-color: #5291d0;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #8078ec;");

        HBox buttonRow = new HBox(20, mediaBtn, reviewsBtn);
        buttonRow.setAlignment(Pos.CENTER);
        
        VBox root = new VBox(15, topRow, belowTop, askLabel, 
            buttonRow, verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #b7e2f6;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Optional/possible media choice page vvv
    /*
    FIXME - I don't know for sure if it matters that we know what media type
    that the user is working with. This method can be finished if it does matter.

    // Media choice page
    private Scene mediaChoicePage() {
        Label titleLabel = new Label("Choose a media type");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Label askLabel = new Label("What media type would you like to edit?");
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
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> primaryStage.setScene(showModifyPage()));

        Button booksBtn = new Button("Books");
        booksBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        booksBtn.setOnAction(event -> primaryStage.setScene(showHomeScene()));
        booksBtn.setPrefWidth(100);
        Button songsBtn = new Button("Songs");
        songsBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        songsBtn.setOnAction(event -> primaryStage.setScene(showHomeScene()));
        songsBtn.setPrefWidth(100);
        Button moviesBtn = new Button("Movies");
        moviesBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        moviesBtn.setOnAction(event -> primaryStage.setScene(showHomeScene()));
        moviesBtn.setPrefWidth(100);

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #78b2ec;");

        HBox belowTop = new HBox(topSpacer);
        belowTop.setStyle("-fx-background-color: #5291d0;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #8078ec;");

        HBox buttonRow = new HBox(20, mediaBtn, reviewsBtn);
        buttonRow.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, belowTop, askLabel, 
            buttonRow, verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #b7e2f6;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }
        */
    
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
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> primaryStage.setScene(showModifyPage()));

        // Navigtion buttons - Add, remove, edit
        Button addBtn = new Button("Add media");
        Button removeBtn = new Button("Remove media");
        Button editBtn = new Button("Edit media");

        // Set same width + font
        addBtn.setPrefWidth(400);
        addBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        removeBtn.setPrefWidth(400);
        removeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        editBtn.setPrefWidth(400);
        editBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Connect buttons to sub-screens
        //FIXME
        addBtn.setOnAction(event -> primaryStage.setScene(changeMediaPage("add")));
        removeBtn.setOnAction(event -> primaryStage.setScene(changeMediaPage("remove")));
        editBtn.setOnAction(event -> primaryStage.setScene(changeMediaPage("edit")));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #78b2ec;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #8078ec;");

        VBox btnColumn = new VBox(15, addBtn, removeBtn, editBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, askLabel, btnColumn,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #b7e2f6;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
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
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> primaryStage.setScene(mediaModifyPage()));

        // Navigation buttons
        Button bookBtn = new Button("Book");
        Button songBtn = new Button("Song");
        Button movieBtn = new Button("Movie");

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
            bookBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("add", "book")));
            songBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("add", "song")));
            movieBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("add", "movie")));
        }

        if (act.equals("remove")) {
            titleLabel.setText("Remove media");
            titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
            askLabel.setText("What would you like to remove?");
            askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

            // Connect buttons to sub-screens
            bookBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("remove", "book")));
            songBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("remove", "song")));
            movieBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("remove", "movie")));
        }
        
        if (act.equals("edit")) {
            titleLabel.setText("Edit media");
            titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
            askLabel.setText("What would you like to edit?");
            askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

            // Connect buttons to sub-screens
            bookBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("edit", "book")));
            songBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("edit", "song")));
            movieBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("edit", "movie")));
        }

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #78b2ec;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #8078ec;");

        VBox btnColumn = new VBox(15, bookBtn, songBtn, movieBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, askLabel, btnColumn,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #b7e2f6;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Review modify page - Contains add, remove, modify
    // FIXME - This doesn't go anywhere right now! Add later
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
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> primaryStage.setScene(showModifyPage()));

        // Navigtion buttons - Add, remove, edit
        Button addBtn = new Button("Add review");
        Button removeBtn = new Button("Remove review");
        Button editBtn = new Button("Edit review");

        // Set same width + font
        addBtn.setPrefWidth(400);
        addBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        removeBtn.setPrefWidth(400);
        removeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        editBtn.setPrefWidth(400);
        editBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Connect buttons to sub-screens
        //FIXME
        addBtn.setOnAction(event -> primaryStage.setScene(showModifyPage()));
        removeBtn.setOnAction(event -> primaryStage.setScene(showViewPage()));
        editBtn.setOnAction(event -> primaryStage.setScene(showRecPage()));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #78b2ec;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #8078ec;");

        VBox btnColumn = new VBox(15, addBtn, removeBtn, editBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, askLabel, btnColumn,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #b7e2f6;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Change media page - Takes an act and is different depending on it
    private Scene finalModifyPage(String act, String choice) {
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
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        // Dynamic back button
        if (act.equals("add")) {
            backBtn.setOnAction(event -> primaryStage.setScene(changeMediaPage("add")));
        }
        if (act.equals("remove")) {
            backBtn.setOnAction(event -> primaryStage.setScene(changeMediaPage("remove")));
        }
        if (act.equals("edit")) {
            backBtn.setOnAction(event -> primaryStage.setScene(changeMediaPage("edit")));
        }

        // Navigation buttons
        Button bookBtn = new Button("Book");
        Button songBtn = new Button("Song");
        Button movieBtn = new Button("Movie");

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
            bookBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("add", "book")));
            songBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("add", "song")));
            movieBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("add", "movie")));
        }

        if (act.equals("remove")) {
            titleLabel.setText("Remove media");
            titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
            askLabel.setText("What would you like to remove?");
            askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

            // Connect buttons to sub-screens
            bookBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("remove", "book")));
            songBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("remove", "song")));
            movieBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("remove", "movie")));
        }
        
        if (act.equals("edit")) {
            titleLabel.setText("Edit media");
            titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));
            askLabel.setText("What would you like to edit?");
            askLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

            // Connect buttons to sub-screens
            bookBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("edit", "book")));
            songBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("edit", "song")));
            movieBtn.setOnAction(event -> primaryStage.setScene(finalModifyPage("edit", "movie")));
        }

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #78b2ec;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #8078ec;");

        VBox btnColumn = new VBox(15, bookBtn, songBtn, movieBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, askLabel, btnColumn,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #b7e2f6;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    //--------------------------------------------------------------------------

    // View page - Contains print, search, sort
    // FIXME - This doesn't go anywhere right now! Add later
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
        backBtn.setOnAction(event -> primaryStage.setScene(showHomeScene()));

        // Navigtion buttons - View all, search, sort
        Button viewBtn = new Button("View all media and reviews");
        Button searchBtn = new Button("Search for media");
        Button sortBtn = new Button("Sort media by parameter");

        // Set same width + font
        viewBtn.setPrefWidth(400);
        viewBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        searchBtn.setPrefWidth(400);
        searchBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        sortBtn.setPrefWidth(400);
        sortBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Connect buttons to sub-screens
        //FIXME
        viewBtn.setOnAction(event -> primaryStage.setScene(viewAllPage()));
        searchBtn.setOnAction(event -> primaryStage.setScene(searchPage()));
        sortBtn.setOnAction(event -> primaryStage.setScene(sortPage()));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #ecde78;");

        HBox belowTop = new HBox(descLabel, topSpacer);
        belowTop.setStyle("-fx-background-color: #d0b952;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e0ec78;");

        VBox btnColumn = new VBox(15, viewBtn, searchBtn, sortBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, belowTop, askLabel, btnColumn,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #dbd2b2;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    private Scene viewAllPage() {
        Label titleLabel = new Label("View all media and reviews");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));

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
                    setText(media.getTitle() + " (" + media.getType() + ")");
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
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> primaryStage.setScene(showViewPage()));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #ecde78;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e0ec78;");

        VBox root = new VBox(15, topRow, listView,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #dbd2b2;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Search page - Contains search features
    private Scene searchPage() {
        Label titleLabel = new Label("Search for media");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));

        // Place all media in an observable list for searching
        ObservableList<Media> mediaList = FXCollections.observableArrayList(mediaManager.getMediaList());

        // Wrap in a filtered list
        FilteredList<Media> filteredList = new FilteredList<>(mediaList, p -> true);

        // Search bar
        TextField searchField = new TextField();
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
                    setText(media.getTitle() + " (" + media.getType() + ")");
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
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backBtn.setOnAction(event -> primaryStage.setScene(showViewPage()));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #ecde78;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e0ec78;");

        VBox root = new VBox(15, topRow, searchField, listView,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #dbd2b2;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    // Sort page - Contains sort features
    // FIXME - This doesn't do anything right now because there is no sort method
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
        backBtn.setOnAction(event -> primaryStage.setScene(showViewPage()));

        Button titleBtn = new Button("Sort by title");
        Button typeBtn = new Button("Sort by type");
        Button ratingBtn = new Button("Sort by rating");

        // Set same width + font
        titleBtn.setPrefWidth(400);
        titleBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        typeBtn.setPrefWidth(400);
        typeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        ratingBtn.setPrefWidth(400);
        ratingBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #ecde78;");

        HBox belowTop = new HBox(askLabel, topSpacer);
        belowTop.setStyle("-fx-background-color: #d0b952;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #e0ec78;");

        VBox root = new VBox(15, topRow, titleBtn, typeBtn, ratingBtn,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #dbd2b2;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    //--------------------------------------------------------------------------

    // Recomendations page - Contains recomendation features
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
        backBtn.setOnAction(event -> primaryStage.setScene(showHomeScene()));

        Button bookBtn = new Button("A book recommendation");
        Button songBtn = new Button("A song recommendation");
        Button movieBtn = new Button("A movie recommendation");

        // Set same width + font
        bookBtn.setPrefWidth(400);
        bookBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        songBtn.setPrefWidth(400);
        songBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        movieBtn.setPrefWidth(400);
        movieBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Connect buttons to sub-screens
        //FIXME
        bookBtn.setOnAction(event -> primaryStage.setScene(getRecPage(MediaType.BOOK)));
        songBtn.setOnAction(event -> primaryStage.setScene(getRecPage(MediaType.SONG)));
        movieBtn.setOnAction(event -> primaryStage.setScene(getRecPage(MediaType.MOVIE)));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #f07c7c;");

        HBox belowTop = new HBox(descLabel, topSpacer);
        belowTop.setStyle("-fx-background-color: #d05252;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #ee708b;");

        VBox btnColumn = new VBox(15, bookBtn, songBtn, movieBtn);
        btnColumn.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, topRow, belowTop, askLabel, btnColumn,
            verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #f4cdda;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }

    private Scene getRecPage(MediaType mediaType) {
        // Set up labels so they can be modified in if statements
        Label titleLabel = new Label();
        Label askLabel = new Label();

        if (mediaType.equals(MediaType.BOOK)) {
            titleLabel.setText("Book recommendation");
        }
        if (mediaType.equals(MediaType.SONG)) {
            titleLabel.setText("Song recommendation");
        }
        if (mediaType.equals(MediaType.MOVIE)) {
            titleLabel.setText("Movie recommendation");
        }
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));

        // List for recs
        ListView<Media> listView = new ListView<>();
        listView.setPrefHeight(300);
        listView.setVisible(false);
        listView.setManaged(false);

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
        backBtn.setOnAction(event -> primaryStage.setScene(showRecPage()));

        // Rec button
        Button recBtn = new Button("Get my recommendations");
        recBtn.setOnAction(event -> {
            listView.setVisible(true);
            listView.setManaged(true);
        });
        recBtn.setPrefWidth(400);
        recBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Get recs
        ArrayList<Media> recs = recommendationEngine.recommendMedia(mediaManager,
            reviewManager, username, mediaType);
        listView.setItems(FXCollections.observableArrayList(recs));

        HBox topRow = new HBox(titleLabel, topSpacer);
        topRow.setStyle("-fx-background-color: #78b2ec;");

        HBox bottomRow = new HBox(backBtn, verticalSpacer);
        bottomRow.setStyle("-fx-background-color: #8078ec;");

        VBox root = new VBox(15, topRow, recBtn, listView,
             verticalSpacer, bottomRow);
        root.setStyle("-fx-background-color: #b7e2f6;");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        VBox.setMargin(askLabel, new Insets(85,0,0,0));

        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                backBtn.fire();
            }
        });

        return new Scene(root, 800, 600);
    }
}
