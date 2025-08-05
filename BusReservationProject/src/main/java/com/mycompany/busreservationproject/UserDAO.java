// File: com/mycompany/busreservationproject/UserDAO.java
package com.mycompany.busreservationproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UserDAO {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/busreservationsystem"; // Change to your DB
    private static final String DB_USER = "root"; // DB username
    private static final String DB_PASSWORD = ""; // DB password

    public boolean registerUser(User user) throws SQLException {
        String sql = "INSERT INTO users (fname, tp, email, city, age, password, type) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getMobileNumber());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getCity());
            pstmt.setInt(5, user.getAge());
            pstmt.setString(6, user.getPassword());
            pstmt.setString(7, user.getType());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            // Log the exception for debugging, rethrow or handle specifically
            System.err.println("Database error during user registration: " + e.getMessage());
            throw e; // Re-throw to be handled by the UI layer
        }
    }
}