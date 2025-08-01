package application.Models;

public class UserData {
	private static String accNo;

    public static void setAccNo(String accNo) {
    	UserData.accNo = accNo;
    }

    public static String getAccNo() {
        return accNo;
    }
}
