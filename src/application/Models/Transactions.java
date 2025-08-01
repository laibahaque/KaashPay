package application.Models;

public class Transactions {
    // Private fields representing transaction details
    private int accId;       // Sender user ID
    private int toAccId;     // Receiver user ID
    private String accNo;    // Receiver account number
    private String accTitle; // Receiver account title
    private String purpose;  // Purpose of transaction
    private double amount;   // Amount transferred

    // Constructor to initialize all fields of the transaction
    public Transactions(int accId, int toAccId, String accNo, String accTitle, String purpose, double amount) {
        this.accId = accId;
        this.toAccId = toAccId;
        this.accNo = accNo;
        this.accTitle = accTitle;
        this.purpose = purpose;
        this.amount = amount;
    }

    // Getter for accId
    public int getAccId() { return accId; }

    // Getter for toAccId
    public int getToAccId() { return toAccId; }

    // Getter for accNo
    public String getAccNo() { return accNo; }

    // Getter for accTitle
    public String getAccTitle() { return accTitle; }

    // Getter for purpose
    public String getPurpose() { return purpose; }

    // Getter for amount
    public double getAmount() { return amount; }
}

/**
 * Why We Make This Model:
 *
 * 1. **Encapsulation**:
 * - The `Transactions` class encapsulates transaction details, allowing each piece of information to be stored and managed independently.
 * - Encapsulation ensures that the internal state of a transaction is hidden from outside access and can be accessed only via getter methods. This encapsulation provides a clear and controlled interface for interacting with transaction data.
 *
 * 2. **Data Storage**:
 * - The model serves as a data structure that can be easily stored in the database and retrieved as needed.
 * - It represents a row in the `transactions` table in the database, allowing easy storage and retrieval of transaction records without needing to handle raw database operations directly in the controller class.
 *
 * 3. **Code Reusability**:
 * - The `Transactions` class can be reused across different parts of the application where transaction-related operations are required.
 * - This reusability reduces the redundancy in code and simplifies the maintenance of the application.
 *
 * 4. **Data Transfer**:
 * - It provides a convenient way to transfer transaction data between different layers of the application (e.g., from the controller to the database).
 * - The `Transactions` object can be passed around in the application to avoid multiple parameter lists and to encapsulate all necessary transaction information in a single object.
 */
