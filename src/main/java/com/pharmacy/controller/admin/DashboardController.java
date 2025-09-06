package com.pharmacy.controller.admin;

import com.pharmacy.model.admin.DashboardSummary;
import com.pharmacy.service.admin.DashboardService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import java.io.IOException;
import java.sql.SQLException;
import java.net.URL;

public class DashboardController {
    @FXML private Label doctorsCount;
    @FXML private Label patientsCount;
    @FXML private Label medicinesCount;
    @FXML private Label ordersCount;
    @FXML private Label chatsCount;

    private final DashboardService dashboardService;
    
    public DashboardController() {
        this.dashboardService = new DashboardService();
    }

    @FXML
    public void initialize() {
        loadDashboardData();
    }

    private void loadDashboardData() {
        try {
            DashboardSummary summary = dashboardService.getDashboardSummary();
            doctorsCount.setText(String.valueOf(summary.getTotalDoctors()));
            patientsCount.setText(String.valueOf(summary.getTotalPatients()));
            medicinesCount.setText(String.valueOf(summary.getTotalMedicines()));
            ordersCount.setText(String.valueOf(summary.getTotalOrders()));
            chatsCount.setText(String.valueOf(summary.getTotalChats()));
        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert(e.getMessage());
        }
    }

    @FXML
    private void handleManageDoctors() {
        navigateTo("/fxml/admin/manage_doctors.fxml");
    }

    @FXML
    private void handleManagePatients() {
        navigateTo("/fxml/admin/manage_patients.fxml");
    }

    @FXML
    private void handleManageMedicine() {
        navigateTo("/fxml/admin/manage_medicines.fxml");
    }

    @FXML
    private void handleManageOrders() {
        navigateTo("/fxml/admin/manage_orders.fxml");
    }

    @FXML
    private void handleChats() {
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
        if (doctorsCount.getScene() == null) {
            return null;
        }
        
        // Look for a StackPane with id "contentArea" in the scene
        return (StackPane) doctorsCount.getScene().lookup("#contentArea");
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}