import java.sql.*;
import java.util.Scanner;

public class BankSystem {

    static Connection conn;

    public static void main(String[] args) {
        try {
            // Connect to SQLite database
            conn = DriverManager.getConnection("jdbc:sqlite:bank.db");

            // Create table if not exists
            createTable();

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.println("\n===== BANK MENU =====");
                System.out.println("1. Create Account");
                System.out.println("2. View Account");
                System.out.println("3. Deposit");
                System.out.println("4. Withdraw");
                System.out.println("5. Exit");
                System.out.print("Enter choice: ");

                int choice = sc.nextInt();

                switch (choice) {
                    case 1 -> createAccount(sc);
                    case 2 -> viewAccount(sc);
                    case 3 -> deposit(sc);
                    case 4 -> withdraw(sc);
                    case 5 -> {
                        System.out.println("Thank you!");
                        return;
                    }
                    default -> System.out.println("Invalid choice");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Create table
    static void createTable() throws Exception {
        String sql = "CREATE TABLE IF NOT EXISTS accounts (" +
                     "acc_no INTEGER PRIMARY KEY AUTOINCREMENT," +
                     "name TEXT NOT NULL," +
                     "balance REAL NOT NULL)";
        Statement st = conn.createStatement();
        st.execute(sql);
    }

    // Create account
    static void createAccount(Scanner sc) throws Exception {
        System.out.print("Enter name: ");
        String name = sc.next();

        System.out.print("Enter initial deposit: ");
        double balance = sc.nextDouble();

        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO accounts(name, balance) VALUES(?, ?)"
        );
        ps.setString(1, name);
        ps.setDouble(2, balance);
        ps.executeUpdate();

        System.out.println("Account created successfully!");
    }

    // View account
    static void viewAccount(Scanner sc) throws Exception {
        System.out.print("Enter account number: ");
        int acc = sc.nextInt();

        PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM accounts WHERE acc_no=?"
        );
        ps.setInt(1, acc);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("Account No: " + rs.getInt("acc_no"));
            System.out.println("Name: " + rs.getString("name"));
            System.out.println("Balance: " + rs.getDouble("balance"));
        } else {
            System.out.println("Account not found!");
        }
    }

    // Deposit money
    static void deposit(Scanner sc) throws Exception {
        System.out.print("Enter account number: ");
        int acc = sc.nextInt();

        System.out.print("Enter amount: ");
        double amt = sc.nextDouble();

        PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = balance + ? WHERE acc_no=?"
        );
        ps.setDouble(1, amt);
        ps.setInt(2, acc);

        int rows = ps.executeUpdate();

        if (rows > 0)
            System.out.println("Deposit successful!");
        else
            System.out.println("Account not found!");
    }

    // Withdraw money
    static void withdraw(Scanner sc) throws Exception {
        System.out.print("Enter account number: ");
        int acc = sc.nextInt();

        System.out.print("Enter amount: ");
        double amt = sc.nextDouble();

        PreparedStatement check = conn.prepareStatement(
                "SELECT balance FROM accounts WHERE acc_no=?"
        );
        check.setInt(1, acc);

        ResultSet rs = check.executeQuery();

        if (rs.next()) {
            double bal = rs.getDouble("balance");

            if (bal >= amt) {
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE accounts SET balance = balance - ? WHERE acc_no=?"
                );
                ps.setDouble(1, amt);
                ps.setInt(2, acc);
                ps.executeUpdate();

                System.out.println("Withdrawal successful!");
            } else {
                System.out.println("Insufficient balance!");
            }
        } else {
            System.out.println("Account not found!");
        }
    }
}
