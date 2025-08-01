package application.Models;

public class Users {
    // Private fields representing user details
    private int id;           // User ID
    private String accNo;     // Account number
    private String num;       // Phone number
    private String email;     // Email address
    private String password;  // Password for user authentication
    private double amount;    // User's current balance or amount in their account

    // Constructor to initialize all fields of the user
    public Users(int id, String accNo, String num, String email, String password, double amount) {
        this.id = id;
        this.accNo = accNo;
        this.num = num;
        this.email = email;
        this.password = password;
        this.amount = amount;
    }

    // Getter for id
    public int getId() {
        return id;
    }

    // Setter for id
    public void setId(int id) {
        this.id = id;
    }

    // Getter for accNo
    public String getAccNo() {
        return accNo;
    }

    // Setter for accNo
    public void setAccNo(String accNo) {
        this.accNo = accNo;
    }

    // Getter for num
    public String getNum() {
        return num;
    }

    // Setter for num
    public void setNum(String num) {
        this.num = num;
    }

    // Getter for email
    public String getEmail() {
        return email;
    }

    // Setter for email
    public void setEmail(String email) {
        this.email = email;
    }

    // Getter for password
    public String getPassword() {
        return password;
    }

    // Setter for password
    public void setPassword(String password) {
        this.password = password;
    }

    // Getter for amount
    public double getAmount() {
        return amount;
    }

    // Setter for amount
    public void setAmount(double amount) {
        this.amount = amount;
    }
}

/**
 * Why We Make This Model and Its Conceptual Purpose:
 *
 * 1. **Encapsulation**:
 * - The `Users` class encapsulates all necessary user information, making it easier to manage and control access to user data within the application.
 * - It provides a clear and controlled interface to access and modify user details such as account number, email, password, and balance. Encapsulation ensures that the internal state of a user object is hidden and protected from outside interference.
 *
 * 2. **Data Representation**:
 * - This model serves as a data structure that holds all relevant information about a user.
 * - It allows the application to store user data in a structured way, making it easy to persist, retrieve, and manage user records in a database.
 *
 * 3. **Data Storage**:
 * - The `Users` class represents a database row (table) where each instance corresponds to a user’s record.
 * - It simplifies database operations such as inserting, updating, and querying user data without dealing directly with raw SQL commands.
 *
 * 4. **User Management**:
 * - The class provides methods to access and update user details (e.g., password, account balance) via getter and setter methods.
 * - This functionality is essential for managing user sessions, verifying credentials during login, and adjusting the user's balance after transactions.
 */
