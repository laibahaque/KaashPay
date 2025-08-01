package application;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import application.Models.Transactions;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class SendMoneyController {

    // FXML fields for the UI components
    @FXML
    private TextField amountField;    // TextField for entering the amount to send
    @FXML
    private TextField accTitleField;  // TextField for entering the account title of the receiver
    @FXML
    private TextField accNoField;     // TextField for entering the receiver's account number
    @FXML
    private TextField purposeField;   // TextField for entering the purpose of the transaction

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/kaashpay";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    /**
     * Show an alert dialog with the given title and content.
     */
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Handle the send money operation when the send money button is clicked.
     */
    public void handleSendMoney(MouseEvent event) {
        // Retrieve user inputs from the FXML fields
        String accNo = accNoField.getText();
        String accTitle = accTitleField.getText();
        String amountStr = amountField.getText();
        String purpose = purposeField.getText();

        // Validation checks
        if (accNo.isEmpty() || accTitle.isEmpty() || amountStr.isEmpty() || purpose.isEmpty()) {
            showAlert("Validation Error", "All fields are required.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showAlert("Validation Error", "Amount must be greater than zero.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Invalid amount format.");
            return;
        }

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Get receiver's user ID based on account number and title
            int receiverUserId = getReceiverUserId(con, accNo, accTitle);
            int loggedInUserId = UserSession.getId(); // Assuming there's a UserSession class that stores logged-in user's ID

            // Check if the receiver account exists
            if (receiverUserId == -1) {
                showAlert("Error", "The provided account number or title does not exist.");
                return;
            }

            // Check if the receiver is the same as the sender
            if (receiverUserId == loggedInUserId) {
                showAlert("Validation Error", "You cannot send money to yourself.");
                return;
            }

            // Check if the sender has sufficient balance
            double senderBalance = UserSession.getAmount(); // Assuming there's a method to get the logged-in user's balance
            if (senderBalance < amount) {
                showAlert("Error", "Insufficient balance.");
                return;
            }

            // Deduct and add balance in the database
            updateBalance(con, -amount, loggedInUserId);
            updateBalance(con, amount, receiverUserId);

            // Create and save transaction
            Transactions transaction = new Transactions(loggedInUserId, receiverUserId, accNo, accTitle, purpose, amount);
            insertTransaction(con, transaction);

            showAlert("Success", "Amount successfully sent!");
            UserSession.setAmount(senderBalance - amount); // Update sender's balance
            switchScene(event, "fxml/Dashboard.fxml"); // Switch to the dashboard scene
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred while processing the transaction.");
        }
    }

    /**
     * Retrieve the receiver's user ID based on account number and title from the database.
     */
    private int getReceiverUserId(Connection con, String accNo, String accTitle) throws Exception {
        String query = "SELECT u.id FROM userdata ud JOIN users u ON ud.id = u.userid WHERE ud.accNo = ? AND ud.accTitle = ?";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, accNo);
            stmt.setString(2, accTitle);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        }
        return -1;
    }

    /**
     * Update the balance in the database for a specified user ID.
     */
    private void updateBalance(Connection con, double amountChange, int userId) throws Exception {
        String query = "UPDATE users SET amount = amount + ? WHERE id = ?";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setDouble(1, amountChange);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    /**
     * Insert a new transaction record into the database.
     */
    private void insertTransaction(Connection con, Transactions transaction) throws Exception {
        String query = "INSERT INTO transactions (accId, to_accId, accNo, accTitle, purpose, amount) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, transaction.getAccId());
            stmt.setInt(2, transaction.getToAccId());
            stmt.setString(3, transaction.getAccNo());
            stmt.setString(4, transaction.getAccTitle());
            stmt.setString(5, transaction.getPurpose());
            stmt.setDouble(6, transaction.getAmount());
            stmt.executeUpdate();
        }
    }

    /**
     * Switch to a different scene (FXML file) when the send money operation is successful.
     */
    private void switchScene(Event event, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void backtohome(MouseEvent event) {
        switchScene(event, "fxml/Dashboard.fxml");
    }
}