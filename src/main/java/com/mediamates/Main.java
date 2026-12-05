
/*
 * MediaMates
 * Main.java
 * Author: Taylor DeBerry
 *
 * This is where the program starts.
 */

package com.mediamates;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    public static void main(String[] args) {
        // Starts the JavaFX application.
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Label label = new Label("Welcome to MediaMates!");

        Scene scene = new Scene(new StackPane(label), 400, 250);

        stage.setTitle("MediaMates");
        stage.setScene(scene);
        stage.show();
    }
}
