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
import com.pharmacy.service.patient.PatientPrescriptionService;
import com.pharmacy.util.AlertHelper;
import com.pharmacy.util.DbConnection;
import com.pharmacy.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyPrescriptionsController implements Initializable {

  @FXML
  private TableView<Prescription> prescriptionsTable;
  @FXML
  private TableColumn<Prescription, Integer> idColumn;
  @FXML
  private TableColumn<Prescription, String> doctorColumn;
  @FXML
  private TableColumn<Prescription, String> dateColumn;
  @FXML
  private TableColumn<Prescription, String> statusColumn;
  @FXML
  private TableColumn<Prescription, String> notesColumn;
  @FXML
  private TableColumn<Prescription, Void> actionsColumn;
  @FXML
  private ComboBox<String> statusFilter;
  @FXML
  private TextField searchField;

  private PatientPrescriptionService prescriptionService;
  private ObservableList<Prescription> prescriptionsList = FXCollections.observableArrayList();
  private int currentPatientId;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    prescriptionService = new PatientPrescriptionService();
    
    try {
        // First, get the user ID from the current session
        int userId = SessionManager.getCurrentUser().getId();
        
        // Then, query the database to find the patient ID that corresponds to this user ID
        String sql = "SELECT id FROM patients WHERE user_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    currentPatientId = rs.getInt("id");
                } else {
                    // Handle case where no matching patient is found
                    AlertHelper.showErrorAlert("Error", "No patient record found for the current user.");
                    return;
                }
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        AlertHelper.showErrorAlert("Error", "Failed to retrieve patient information: " + e.getMessage());
        return;
    }

    // Initialize status filter options
    statusFilter.setItems(FXCollections.observableArrayList(
        "All", "ACTIVE", "FILLED", "EXPIRED"));
    statusFilter.setValue("All");

    // Configure table columns
    idColumn.setCellValueFactory(new PropertyValueFactory<>("prescriptionId"));

    doctorColumn.setCellValueFactory(cellData -> {
      String doctorName = cellData.getValue().getDoctorName();
      return new SimpleStringProperty(doctorName != null ? doctorName : "");
    });

    dateColumn.setCellValueFactory(cellData -> {
      if (cellData.getValue().getIssueDate() != null) {
        return new SimpleStringProperty(
            cellData.getValue().getIssueDate().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd")));
      }
      return new SimpleStringProperty("");
    });

    statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    notesColumn.setCellValueFactory(new PropertyValueFactory<>("notes"));

    setupActionsColumn();

    // Add listeners for filters
    statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> handleSearch());

    // Load initial data
    loadPrescriptions();
  }

  private void setupActionsColumn() {
    actionsColumn.setCellFactory(col -> {
      return new TableCell<Prescription, Void>() {
        private final Button viewBtn = new Button("View");
        private final Button orderBtn = new Button("Order");

        {
          viewBtn.getStyleClass().add("table-btn");
          orderBtn.getStyleClass().add("table-btn");

          viewBtn.setOnAction(event -> {
            Prescription prescription = getTableView().getItems().get(getIndex());
            viewPrescription(prescription);
          });

          orderBtn.setOnAction(event -> {
            Prescription prescription = getTableView().getItems().get(getIndex());
            viewPrescription(prescription);
            handleCreateOrder();
          });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
          super.updateItem(item, empty);
          if (empty) {
            setGraphic(null);
          } else {
            Prescription prescription = getTableView().getItems().get(getIndex());

            // Only allow ordering if the prescription is active
            if ("ACTIVE".equals(prescription.getStatus())) {
              HBox buttons = new HBox(5, viewBtn, orderBtn);
              setGraphic(buttons);
            } else {
              setGraphic(viewBtn);
            }
          }
        }
      };
    });
  }

  private void loadPrescriptions() {
    try {
      List<Prescription> prescriptions = prescriptionService.getPrescriptionsForPatient(currentPatientId);
      prescriptionsList.setAll(prescriptions);
      prescriptionsTable.setItems(prescriptionsList);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to load prescriptions: " + e.getMessage());
    }
  }

  @FXML
  private void handleSearch() {
    try {
      String searchTerm = searchField.getText().trim();
      String status = "All".equals(statusFilter.getValue()) ? null : statusFilter.getValue();

      List<Prescription> prescriptions = prescriptionService.searchPrescriptions(
          currentPatientId, searchTerm, status);

      prescriptionsList.setAll(prescriptions);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Search Error", "Failed to search prescriptions: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    searchField.clear();
    statusFilter.setValue("All");
    loadPrescriptions();
  }

  @FXML
  private void handleRefresh() {
    loadPrescriptions();
  }

  private void viewPrescription(Prescription prescription) {
    openPrescriptionDetail(prescription);
  }

  @FXML
  private void handleCreateOrder() {
    // Get the selected prescription from your table view
    Prescription selectedPrescription = prescriptionsTable.getSelectionModel().getSelectedItem();

    if (selectedPrescription == null) {
      AlertHelper.showWarningAlert("Warning", "Please select a prescription first.");
      return;
    }

    // Only allow creating orders for active prescriptions
    if (!"ACTIVE".equals(selectedPrescription.getStatus())) {
      AlertHelper.showWarningAlert("Warning", "You can only create orders for active prescriptions.");
      return;
    }

    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/create_order.fxml"));
      Parent root = loader.load();

      // Apply the application stylesheet
      root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

      CreateOrderController controller = loader.getController();
      controller.initData(selectedPrescription);

      controller.setOnOrderCreatedHandler(() -> {
        // Refresh the prescriptions list after creating an order
        loadPrescriptions();
      });

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle("Create Order");
      stage.setMinWidth(800);
      stage.setMinHeight(600);

      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.showAndWait();
    } catch (Exception e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open order creation form: " + e.getMessage());
    }
  }

  private void openPrescriptionDetail(Prescription prescription) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/prescription_detail.fxml"));
      Parent root = loader.load();

      // Apply the application stylesheet
      root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

      PrescriptionDetailController controller = loader.getController();
      controller.initData(prescription);

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle("Prescription Details");
      stage.setMinWidth(800);
      stage.setMinHeight(600);

      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.showAndWait();

      // Refresh in case an order was created
      loadPrescriptions();
    } catch (IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open prescription details: " + e.getMessage());
    }
  }
}