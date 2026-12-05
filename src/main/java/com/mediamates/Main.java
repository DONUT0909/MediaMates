
/*
 * MediaMates
 * Main.java
 * Author: Taylor DeBerry
 *
 * This is where the program starts.
 */

package com.mediamates;

import javafx.application.Application;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class Main extends Application {

    private Stage primaryStage;
    private String username;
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
        nameInput.setPromptText("Your name..");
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
        Label homeLabel = new Label("Hi, " + username + "! What would you like to do?");
        homeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));

        // Navigtion buttons - Split between modify, view, recommendations
        Button changeBtn = new Button("Modify media & reviews");
        Button viewBtn = new Button("View media & reviews");
        Button recBtn = new Button("Get recommendations");

        // Set same width
        changeBtn.setPrefWidth(400);
        changeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        viewBtn.setPrefWidth(400);
        viewBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        recBtn.setPrefWidth(400);
        recBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Connect buttons to sub-screens
        changeBtn.setOnAction(event -> primaryStage.setScene(createSubScene("Modify media and reviews", 
        "Add, delete, or edit media and reviews.")));
        viewBtn.setOnAction(event -> primaryStage.setScene(createSubScene("View media and reviews", 
        "Look through media and reviews.")));
        recBtn.setOnAction(event -> primaryStage.setScene(createSubScene("Get recommendations", 
        "Get personalized recommendations.")));

        VBox root = new VBox(20, homeLabel, changeBtn, viewBtn, recBtn);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        return new Scene(root, 800, 600);
    }

    // 3 - Subpages / subscenes, including a back button
    private Scene createSubScene(String pageTitle, String pageDesc) {
        Label titleLabel = new Label(pageTitle);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 44));

        Label descLabel = new Label(pageDesc);
        descLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));

        Button backButton = new Button("Back to home");
        backButton.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        backButton.setOnAction(event -> primaryStage.setScene(showHomeScene()));

        VBox root = new VBox(15, titleLabel, descLabel, backButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        return new Scene(root, 800, 600);
    }
}
