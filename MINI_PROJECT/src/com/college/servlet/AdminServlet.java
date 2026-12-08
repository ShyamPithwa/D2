package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.dao.StudentDAO;
import com.college.model.Course;
import com.college.model.Registration;
import com.college.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/dashboard")
public class AdminServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            List<Course> courses = courseDAO.getAllCourses();
            List<Student> students = studentDAO.getAllStudents();
            List<Registration> allRegistrations = registrationDAO.getAllRegistrations();
            Map<String, Long> courseReport = registrationDAO.getCourseWiseRegistrationReport();

            req.setAttribute("courses", courses);
            req.setAttribute("students", students);
            req.setAttribute("allRegistrations", allRegistrations);
            req.setAttribute("courseReport", courseReport);

            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Error loading admin dashboard: " + e.getMessage());
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        try {
            if ("add".equalsIgnoreCase(action)) {
                String name = req.getParameter("name");
                String instructor = req.getParameter("instructor");
                String duration = req.getParameter("duration");
                int totalSeats = Integer.parseInt(req.getParameter("totalSeats"));

                if (name == null || name.isBlank() || instructor == null || instructor.isBlank()
                        || duration == null || duration.isBlank() || totalSeats < 1) {
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?error=Invalid+course+details.");
                    return;
                }

                Course course = new Course(0, name, instructor, duration, totalSeats, totalSeats);
                courseDAO.addCourse(course);
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard?success=Course+added+successfully!");

            } else if ("update".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                String name = req.getParameter("name");
                String instructor = req.getParameter("instructor");
                String duration = req.getParameter("duration");
                int totalSeats = Integer.parseInt(req.getParameter("totalSeats"));
                int availableSeats = Integer.parseInt(req.getParameter("availableSeats"));

                if (availableSeats < 0 || availableSeats > totalSeats) {
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?error=Available+seats+cannot+exceed+total+seats+or+be+negative.");
                    return;
                }

                Course course = new Course(id, name, instructor, duration, totalSeats, availableSeats);
                courseDAO.updateCourse(course);
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard?success=Course+updated+successfully!");

            } else if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                courseDAO.deleteCourse(id);
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard?success=Course+deleted+successfully!");
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard?error=Operation+failed:+" + e.getMessage());
        }
    }
}