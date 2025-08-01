package application;

import java.io.IOException;
import java.util.Objects;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            // Load the FXML file

        	// ...

        	Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/application/fxml/Home.fxml")));

            // Create a Scene with the loaded FXML content
            Scene scene = new Scene(root);

            // Set the title for the stage
            stage.setTitle("KaashPay");

            // Set the scene to the stage
            stage.setScene(scene);

            // Display the stage
            stage.show();
        } catch (IOException e) {
            e.printStackTrace(); // Handle the exception if the FXML file is not found or has an error
        }
    }

    public static void main(String[] args) {
        // Launch the JavaFX application
        launch(args);
    }
}