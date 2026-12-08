import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Savepoint;

public class TransactionDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/testdb";
        String user = "root";          // Your MySQL username
        String password = "root";  // Your MySQL password

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false); // Start manual transaction
            Savepoint sp1 = null;

            try {
                // Step 1: Debit 5000 from Account 1
                try (PreparedStatement pstmt1 = conn.prepareStatement(
                        "UPDATE accounts SET balance = balance - 5000 WHERE id = 1")) {
                    pstmt1.executeUpdate();
                    System.out.println("Debited 5000 from Account 1");
                }

                // Create a savepoint right after the debit
                sp1 = conn.setSavepoint("AfterDebit");

                // Step 2: Credit 5000 to Account 2
                try (PreparedStatement pstmt2 = conn.prepareStatement(
                        "UPDATE accounts SET balance = balance + 5000 WHERE id = 2")) {
                    pstmt2.executeUpdate();
                    System.out.println("Credited 5000 to Account 2");
                }

                conn.commit(); // Commit both changes permanently
                System.out.println("Transaction committed successfully.");

            } catch (SQLException e) {
                if (sp1 != null) {
                    conn.rollback(sp1); // Partial rollback to savepoint
                    conn.commit();
                    System.out.println("Rolled back to savepoint AfterDebit.");
                } else {
                    conn.rollback(); // Full rollback
                    System.out.println("Full transaction rolled back.");
                }
                e.printStackTrace();
            } finally {
                conn.setAutoCommit(true); // Restore default mode
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}