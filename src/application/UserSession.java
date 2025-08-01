package application;
public class UserSession {
    private static String email;
    private static Integer id;
    private static Double amount;

    public static void setEmail(String email) {
        UserSession.email = email;
    }

    public static String getEmail() {
        return email;
    }
    
    public static void setId(Integer id) {
        UserSession.id = id;
    }

    public static Integer getId() {
        return id;
    }
    
    public static void setAmount(Double amount) {
        UserSession.amount = amount;
    }

    public static Double getAmount() {
        return amount;
    }

    public static void clearSession() {
        email = null;
        id = null;
        amount = null;
    }
}
