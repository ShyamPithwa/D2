package com.college.filter;

import com.college.model.Student;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {"/courses", "/mycourses", "/courses.jsp", "/mycourses.jsp", "/admin/*"})
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        Student loggedInUser = (session != null) ? (Student) session.getAttribute("user") : null;

        // 1. Check if user is logged in
        if (loggedInUser == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?error=Please+log+in+first");
            return;
        }

        // 2. Role-based access check for /admin/* routes
        String uri = req.getRequestURI();
        if (uri.startsWith(req.getContextPath() + "/admin/") && !"ADMIN".equalsIgnoreCase(loggedInUser.getRole())) {
            res.sendRedirect(req.getContextPath() + "/courses?error=Access+denied.+Admin+privileges+required.");
            return;
        }

        chain.doFilter(request, response);
    }
}