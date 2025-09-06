package com.pharmacy.controller.patient;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

import com.pharmacy.model.doctor.Prescription;
import com.pharmacy.service.doctor.PrescriptionDetail;
import com.pharmacy.service.patient.PatientPrescriptionService;
import com.pharmacy.util.AlertHelper;
import com.pharmacy.util.DbConnection;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PrescriptionDetailController implements Initializable {

  @FXML
  private Label prescriptionIdLabel;
  @FXML
  private Label doctorNameLabel;
  @FXML
  private Label issueDateLabel;
  @FXML
  private Label statusLabel;
  @FXML
  private TextArea notesTextArea;
  @FXML
  private TableView<PrescriptionDetail> medicationsTable;
  @FXML
  private TableColumn<PrescriptionDetail, String> medicineNameColumn;
  @FXML
  private TableColumn<PrescriptionDetail, String> dosageColumn;
  @FXML
  private TableColumn<PrescriptionDetail, String> durationColumn;
  @FXML
  private TableColumn<PrescriptionDetail, String> instructionsColumn;
  @FXML
  private Button createOrderButton;
  @FXML
  private Button closeButton;

  private PatientPrescriptionService prescriptionService;
  private Prescription prescription;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    prescriptionService = new PatientPrescriptionService();

    // Configure table columns
    medicineNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMedicineName()));
    dosageColumn.setCellValueFactory(new PropertyValueFactory<>("dosage"));
    durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));
    instructionsColumn.setCellValueFactory(new PropertyValueFactory<>("instructions"));
  }

  public void initData(Prescription prescription) {
    this.prescription = prescription;
    displayPrescriptionDetails();
  }

  public void initDataByPrescriptionId(int prescriptionId) {
    try {
      this.prescription = prescriptionService.getPrescriptionById(prescriptionId);
      if (prescription != null) {
        displayPrescriptionDetails();
      } else {
        AlertHelper.showErrorAlert("Error", "Prescription not found.");
        ((Stage) closeButton.getScene().getWindow()).close();
      }
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to load prescription: " + e.getMessage());
    }
  }

  public void initDataByConsultationId(int consultationId) {

    try {
      // Find prescription ID from consultation ID
      String sql = "SELECT prescription_id FROM prescriptions WHERE consultation_id = ?";
      try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, consultationId);

        try (ResultSet rs = pstmt.executeQuery()) {
          if (rs.next()) {
            int prescriptionId = rs.getInt("prescription_id");
            initDataByPrescriptionId(prescriptionId);
          } else {
            AlertHelper.showErrorAlert("Error", "No prescription found for this consultation.");
            ((Stage) closeButton.getScene().getWindow()).close();
          }
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to load prescription from consultation: " + e.getMessage());
    }
  }

  private void displayPrescriptionDetails() {
    prescriptionIdLabel.setText("Prescription #" + prescription.getPrescriptionId());
    doctorNameLabel.setText(prescription.getDoctorName());

    if (prescription.getIssueDate() != null) {
      issueDateLabel.setText(prescription.getIssueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }

    statusLabel.setText(prescription.getStatus());
    notesTextArea.setText(prescription.getNotes());

    loadMedications();

    // Disable Create Order button if prescription is already filled
    if (!"ACTIVE".equals(prescription.getStatus())) {
      createOrderButton.setDisable(true);
    }

    // Check if order already exists
    try {
      boolean hasOrder = prescriptionService.isOrderCreatedForPrescription(prescription.getPrescriptionId());
      if (hasOrder) {
        createOrderButton.setDisable(true);
        createOrderButton.setText("Order Already Created");
      }
    } catch (SQLException e) {
      e.printStackTrace();
      // Just log the error, don't show alert
      System.err.println("Error checking order status: " + e.getMessage());
    }
  }

  private void loadMedications() {
    try {
      List<PrescriptionDetail> medications = prescriptionService
          .getPrescriptionDetails(prescription.getPrescriptionId());
      medicationsTable.setItems(FXCollections.observableArrayList(medications));
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to load medications: " + e.getMessage());
    }
  }

  @FXML
  private void handleCreateOrder() {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/create_order.fxml"));
      Parent root = loader.load();

      CreateOrderController controller = loader.getController();
      // Use the initData method which exists in CreateOrderController
      controller.initData(prescription);

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle("Create Order");
      stage.setMinWidth(800);
      stage.setMinHeight(600);

      Scene scene = new Scene(root);
      scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

      stage.setScene(scene);

      // Close this window when creating order
      ((Stage) createOrderButton.getScene().getWindow()).close();

      stage.show();
    } catch (IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open order creation screen: " + e.getMessage());
    }
  }

  @FXML
  private void handleClose() {
    ((Stage) closeButton.getScene().getWindow()).close();
  }
}