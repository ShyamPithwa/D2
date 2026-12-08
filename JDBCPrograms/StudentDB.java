/*javac -cp ".;lib/*" DBConnection.java StudentDB.java
java -cp ".;lib/*" StudentDB */

import java.sql.*;
import java.util.Scanner;

public class StudentDB {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Student Management System ===");
            System.out.println("1. Add New Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student by ID or Name");
            System.out.println("4. Update Student Details");
            System.out.println("5. Delete Student");
            System.out.println("6. Display Table Metadata");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number from 1 to 7.");
                continue;
            }

            switch (choice) {
                case 1: addStudent(); break;
                case 2: viewAllStudents(); break;
                case 3: searchStudent(); break;
                case 4: updateStudent(); break;
                case 5: deleteStudent(); break;
                case 6: displayMetadata(); break;
                case 7:
                    System.out.println("Exiting Student Management System. Goodbye!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please select 1–7.");
            }
        }
    }

    // 1. Add New Student
    private static void addStudent() {
        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Error: Name cannot be empty.");
            return;
        }

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        if (!email.contains("@") || !email.contains(".")) {
            System.out.println("Error: Invalid email format.");
            return;
        }

        int age;
        try {
            System.out.print("Enter Age: ");
            age = Integer.parseInt(sc.nextLine().trim());
            if (age <= 0) {
                System.out.println("Error: Age must be greater than 0.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Age must be a valid integer.");
            return;
        }

        System.out.print("Enter Course: ");
        String course = sc.nextLine().trim();

        double marks;
        try {
            System.out.print("Enter Marks: ");
            marks = Double.parseDouble(sc.nextLine().trim());
            if (marks < 0 || marks > 100) {
                System.out.println("Error: Marks must be between 0 and 100.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Marks must be a valid number.");
            return;
        }

        String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Success: Student added successfully!");
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 2. View All Students (with dynamic column headers via ResultSetMetaData)
    private static void viewAllStudents() {
        String sql = "SELECT * FROM students";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            printFormattedResultSet(rs);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 3. Search Student by ID or Name
    private static void searchStudent() {
        System.out.print("Search by (1) ID or (2) Name? Enter 1 or 2: ");
        String option = sc.nextLine().trim();

        if (option.equals("1")) {
            int id;
            try {
                System.out.print("Enter Student ID: ");
                id = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid ID format.");
                return;
            }

            String sql = "SELECT * FROM students WHERE id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    printFormattedResultSet(rs);
                }
            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }

        } else if (option.equals("2")) {
            System.out.print("Enter Name (or partial name): ");
            String name = sc.nextLine().trim();

            String sql = "SELECT * FROM students WHERE name LIKE ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, "%" + name + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    printFormattedResultSet(rs);
                }
            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }
        } else {
            System.out.println("Invalid search option.");
        }
    }

    // 4. Update Student Details (Course & Marks)
    private static void updateStudent() {
        int id;
        try {
            System.out.print("Enter Student ID to update: ");
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid ID format.");
            return;
        }

        System.out.print("Enter New Course: ");
        String course = sc.nextLine().trim();

        double marks;
        try {
            System.out.print("Enter New Marks: ");
            marks = Double.parseDouble(sc.nextLine().trim());
            if (marks < 0 || marks > 100) {
                System.out.println("Error: Marks must be between 0 and 100.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid marks format.");
            return;
        }

        String sql = "UPDATE students SET course = ?, marks = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, course);
            ps.setDouble(2, marks);
            ps.setInt(3, id);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Success: Student ID " + id + " updated!");
            } else {
                System.out.println("Notice: No student found with ID " + id + ".");
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 5. Delete Student
    private static void deleteStudent() {
        int id;
        try {
            System.out.print("Enter Student ID to delete: ");
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid ID format.");
            return;
        }

        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Success: Student ID " + id + " deleted!");
            } else {
                System.out.println("Notice: No student found with ID " + id + ".");
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 6. Display Table Metadata
    private static void displayMetadata() {
        String sql = "SELECT * FROM students LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            System.out.println("\n--- Table Metadata (students) ---");
            System.out.println("Total Columns: " + colCount);
            System.out.printf("%-5s %-15s %-15s%n", "No.", "Column Name", "SQL Type");
            System.out.println("-------------------------------------");
            for (int i = 1; i <= colCount; i++) {
                System.out.printf("%-5d %-15s %-15s%n",
                        i, meta.getColumnName(i), meta.getColumnTypeName(i));
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // Helper: Tabular Display with Dynamic Column Headers
    private static void printFormattedResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int colCount = meta.getColumnCount();

        System.out.println("\n---------------------------------------------------------------------------------------");
        for (int i = 1; i <= colCount; i++) {
            System.out.printf("%-18s", meta.getColumnName(i).toUpperCase());
        }
        System.out.println("\n---------------------------------------------------------------------------------------");

        boolean hasRows = false;
        while (rs.next()) {
            hasRows = true;
            for (int i = 1; i <= colCount; i++) {
                System.out.printf("%-18s", rs.getString(i));
            }
            System.out.println();
        }

        if (!hasRows) {
            System.out.println("No student records found.");
        }
        System.out.println("---------------------------------------------------------------------------------------");
    }
}