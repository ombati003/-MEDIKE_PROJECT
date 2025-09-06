package com.pharmacy.controller;

import java.io.IOException;
import com.pharmacy.App;
import com.pharmacy.model.User;
import com.pharmacy.service.AuthService;
import com.pharmacy.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorMessageLabel;

    private AuthService authService;
    private String returnPath; 

    public LoginController() {
        authService = new AuthService();
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorMessageLabel.setText("Username and password cannot be empty");
            return;
        }

        User user = authService.authenticate(username, password);

        if (user != null) {
            try {
                // Set the current user in SessionManager
                SessionManager.setCurrentUser(user);
                
                // Use returnPath to navigate back after login if it exists
                if (returnPath != null && !returnPath.isEmpty()) {
                    App.setRoot(returnPath);
                } else {
                    switch (user.getRole()) {
                        case ADMIN:
                            App.setRoot("admin/admin_dashboard");
                            break;
                        case DOCTOR:
                            App.setRoot("doctor/doctor_dashboard");
                            break;
                        case PATIENT:
                            App.setRoot("patient/patient_dashboard");
                            break;
                    }
                }
            } catch (IOException e) {
                errorMessageLabel.setText("Error loading dashboard: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            errorMessageLabel.setText("Invalid username or password");
        }
    }

    @FXML
    private void handleRegisterLink() {
        try {
            App.setRoot("register");
        } catch (IOException e) {
            errorMessageLabel.setText("Error loading registration page");
        }
    }

    @FXML
    private void handlePasswordReset() {
        try {
            App.setRoot("password_reset");
        } catch (IOException e) {
            errorMessageLabel.setText("Error loading password reset page.");
        }
    }

    public void setReturnPath(String returnPath) {
        this.returnPath = returnPath;
    }
}