package com.pharmacy.util;

import com.pharmacy.model.User;
import com.pharmacy.service.PatientService;
import com.pharmacy.service.UserService;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.pharmacy.model.Patient;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class SessionManager {
    private static final SessionManager instance = new SessionManager();
    private final ObjectProperty<User> currentUser = new SimpleObjectProperty<>();
    
    // Cache for users to avoid frequent database queries
    private static final Map<Integer, User> userCache = new HashMap<>();

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return instance;
    }

    public static void setCurrentUser(User user) {
        getInstance().currentUser.set(user);
        // Add to cache
        userCache.put(user.getId(), user);
    }

    public static User getCurrentUser() {
        return getInstance().currentUser.get();
    }

    public static Patient getCurrentPatient() {
        User user = getCurrentUser();
        if (user != null && user.getRole() == User.Role.PATIENT) {
            try {
                // Get the patient information from the database based on user ID
                PatientService patientService = new PatientService();
                return patientService.getPatientByUserId(user.getId());
            } catch (SQLException e) {
                e.printStackTrace();
                AlertHelper.showErrorAlert("Error", "Failed to retrieve patient information: " + e.getMessage());
            }
        }
        return null;
    }

    public static ObjectProperty<User> currentUserProperty() {
        return getInstance().currentUser;
    }

    public static void clearSession() {
        getInstance().currentUser.set(null);
    }

    public static boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    public static boolean hasRole(User.Role role) {
        User user = getCurrentUser();
        return user != null && user.getRole() == role;
    }

    public boolean isUserLoggedIn() {
        return getCurrentUser() != null;
    }
    
    /**
     * Get a user by ID (from cache or database)
     * @param userId The user ID
     * @return The user, or null if not found
     */
    public static User getUserById(int userId) {
        // Check cache first
        if (userCache.containsKey(userId)) {
            return userCache.get(userId);
        }
        
        // If not in cache, get from database
        try {
            UserService userService = new UserService();
            User user = userService.getUserById(userId);
            if (user != null) {
                userCache.put(userId, user);
            }
            return user;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}