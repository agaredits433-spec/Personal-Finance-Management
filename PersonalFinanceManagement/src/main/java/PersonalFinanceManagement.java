import java.sql.*;
import java.util.Scanner;

public class PersonalFinanceManagement {

    static final String URL = "jdbc:mysql://localhost:3306/personal_finance";
    static final String USER = "root";
    static final String PASSWORD = "Zee@23wins";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try {
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);

            Statement st = con.createStatement();

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "type VARCHAR(20)," +
                "category VARCHAR(50)," +
                "amount DOUBLE)"
            );

            while (true) {

                System.out.println("\n===== PERSONAL FINANCE MANAGEMENT =====");
                System.out.println("1. Add Income");
                System.out.println("2. Add Expense");
                System.out.println("3. View Transactions");
                System.out.println("4. Check Balance");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 1 || choice == 2) {

                    String type = choice == 1 ? "Income" : "Expense";

                    System.out.print("Enter category: ");
                    String category = sc.nextLine();

                    System.out.print("Enter amount: ");
                    double amount = sc.nextDouble();

                    if (amount <= 0) {
                        System.out.println("Enter a valid amount.");
                        continue;
                    }

                    PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO transactions(type, category, amount) VALUES(?,?,?)"
                    );

                    ps.setString(1, type);
                    ps.setString(2, category);
                    ps.setDouble(3, amount);

                    ps.executeUpdate();

                    System.out.println(type + " added successfully!");

                } else if (choice == 3) {

                    ResultSet rs = st.executeQuery(
                        "SELECT * FROM transactions"
                    );

                    System.out.println("\nID\tTYPE\tCATEGORY\tAMOUNT");

                    while (rs.next()) {
                        System.out.println(
                            rs.getInt("id") + "\t" +
                            rs.getString("type") + "\t" +
                            rs.getString("category") + "\t" +
                            rs.getDouble("amount")
                        );
                    }

                } else if (choice == 4) {

                    ResultSet rs = st.executeQuery(
                        "SELECT " +
                        "SUM(CASE WHEN type='Income' THEN amount ELSE 0 END) AS income, " +
                        "SUM(CASE WHEN type='Expense' THEN amount ELSE 0 END) AS expense " +
                        "FROM transactions"
                    );

                    if (rs.next()) {
                        double income = rs.getDouble("income");
                        double expense = rs.getDouble("expense");

                        System.out.println("Total Income: " + income);
                        System.out.println("Total Expense: " + expense);
                        System.out.println("Available Balance: " + (income - expense));
                    }

                } else if (choice == 5) {

                    System.out.println("Thank you for using Personal Finance Management!");
                    con.close();
                    break;

                } else {
                    System.out.println("Invalid choice. Try again.");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
