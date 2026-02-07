import java.sql.*;
import java.util.Scanner;

public class bankingsystem {

    // ===== DATABASE DETAILS =====
    static final String URL  = "jdbc:mysql://localhost:3306/banking_db";
    static final String USER = "root";
    static final String PASS = "Ntish@2005";

    static Connection con = null;
    static Scanner sc = new Scanner(System.in);

    // ===== CONNECT TO DATABASE =====
    public static void connect() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("✅ Connected to Database");
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("❌ Database Connection Failed");
            System.exit(1); // stop program if DB fails
        }
    }

    // ===== CREATE ACCOUNT =====
    public static void createAccount() {

        if (con == null) {
            System.out.println("❌ Database not connected");
            return;
        }

        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            System.out.print("Enter Balance: ");
            double bal = sc.nextDouble();
            sc.nextLine();

            String sql = "INSERT INTO users (name, email, balance) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setDouble(3, bal);

            ps.executeUpdate();
            System.out.println("✅ Account Created Successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== CHECK BALANCE =====
    public static void checkBalance() {

        if (con == null) {
            System.out.println("❌ Database not connected");
            return;
        }

        try {
            System.out.print("Enter Account No: ");
            int acc = sc.nextInt();
            sc.nextLine();

            String sql = "SELECT balance FROM users WHERE account_no=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, acc);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("💰 Balance: " + rs.getDouble("balance"));
            } else {
                System.out.println("❌ Account Not Found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== TRANSFER MONEY =====
    public static void transfer() {

        if (con == null) {
            System.out.println("❌ Database not connected");
            return;
        }

        try {
            System.out.print("Sender Acc No: ");
            int sender = sc.nextInt();

            System.out.print("Receiver Acc No: ");
            int receiver = sc.nextInt();

            System.out.print("Amount: ");
            double amount = sc.nextDouble();
            sc.nextLine();

            con.setAutoCommit(false);

            // Check sender balance
            PreparedStatement check = con.prepareStatement(
                    "SELECT balance FROM users WHERE account_no=?");
            check.setInt(1, sender);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                throw new Exception("Sender account not found");
            }

            double bal = rs.getDouble(1);
            if (bal < amount) {
                throw new Exception("Insufficient balance");
            }

            // Withdraw
            PreparedStatement withdraw = con.prepareStatement(
                    "UPDATE users SET balance = balance - ? WHERE account_no=?");
            withdraw.setDouble(1, amount);
            withdraw.setInt(2, sender);
            withdraw.executeUpdate();

            // Deposit
            PreparedStatement deposit = con.prepareStatement(
                    "UPDATE users SET balance = balance + ? WHERE account_no=?");
            deposit.setDouble(1, amount);
            deposit.setInt(2, receiver);

            int updated = deposit.executeUpdate();
            if (updated == 0) {
                throw new Exception("Receiver account not found");
            }

            con.commit();
            System.out.println("✅ Transfer Successful!");

        } catch (Exception e) {
            try {
                con.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            System.out.println("❌ Transfer Failed: " + e.getMessage());
        }
    }

    // ===== MAIN METHOD =====
    public static void main(String[] args) {

        connect();

        while (true) {

            System.out.println("\n--- BANKING SYSTEM ---");
            System.out.println("1. Create Account");
            System.out.println("2. Check Balance");
            System.out.println("3. Transfer Money");
            System.out.println("4. Exit");

            System.out.print("Enter Choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    createAccount();
                    break;

                case 2:
                    checkBalance();
                    break;

                case 3:
                    transfer();
                    break;

                case 4:
                    System.out.println("🙏 Thank You!");
                    System.exit(0);

                default:
                    System.out.println("❌ Invalid Choice");
            }
        }
    }
}
