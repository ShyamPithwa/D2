package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.model.Course;
import com.college.model.Registration;
import com.college.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

@WebServlet(urlPatterns = {"/courses", "/mycourses"})
public class CourseServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        Student student = (Student) session.getAttribute("user");
        String servletPath = req.getServletPath();
        String action = req.getParameter("action");

        try {
            // AJAX endpoint: live seat availability check
            if ("checkSeats".equalsIgnoreCase(action)) {
                int courseId = Integer.parseInt(req.getParameter("courseId"));
                Course course = courseDAO.getCourseById(courseId);
                resp.setContentType("application/json");
                resp.setCharacterEncoding("UTF-8");
                try (PrintWriter out = resp.getWriter()) {
                    if (course != null) {
                        out.print("{\"availableSeats\":" + course.getAvailableSeats() + ",\"totalSeats\":" + course.getTotalSeats() + "}");
                    } else {
                        out.print("{\"error\":\"Course not found\"}");
                    }
                }
                return;
            }

            // Route 1: My Registered Courses
            if ("/mycourses".equals(servletPath)) {
                List<Registration> myCourses = registrationDAO.getRegistrationsByStudent(student.getId());
                req.setAttribute("myCourses", myCourses);
                req.getRequestDispatcher("mycourses.jsp").forward(req, resp);
                return;
            }

            // Route 2: Available Courses (Stream filtering + Comparator sorting)
            String search = req.getParameter("search");
            String duration = req.getParameter("duration");
            boolean onlyAvailable = "true".equalsIgnoreCase(req.getParameter("onlyAvailable"));
            String sortBy = req.getParameter("sortBy");

            List<Course> courses = courseDAO.getFilteredAndSortedCourses(search, duration, onlyAvailable, sortBy);
            Set<Integer> registeredCourseIds = registrationDAO.getRegisteredCourseIds(student.getId());

            req.setAttribute("courses", courses);
            req.setAttribute("registeredCourseIds", registeredCourseIds);
            req.getRequestDispatcher("courses.jsp").forward(req, resp);

        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            req.setAttribute("error", "Error loading course data: " + e.getMessage());
            req.getRequestDispatcher("courses.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        Student student = (Student) session.getAttribute("user");
        String action = req.getParameter("action");

        if ("enroll".equalsIgnoreCase(action)) {
            try {
                int courseId = Integer.parseInt(req.getParameter("courseId"));
                String status = registrationDAO.registerCourseTransactional(student.getId(), courseId);

                switch (status) {
                    case "SUCCESS":
                        resp.sendRedirect(req.getContextPath() + "/courses?success=Successfully+registered+for+the+course!");
                        break;
                    case "ALREADY_REGISTERED":
                        resp.sendRedirect(req.getContextPath() + "/courses?error=You+are+already+registered+for+this+course.");
                        break;
                    case "NO_SEATS":
                        resp.sendRedirect(req.getContextPath() + "/courses?error=Registration+failed:+No+seats+available.");
                        break;
                    default:
                        resp.sendRedirect(req.getContextPath() + "/courses?error=Course+not+found.");
                }
            } catch (SQLException | NumberFormatException e) {
                e.printStackTrace();
                resp.sendRedirect(req.getContextPath() + "/courses?error=Transaction+error:+" + e.getMessage());
            }
        }
    }
}