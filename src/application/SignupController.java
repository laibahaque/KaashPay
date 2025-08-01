package application;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import application.Models.Users; // Importing the Users model for creating and managing user objects
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class SignupController {

    // FXML fields linked to the UI components in the signup form
    @FXML
    private TextField accNoField;
    @FXML
    private TextField accTitleField;
    @FXML
    private TextField nicField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField passwordField;
    @FXML
    private Button signupButton;

    // JDBC constants for database connection
    private static final String DB_URL = "jdbc:mysql://localhost:3306/kaashpay";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // Method to handle the signup button action
    @FXML
    private void handleSignup(ActionEvent event) {
        // Collecting input values from the signup form
        String accNo = accNoField.getText();
        String accTitle = accTitleField.getText();
        String nic = nicField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        // Validate that no field is empty
        if (accNo.isEmpty() || accTitle.isEmpty() || nic.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Validation Error", "All fields are required.");
            return;
        }

        // Validate account information and check if account is already created
        if (!isValidSignup(accNo, accTitle, nic)) {
            showAlert("Validation Error", "Account information doesn't match the records or account has already been created.");
            return;
        }

        // Check for duplicate email or phone number
        if (isDuplicateEmailOrPhone(email, phone)) {
            showAlert("Validation Error", "Email or Phone number already exists.");
            return;
        }

        // Create a new user and display success or error message
        Users newUser = createUser(accNo, phone, email, password);
        if (newUser != null) {
            showAlert("Success", "Account created successfully!");
            switchScene(event, "fxml/Login.fxml"); // Navigate to login page after successful signup
        } else {
            showAlert("Error", "Failed to create an account.");
        }
    }

    // Validate the account details using the database
    private boolean isValidSignup(String accNo, String accTitle, String nic) {
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Query to check if the account exists and hasn't been used for signup
            String query = "SELECT * FROM userdata WHERE accNo = ? AND accTitle = ? AND nic = ? AND accCreated = 0";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, accNo);
            stmt.setString(2, accTitle);
            stmt.setString(3, nic);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // If a matching record is found, return true
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check if email or phone already exists in the database
    private boolean isDuplicateEmailOrPhone(String email, String num) {
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "SELECT * FROM users WHERE email = ? OR num = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, email);
            stmt.setString(2, num);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // If a duplicate is found, return true
        } catch (Exception e) {
            e.printStackTrace();
            return true; // Default to true in case of an exception
        }
    }

    // Create a new user in the database
    private Users createUser(String accNo, String phone, String email, String password) {
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Query to retrieve user ID and amount from userdata
            String userIdQuery = "SELECT id, amount FROM userdata WHERE accNo = ?";
            PreparedStatement userIdStmt = con.prepareStatement(userIdQuery);
            userIdStmt.setString(1, accNo);
            ResultSet rs = userIdStmt.executeQuery();
            if (!rs.next()) {
                return null; // Return null if no user is found with the given accNo
            }
            int userId = rs.getInt("id");
            int amount = rs.getInt("amount");

            // Update accCreated to indicate the account has been used for signup
            String updateAccCreatedQuery = "UPDATE userdata SET accCreated = 1 WHERE id = ?";
            PreparedStatement updateStmt = con.prepareStatement(updateAccCreatedQuery);
            updateStmt.setInt(1, userId);
            updateStmt.executeUpdate();

            // Create a new Users object
            Users user = new Users(userId, accNo, phone, email, password, amount);

            // Insert the user data into the users table
            String insertQuery = "INSERT INTO users (userId, num, email, password, amount) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertStmt = con.prepareStatement(insertQuery);
            insertStmt.setInt(1, userId);
            insertStmt.setString(2, phone);
            insertStmt.setString(3, email);
            insertStmt.setString(4, password);
            insertStmt.setInt(5, amount);

            int result = insertStmt.executeUpdate();
            return result > 0 ? user : null; // Return the user if insertion was successful
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Show an alert dialog with the given title and message
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Switch to a different scene (page) in the application
    private void switchScene(Event event, String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load the page.");
        }
    }

    // Handle navigation back to the home page
    public void backtohome(MouseEvent event) {
        switchScene(event, "fxml/home.fxml");
    }
}
