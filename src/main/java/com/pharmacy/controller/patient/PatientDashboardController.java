package com.pharmacy.controller.patient;

import java.io.IOException;
import java.net.URL;
import com.pharmacy.App;
import com.pharmacy.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class PatientDashboardController {

  @FXML
  private Label welcomeLabel;

  @FXML
  private StackPane contentArea;

  @FXML
  public void initialize() {
    // Set welcome label with patient's name
    String username = SessionManager.getCurrentUser().getUsername();
    welcomeLabel.setText("Welcome, " + username);

    // Load dashboard by default when patient dashboard opens
    handleDashboard(null);
  }

  @FXML
  public void handleDashboard(ActionEvent event) {
    loadView("/fxml/patient/dashboard_overview.fxml");
  }

  @FXML
  public void handleMyAppointments(ActionEvent event) {
    loadView("/fxml/patient/my_appointments.fxml");
  }

  @FXML
  public void handleMyPrescriptions(ActionEvent event) {
    loadView("/fxml/patient/my_prescriptions.fxml");
  }

  @FXML
  public void handleMyDoctors(ActionEvent event) {
    loadView("/fxml/patient/my_doctors.fxml");
  }

  @FXML
  public void handleChatWithDoctor(ActionEvent event) {
    loadView("/fxml/manage_chats.fxml");
  }

  @FXML
  public void handleMyOrders(ActionEvent event) {
    loadView("/fxml/patient/my_orders.fxml");
  }

  @FXML
  public void handleCreateOrderFromPrescription(ActionEvent event) {
    loadView("/fxml/patient/create_order.fxml");
  }

  @FXML
  public void handleProfile(ActionEvent event) {
    loadView("/fxml/password.fxml");
  }

  @FXML
  public void handleLogout(ActionEvent event) {
    try {
      // Clear session
      SessionManager.clearSession();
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