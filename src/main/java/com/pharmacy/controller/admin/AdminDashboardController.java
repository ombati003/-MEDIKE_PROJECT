package com.pharmacy.controller.admin;

import java.io.IOException;
import java.net.URL;
import com.pharmacy.App;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class AdminDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {
        // Load dashboard by default when admin dashboard opens
        handleDashboard(null);
    }

    @FXML
    public void handleDashboard(ActionEvent event) {
        loadView("/fxml/admin/dashboard.fxml");
    }

    @FXML
    public void handleManageDoctors(ActionEvent event) {
        loadView("/fxml/admin/manage_doctors.fxml");
    }

    @FXML
    public void handleManagePatients(ActionEvent event) {
        loadView("/fxml/admin/manage_patients.fxml");
    }

    @FXML
    public void handleManageMedicines(ActionEvent event) {
        loadView("/fxml/admin/manage_medicines.fxml");
    }

    @FXML
    public void handleManageOrders(ActionEvent event) {
        loadView("/fxml/admin/manage_orders.fxml");
    }

    @FXML
    public void handleManageInventory(ActionEvent event) {
        loadView("/fxml/admin/inventory_management.fxml");
    }

    @FXML
    public void handleChats(ActionEvent event) {
        loadView("/fxml/manage_chats.fxml");
    }

    @FXML
    public void handleChangePassword(ActionEvent event) {
        loadView("/fxml/password.fxml");
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        try {
            App.setRoot("login");
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Failed to logout: " + e.getMessage());
        }
    }

    private void loadView(String fxml) {
        try {
            URL resource = getClass().getResource(fxml);
            if (resource == null) {
                throw new IllegalStateException("FXML file not found: " + fxml);
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Failed to load view");
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}