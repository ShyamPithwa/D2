package com.college.dao;

import com.college.model.Course;
import com.college.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CourseDAO {

    public List<Course> getAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT id, name, instructor, duration, total_seats, available_seats FROM courses";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                courses.add(mapRowToCourse(rs));
            }
        }
        return courses;
    }

    /**
     * Uses Java Stream API for filtering and Comparator for sorting.
     */
    public List<Course> getFilteredAndSortedCourses(String search, String durationFilter, boolean onlyAvailable, String sortBy) throws SQLException {
        List<Course> allCourses = getAllCourses();

        Comparator<Course> comparator;
        if ("seats".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparingInt(Course::getAvailableSeats).reversed();
        } else if ("duration".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(Course::getDuration, String.CASE_INSENSITIVE_ORDER);
        } else {
            comparator = Comparator.comparing(Course::getName, String.CASE_INSENSITIVE_ORDER);
        }

        return allCourses.stream()
                .filter(c -> !onlyAvailable || c.getAvailableSeats() > 0)
                .filter(c -> durationFilter == null || durationFilter.isBlank()
                        || c.getDuration().equalsIgnoreCase(durationFilter.trim()))
                .filter(c -> search == null || search.isBlank()
                        || c.getName().toLowerCase().contains(search.trim().toLowerCase())
                        || c.getInstructor().toLowerCase().contains(search.trim().toLowerCase()))
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    public Course getCourseById(int id) throws SQLException {
        String sql = "SELECT id, name, instructor, duration, total_seats, available_seats FROM courses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCourse(rs);
                }
            }
        }
        return null;
    }

    public boolean addCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (name, instructor, duration, total_seats, available_seats) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getName().trim());
            ps.setString(2, course.getInstructor().trim());
            ps.setString(3, course.getDuration().trim());
            ps.setInt(4, course.getTotalSeats());
            ps.setInt(5, course.getTotalSeats()); // Initially all seats are available

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateCourse(Course course) throws SQLException {
        String sql = "UPDATE courses SET name = ?, instructor = ?, duration = ?, total_seats = ?, available_seats = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getName().trim());
            ps.setString(2, course.getInstructor().trim());
            ps.setString(3, course.getDuration().trim());
            ps.setInt(4, course.getTotalSeats());
            ps.setInt(5, course.getAvailableSeats());
            ps.setInt(6, course.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteCourse(int courseId) throws SQLException {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    private Course mapRowToCourse(ResultSet rs) throws SQLException {
        return new Course(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("instructor"),
                rs.getString("duration"),
                rs.getInt("total_seats"),
                rs.getInt("available_seats")
        );
    }
}