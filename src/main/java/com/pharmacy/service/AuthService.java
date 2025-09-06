package com.pharmacy.service;

import com.pharmacy.model.User;
import com.pharmacy.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());
    private static User currentUser = null;

    public User authenticate(String username, String password) {
        String sql = "SELECT id, username, password, role FROM users WHERE username = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getString("password").equals(password)) {
                    currentUser = new User(rs.getInt("id"), rs.getString("username"), password, User.Role.valueOf(rs.getString("role")));
                    return currentUser;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during authentication", e);
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, role FROM users";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                users.add(new User(rs.getInt("id"), rs.getString("username"), "", User.Role.valueOf(rs.getString("role"))));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error while fetching users", e);
        }
        return users;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean changePassword(String currentPassword, String newPassword) {
        if (currentUser == null) {
            return false;
        }

        String sql = "UPDATE users SET password = ? WHERE id = ? AND password = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newPassword);
            stmt.setInt(2, currentUser.getId());
            stmt.setString(3, currentPassword);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during password change", e);
            return false;
        }
    }
}