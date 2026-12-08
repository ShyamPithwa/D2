import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcDataTypesDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/testdb";
        String user = "root";          // Replace with your MySQL username
        String password = "root";  // Replace with your MySQL password

        String sql = "INSERT INTO products (name, price, created_date) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "Laptop");
            pstmt.setBigDecimal(2, new BigDecimal("45999.50"));
            pstmt.setDate(3, java.sql.Date.valueOf("2026-11-25"));

            int rows = pstmt.executeUpdate();
            System.out.println("Inserted " + rows + " row(s) successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}