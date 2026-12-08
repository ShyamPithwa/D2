import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class JdbcExecutionDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/testdb";
        String user = "root";          // Your MySQL username
        String password = "root";  // Your MySQL password

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            // 1. executeUpdate(): INSERT data
            String insertSql = "INSERT INTO students (name, marks) VALUES (?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, "Rahul");
                insertStmt.setDouble(2, 89.5);
                int rows = insertStmt.executeUpdate();
                System.out.println("executeUpdate() -> " + rows + " row(s) affected");
            }

            // 2. executeQuery(): SELECT data
            String selectSql = "SELECT id, name, marks FROM students WHERE marks > ?";
            try (PreparedStatement queryStmt = conn.prepareStatement(selectSql)) {
                queryStmt.setDouble(1, 50.0);
                try (ResultSet rs = queryStmt.executeQuery()) {
                    System.out.println("\nexecuteQuery() results:");
                    while (rs.next()) {
                        System.out.println(
                            rs.getInt("id") + " | " +
                            rs.getString("name") + " | " +
                            rs.getDouble("marks")
                        );
                    }
                }
            }

            // 3. execute(): Generic SQL execution
            try (Statement stmt = conn.createStatement()) {
                boolean isResultSet = stmt.execute("SELECT * FROM students");
                System.out.println("\nexecute() returned ResultSet? " + isResultSet);
                if (isResultSet) {
                    try (ResultSet rs = stmt.getResultSet()) {
                        while (rs.next()) {
                            System.out.println("Generic fetch -> " + rs.getString("name"));
                        }
                    }
                } else {
                    int count = stmt.getUpdateCount();
                    System.out.println("Generic update count -> " + count);
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}