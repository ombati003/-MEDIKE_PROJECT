package com.pharmacy.controller;

import com.pharmacy.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ChangePasswordController {

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmNewPasswordField;

    private final AuthService authService = new AuthService();
    private static final Logger LOGGER = Logger.getLogger(ChangePasswordController.class.getName());

    @FXML
    public void handleChangePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmNewPassword = confirmNewPasswordField.getText();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmNewPassword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "All fields are required.");
            return;
        }

        if (!newPassword.equals(confirmNewPassword)) {
            showAlert(Alert.AlertType.ERROR, "New passwords do not match.");
            return;
        }

        try {
            if (authService.changePassword(currentPassword, newPassword)) {
                LOGGER.info("Password changed successfully.");
                showAlert(Alert.AlertType.INFORMATION, "Password changed successfully.");
                clearFields();
            } else {
                LOGGER.warning("Incorrect current password.");
                showAlert(Alert.AlertType.ERROR, "Incorrect current password.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing password", e);
            showAlert(Alert.AlertType.ERROR, "An error occurred while changing the password.");
        }
    }

    @FXML
    public void handleCancel() {
        clearFields();
    }

    private void showAlert(Alert.AlertType alertType, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(alertType.toString());
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields() {
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmNewPasswordField.clear();
    }
}