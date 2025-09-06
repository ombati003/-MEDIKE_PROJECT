package com.pharmacy.controller;

import com.pharmacy.App;
import com.pharmacy.model.Patient;
import com.pharmacy.service.PatientService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.io.IOException;
import java.time.LocalDate;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;

public class RegisterController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private DatePicker dobPicker;
    @FXML
    private ComboBox<String> genderComboBox;
    @FXML
    private TextField emailField;
    @FXML
    private TextField contactField;
    @FXML
    private TextArea addressField;
    @FXML
    private Label errorMessageLabel;

    private PatientService patientService;

    @FXML
    public void initialize() {
        patientService = new PatientService();
        genderComboBox.getItems().addAll("MALE", "FEMALE");
        setupValidation();
    }

    private void setupValidation() {
        // Add real-time validation listeners
        passwordField.textProperty().addListener((obs, old, newVal) -> {
            validatePassword();
        });

        confirmPasswordField.textProperty().addListener((obs, old, newVal) -> {
            validatePassword();
        });
    }

    private boolean validatePassword() {
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (password.length() < 6) {
            errorMessageLabel.setText("Password must be at least 6 characters long");
            return false;
        }

        if (!password.equals(confirm)) {
            errorMessageLabel.setText("Passwords do not match");
            return false;
        }

        errorMessageLabel.setText("");
        return true;
    }

    @FXML
    private void handleRegister() {
        if (!validateForm()) {
            return;
        }

        Patient patient = new Patient();
        patient.setUsername(usernameField.getText());
        patient.setPassword(passwordField.getText());
        patient.setFirstName(firstNameField.getText());
        patient.setLastName(lastNameField.getText());
        patient.setDob(dobPicker.getValue());
        patient.setGender(genderComboBox.getValue());
        patient.setEmail(emailField.getText());
        patient.setContactNumber(contactField.getText());
        patient.setAddress(addressField.getText());

        try {
            patientService.registerPatient(patient);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText("Registration successful! Redirecting to login in 3 seconds...");
            alert.show();

            Timeline timeline = new Timeline(new KeyFrame(
                    Duration.seconds(3),
                    event -> {
                        alert.close();
                        try {
                            App.setRoot("login");
                        } catch (IOException e) {
                            errorMessageLabel.setText("Error loading login page");
                        }
                    }));
            timeline.play();
        } catch (Exception e) {
            errorMessageLabel.setText("Registration failed: " + e.getMessage());
        }
    }

    private boolean validateForm() {
        if (usernameField.getText().isEmpty() ||
                passwordField.getText().isEmpty() ||
                firstNameField.getText().isEmpty() ||
                lastNameField.getText().isEmpty() ||
                dobPicker.getValue() == null ||
                genderComboBox.getValue() == null ||
                emailField.getText().isEmpty() ||
                contactField.getText().isEmpty() ||
                addressField.getText().isEmpty()) {

            errorMessageLabel.setText("All fields are required");
            return false;
        }

        if (!validatePassword()) {
            return false;
        }

        if (dobPicker.getValue().isAfter(LocalDate.now())) {
            errorMessageLabel.setText("Invalid date of birth");
            return false;
        }

        return true;
    }

    @FXML
    private void handleCancel() {
        try {
            App.setRoot("login");
        } catch (IOException e) {
            errorMessageLabel.setText("Error returning to login page");
        }
    }

    @FXML
    private void handleLoginLink() {
        try {
            App.setRoot("login");
        } catch (IOException e) {
            errorMessageLabel.setText("Error loading login page");
        }
    }
}