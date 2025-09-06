package com.pharmacy.controller.patient;

import java.io.IOException;
import java.sql.SQLException;
import java.net.URL;
import com.pharmacy.model.patient.PatientDashboardSummary;
import com.pharmacy.service.patient.PatientDashboardService;
import com.pharmacy.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DashboardOverviewController {
    @FXML
    private Label appointmentsCount;
    @FXML
    private Label prescriptionsCount;
    @FXML
    private Label doctorsCount;
    @FXML
    private Label messagesCount;

    // Optional: Add a label to change the label from "Active Doctors" to "Available
    // Doctors"
    @FXML
    private Label doctorsLabel;

    private final PatientDashboardService dashboardService;

    public DashboardOverviewController() {
        this.dashboardService = new PatientDashboardService();
    }

    @FXML
    public void initialize() {
        // Update the label text if it exists in the FXML
        if (doctorsLabel != null) {
            doctorsLabel.setText("Available Doctors");
        }

        loadDashboardData();
    }

    private void loadDashboardData() {
        try {
            int patientId = SessionManager.getCurrentUser().getId();
            PatientDashboardSummary summary = dashboardService.getDashboardSummary(patientId);
            appointmentsCount.setText(String.valueOf(summary.getTodayAppointments()));
            prescriptionsCount.setText(String.valueOf(summary.getPendingPrescriptions()));

            // Display total doctors instead of just active ones
            doctorsCount.setText(String.valueOf(summary.getActiveDoctors()));

            messagesCount.setText(String.valueOf(summary.getUnreadMessages()));
        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert(e.getMessage());
        }
    }

    @FXML
    private void handleViewAppointments() {
        navigateTo("/fxml/patient/my_appointments.fxml");
    }

    @FXML
    private void handleManagePrescriptions() {
        navigateTo("/fxml/patient/my_prescriptions.fxml");
    }

    @FXML
    private void handleViewDoctors() {
        navigateTo("/fxml/patient/my_doctors.fxml");
    }

    @FXML
    private void handleOpenChat() {
        navigateTo("/fxml/manage_chats.fxml");
    }

    private void navigateTo(String fxmlPath) {
        try {
            // Find the content area in the scene hierarchy
            StackPane contentArea = findContentArea();

            if (contentArea != null) {
                URL resource = getClass().getResource(fxmlPath);
                if (resource == null) {
                    throw new IllegalStateException("FXML file not found: " + fxmlPath);
                }

                FXMLLoader loader = new FXMLLoader(resource);
                Parent view = loader.load();
                contentArea.getChildren().setAll(view);
            } else {
                showErrorAlert("Cannot find content area for navigation");
            }
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Failed to load view: " + e.getMessage());
        }
    }

    private StackPane findContentArea() {
        // Get the current scene
        if (appointmentsCount.getScene() == null) {
            return null;
        }

        // Look for a StackPane with id "contentArea" in the scene
        return (StackPane) appointmentsCount.getScene().lookup("#contentArea");
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}