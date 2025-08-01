package application;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import application.Models.UserData; // Importing the UserData model for accessing user-specific data
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField usernameField; // Input field for the username

    @FXML
    private PasswordField passwordField; // Input field for the password

    private Button loginButton; // Button for triggering the login action

    // JDBC URL, username, and password for the database connection
    private static final String DB_URL = "jdbc:mysql://localhost:3306/kaashpay";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // Handles the login button click event
    @FXML
    private void handleLogin(ActionEvent event) {
        // Retrieve input values from the form
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Validate that username and password fields are not empty
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Validation Error", "Username and Password cannot be empty.");
            return;
        }

        // Check if the login credentials are valid
        if (isValidLogin(username, password)) {
            // Navigate to the dashboard if the login is successful
            switchScene(event, "fxml/Dashboard.fxml");
        } else {
            // Show an error alert if login fails
            showAlert("Login Error", "Invalid username or password. Please try again.");
        }
    }

    // Verifies login credentials against the database
    private boolean isValidLogin(String username, String password) {
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // SQL query to validate user credentials and retrieve user details
            String query = "SELECT u.id, u.amount, u.email, ud.accNo FROM users u JOIN userdata ud ON u.userId = ud.id WHERE email = ? AND password = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, username); // Set the email parameter
            stmt.setString(2, password); // Set the password parameter
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                // If user is found, set the session variables
                UserSession.setId(rs.getInt("id"));
                UserSession.setEmail(username);
                UserSession.setAmount(rs.getDouble("amount"));
                UserData.setAccNo(rs.getString("accNo"));
                return true; // Login is valid
            }
            return false; // Login is invalid
        } catch (Exception e) {
            e.printStackTrace(); // Print stack trace for debugging
            return false; // Return false in case of an exception
        }
    }

    // Displays an alert dialog with a specified title and message
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Switches to a different scene (page) in the application
    private void switchScene(Event event, String fxmlPath) {
        try {
            // Load the FXML file for the target scene
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root)); // Set the new scene
            stage.show(); // Display the stage
        } catch (IOException e) {
            e.printStackTrace(); // Print stack trace for debugging
            showAlert("Error", "Failed to load the page. Error details: " + e.getMessage()); // Show error alert
        }
    }

    // Handles the back button click event to navigate to the home page
    public void backtohome(MouseEvent event) {
        switchScene(event, "fxml/Home.fxml");
    }
}
