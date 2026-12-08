package com.college.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = System.getenv().getOrDefault(
            "COLLEGE_DB_URL",
            "jdbc:mysql://localhost:3306/college_registration?useSSL=false&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("COLLEGE_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("COLLEGE_DB_PASSWORD", "root");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found in WEB-INF/lib", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
