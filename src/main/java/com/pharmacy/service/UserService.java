package com.pharmacy.service;

import com.pharmacy.model.User;
import com.pharmacy.util.DbConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class UserService {

    /**
     * Get a user by ID
     * @param userId The user ID
     * @return The user, or null if not found
     */
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    
                    // Set the role based on the role string
                    String roleStr = rs.getString("role");
                    if (roleStr != null) {
                        try {
                            user.setRole(User.Role.valueOf(roleStr));
                        } catch (IllegalArgumentException e) {
                            // Default to PATIENT if role is invalid
                            user.setRole(User.Role.PATIENT);
                        }
                    }
                    
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all users from the database
     * @return List of all users
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                
                // Set the role
                String roleStr = rs.getString("role");
                if (roleStr != null) {
                    try {
                        user.setRole(User.Role.valueOf(roleStr));
                    } catch (IllegalArgumentException e) {
                        // Default to PATIENT if role is invalid
                        user.setRole(User.Role.PATIENT);
                    }
                }
                
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return users;
    }

    public ObservableList<User> getDoctorsAndAdmins() {
        ObservableList<User> users = FXCollections.observableArrayList();
        String query = "SELECT * FROM users WHERE role IN ('DOCTOR', 'ADMIN')";
        try (Connection connection = DbConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                User user = new User();
                user.setId(resultSet.getInt("id"));
                user.setUsername(resultSet.getString("username"));
                user.setRole(User.Role.valueOf(resultSet.getString("role")));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Get a user by email address
     * @param email Email address to search for
     * @return User object if found, null otherwise
     */
    public User getUserByEmail(String email) {
        String query = "SELECT * FROM users WHERE email = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                User user = new User();
                user.setId(resultSet.getInt("id"));
                user.setUsername(resultSet.getString("username"));
                user.setRole(User.Role.valueOf(resultSet.getString("role")));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String resetPasswordAndReturnNew(String email) {
        String query = "SELECT username FROM users WHERE email = ?";
        try (Connection connection = DbConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String username = resultSet.getString("username");
                String newPassword = generateRandomPassword();
                updatePasswordInDatabase(username, newPassword);
                System.out.println("Password reset successful for email: " + email);
                return newPassword; // Return the new password
            } else {
                System.out.println("No user found with email: " + email);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Indicate failure
    }

    private String generateRandomPassword() {
        int length = 8; // Length of the password
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()";
        Random random = new Random();
        StringBuilder password = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            password.append(characters.charAt(random.nextInt(characters.length())));
        }
        return password.toString();
    }

    private void updatePasswordInDatabase(String username, String newPassword) {
        String query = "UPDATE users SET password = ? WHERE username = ?";
        try (Connection connection = DbConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, newPassword);
            statement.setString(2, username);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}