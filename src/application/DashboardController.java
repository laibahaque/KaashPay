package application;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import application.Models.UserData;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class DashboardController {

    @FXML
    private Label balanceField;

    @FXML
    private Text transactionField1;
    @FXML
    private Text transactionField2;
    @FXML
    private Text transactionField3;
    @FXML
    private Text transactionField4;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/kaashpay";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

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

    public void initialize() {
        fetchAndDisplayBalance();
        fetchAndDisplayTransactions();
    }

    private void fetchAndDisplayTransactions() {
        String loggedInEmail = UserSession.getEmail();
        int loggedInId = UserSession.getId();

        String query = """
            SELECT senderUd.accNo AS senderAccNo, senderUd.accTitle AS senderAccTitle, 
                   t.accId, t.to_accId, t.accNo, t.accTitle, t.amount, t.purpose
            FROM transactions t
            INNER JOIN users sender ON t.accId = sender.id
            INNER JOIN userdata senderUd ON sender.userId = senderUd.id
            WHERE t.accId IN (SELECT id FROM users WHERE email = ?)
            OR t.to_accId IN (SELECT id FROM users WHERE email = ?)
            ORDER BY t.id DESC
            LIMIT 4;
            """;

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, loggedInEmail);
            preparedStatement.setString(2, loggedInEmail);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                String[] transactions = new String[4];
                int count = 0;

                while (resultSet.next() && count < 4) {
                    int accId = resultSet.getInt("accId");
                    int toAccId = resultSet.getInt("to_accId");
                    String accNo = resultSet.getString("accNo");
                    String accTitle = resultSet.getString("accTitle");
                    double amount = resultSet.getDouble("amount");

                    String senderAccNo = resultSet.getString("senderAccNo");
                    String senderAccTitle = resultSet.getString("senderAccTitle");

                    if (loggedInId == accId) {
                        transactions[count] = String.format("You sent Rs. %.2f to %s (%s)", amount, accTitle, accNo);
                    } else if (loggedInId == toAccId) {
                        transactions[count] = String.format("Received Rs. %.2f from %s (%s)", amount, senderAccTitle, senderAccNo);
                    }
                    count++;
                }
                // If no transactions are found, clear the transaction fields with a message
                if (count == 0) {
                    clearTransactionFields("No transaction history.");
                } else {
                    updateTransactionFields(transactions); // Update the transaction fields with the fetched transactions
                }
                // Update transaction fields with retrieved transactions
//                updateTransactionFields(transactions);
            }
        } catch (Exception e) {
            e.printStackTrace();
            clearTransactionFields("Error fetching transactions.");
        }
    }

    private void updateTransactionFields(String[] transactions) {
        Text[] fields = {transactionField1, transactionField2, transactionField3, transactionField4};
        for (int i = 0; i < fields.length; i++) {
            if (i < transactions.length && transactions[i] != null) {
                fields[i].setText(transactions[i]);
            } else {
                fields[i].setText("");
            }
        }
    }

    private void clearTransactionFields(String message) {
        transactionField1.setText(message);
        transactionField2.setText("");
        transactionField3.setText("");
        transactionField4.setText("");
    }

    private void fetchAndDisplayBalance() {
        String loggedInEmail = UserSession.getEmail();

        if (loggedInEmail == null || loggedInEmail.isEmpty()) {
            balanceField.setText("No email found.");
            return;
        }

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "SELECT amount FROM users WHERE email = ?";

            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, loggedInEmail);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        double amount = resultSet.getDouble("amount");
                        balanceField.setText(String.format("Rs. %.2f", amount));
                    } else {
                        balanceField.setText("No balance found.");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            balanceField.setText("Error fetching balance.");
        }
    }

    public void transferClick(MouseEvent event) {
        switchScene(event, "fxml/SendMoney.fxml");
    }

    public void backToHome(ActionEvent event) {
        switchScene(event, "fxml/Home.fxml");
    }
}


