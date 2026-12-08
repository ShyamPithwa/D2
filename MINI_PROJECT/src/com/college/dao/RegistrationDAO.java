package com.college.dao;

import com.college.model.Registration;
import com.college.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class RegistrationDAO {

    /**
     * Atomically checks duplicate registration, locks the course row, verifies available seats,
     * decrements available_seats, and inserts the registration record inside a single transaction.
     */
    public String registerCourseTransactional(int studentId, int courseId) throws SQLException {
        String checkDuplicateSql = "SELECT id FROM registrations WHERE student_id = ? AND course_id = ?";
        String lockCourseSql = "SELECT available_seats FROM courses WHERE id = ? FOR UPDATE";
        String decrementSeatsSql = "UPDATE courses SET available_seats = available_seats - 1 WHERE id = ? AND available_seats > 0";
        String insertRegSql = "INSERT INTO registrations (student_id, course_id) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Prevent duplicate registration
            try (PreparedStatement checkPs = conn.prepareStatement(checkDuplicateSql)) {
                checkPs.setInt(1, studentId);
                checkPs.setInt(2, courseId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        return "ALREADY_REGISTERED";
                    }
                }
            }

            // 2. Lock course row and verify seat availability
            int availableSeats = 0;
            try (PreparedStatement lockPs = conn.prepareStatement(lockCourseSql)) {
                lockPs.setInt(1, courseId);
                try (ResultSet rs = lockPs.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return "COURSE_NOT_FOUND";
                    }
                    availableSeats = rs.getInt("available_seats");
                }
            }

            if (availableSeats <= 0) {
                conn.rollback();
                return "NO_SEATS";
            }

            // 3. Decrement available seats
            try (PreparedStatement updatePs = conn.prepareStatement(decrementSeatsSql)) {
                updatePs.setInt(1, courseId);
                if (updatePs.executeUpdate() == 0) {
                    conn.rollback();
                    return "NO_SEATS";
                }
            }

            // 4. Insert registration record
            try (PreparedStatement insertPs = conn.prepareStatement(insertRegSql)) {
                insertPs.setInt(1, studentId);
                insertPs.setInt(2, courseId);
                insertPs.executeUpdate();
            }

            conn.commit(); // Commit Transaction
            return "SUCCESS";

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<Registration> getRegistrationsByStudent(int studentId) throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.id, r.student_id, r.course_id, r.registration_date, " +
                     "c.name AS course_name, c.instructor, c.duration " +
                     "FROM registrations r " +
                     "JOIN courses c ON r.course_id = c.id " +
                     "WHERE r.student_id = ? " +
                     "ORDER BY r.registration_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Registration reg = new Registration();
                    reg.setId(rs.getInt("id"));
                    reg.setStudentId(rs.getInt("student_id"));
                    reg.setCourseId(rs.getInt("course_id"));
                    reg.setRegistrationDate(rs.getTimestamp("registration_date"));
                    reg.setCourseName(rs.getString("course_name"));
                    reg.setInstructor(rs.getString("instructor"));
                    reg.setDuration(rs.getString("duration"));
                    list.add(reg);
                }
            }
        }
        return list;
    }

    public Set<Integer> getRegisteredCourseIds(int studentId) throws SQLException {
        return getRegistrationsByStudent(studentId).stream()
                .map(Registration::getCourseId)
                .collect(Collectors.toSet());
    }

    public List<Registration> getAllRegistrations() throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.id, r.student_id, r.course_id, r.registration_date, " +
                     "s.name AS student_name, s.email AS student_email, " +
                     "c.name AS course_name, c.instructor, c.duration " +
                     "FROM registrations r " +
                     "JOIN students s ON r.student_id = s.id " +
                     "JOIN courses c ON r.course_id = c.id " +
                     "ORDER BY c.name ASC, r.registration_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Registration reg = new Registration();
                reg.setId(rs.getInt("id"));
                reg.setStudentId(rs.getInt("student_id"));
                reg.setCourseId(rs.getInt("course_id"));
                reg.setRegistrationDate(rs.getTimestamp("registration_date"));
                reg.setStudentName(rs.getString("student_name"));
                reg.setStudentEmail(rs.getString("student_email"));
                reg.setCourseName(rs.getString("course_name"));
                reg.setInstructor(rs.getString("instructor"));
                reg.setDuration(rs.getString("duration"));
                list.add(reg);
            }
        }
        return list;
    }

    /**
     * Generates a course-wise registration count report using Collections + Stream API.
     */
    public Map<String, Long> getCourseWiseRegistrationReport() throws SQLException {
        List<Registration> allRegistrations = getAllRegistrations();
        return allRegistrations.stream()
                .collect(Collectors.groupingBy(
                        Registration::getCourseName,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }
}