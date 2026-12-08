import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class BatchAndDaoDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/testdb";
        String user = "root";          // Your MySQL username
        String password = "root";  // Your MySQL password

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            // Part A: Batch Processing
            String sql = "INSERT INTO students (name, email, age) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, "Alice");
                pstmt.setString(2, "alice@mail.com");
                pstmt.setInt(3, 20);
                pstmt.addBatch();

                pstmt.setString(1, "Bob");
                pstmt.setString(2, "bob@mail.com");
                pstmt.setInt(3, 22);
                pstmt.addBatch();

                pstmt.setString(1, "Charlie");
                pstmt.setString(2, "charlie@mail.com");
                pstmt.setInt(3, 21);
                pstmt.addBatch();

                int[] results = pstmt.executeBatch();
                System.out.println("Batch inserted " + results.length + " records.");
            }

            // Part B: DAO Pattern Usage
            StudentDAO dao = new StudentDAO(conn);
            dao.addStudent(new Student("David", "david@mail.com", 23, "Java", 92.5));

            List<Student> students = dao.getAllStudents();
            System.out.println("\nAll Students via DAO:");
            for (Student st : students) {
                System.out.println(st.getId() + " | " + st.getName() + " | " + st.getEmail() + " | " + st.getCourse());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}