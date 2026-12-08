import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Statement;

public class ExceptionWarningDemo {
    public static void main(String[] args) {
        // jdbcCompliantTruncation=false allows MySQL to issue a SQLWarning instead of throwing an error on truncation
        String url = "jdbc:mysql://localhost:3306/testdb?jdbcCompliantTruncation=false";
        String user = "root";          // Your MySQL username
        String password = "root";  // Your MySQL password

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            // 1. Trigger a SQLWarning (inserting a string longer than VARCHAR(100) into products.name)
            String longName = "A".repeat(150);
            stmt.executeUpdate("INSERT INTO products (name) VALUES ('" + longName + "')");

            SQLWarning warning = stmt.getWarnings();
            while (warning != null) {
                System.out.println("Warning: " + warning.getMessage());
                warning = warning.getNextWarning();
            }
            stmt.clearWarnings();

            // 2. Intentionally trigger a SQLException (querying a non-existent table)
            stmt.executeQuery("SELECT * FROM table_that_does_not_exist");

        } catch (SQLException e) {
            System.out.println("\n--- Caught SQLException ---");
            while (e != null) {
                System.out.println("Error Code: " + e.getErrorCode());
                System.out.println("SQL State: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                e = e.getNextException();
            }
        }
    }
}