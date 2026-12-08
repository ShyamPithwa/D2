import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UpdatableResultSetDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/testdb";
        String user = "root";          // Your MySQL username
        String password = "root";  // Your MySQL password

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement(
                 ResultSet.TYPE_SCROLL_INSENSITIVE,
                 ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = stmt.executeQuery("SELECT id, name, marks FROM students")) {

            // 1. Updating a row (where id = 101)
            while (rs.next()) {
                if (rs.getInt("id") == 101) {
                    rs.updateDouble("marks", 95.5);
                    rs.updateRow();
                    System.out.println("Updated marks for id 101 to 95.5");
                }
            }

            // 2. Inserting a new row
            rs.moveToInsertRow();
            rs.updateString("name", "New Student");
            rs.updateDouble("marks", 88.0);
            rs.insertRow();
            rs.moveToCurrentRow();
            System.out.println("Inserted 'New Student'");

            // 3. Deleting the 3rd row
            if (rs.absolute(3)) {
                System.out.println("Deleting 3rd row: " + rs.getString("name"));
                rs.deleteRow();
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}