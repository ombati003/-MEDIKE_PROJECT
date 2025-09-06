package com.pharmacy.controller.doctor;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.Patient;
import com.pharmacy.service.doctor.DoctorPatientService;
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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyPatientsController implements Initializable {

  @FXML
  private TableView<Patient> patientsTable;
  @FXML
  private TableColumn<Patient, Integer> idColumn;
  @FXML
  private TableColumn<Patient, String> nameColumn;
  @FXML
  private TableColumn<Patient, String> genderColumn;
  @FXML
  private TableColumn<Patient, String> dobColumn;
  @FXML
  private TableColumn<Patient, String> contactColumn;
  @FXML
  private TableColumn<Patient, String> emailColumn;
  @FXML
  private TableColumn<Patient, Void> actionsColumn;
  @FXML
  private TextField searchField;

  private DoctorPatientService patientService;
  private ObservableList<Patient> patientsList = FXCollections.observableArrayList();
  private int currentDoctorId;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    patientService = new DoctorPatientService();
    currentDoctorId = SessionManager.getCurrentUser().getId();

    // Configure table columns
    idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

    nameColumn.setCellValueFactory(cellData -> {
      String fullName = cellData.getValue().getFirstName() + " " + cellData.getValue().getLastName();
      return new SimpleStringProperty(fullName);
    });

    genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));

    dobColumn.setCellValueFactory(cellData -> {
      if (cellData.getValue().getDob() != null) {
        return new SimpleStringProperty(cellData.getValue().getDob().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
      } else {
        return new SimpleStringProperty("");
      }
    });

    contactColumn.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));
    emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

    setupActionsColumn();

    // Load initial data
    loadPatients();
  }

  private void setupActionsColumn() {
    actionsColumn.setCellFactory(col -> {
      return new TableCell<Patient, Void>() {
        private final Button viewBtn = new Button("View");
        private final Button historyBtn = new Button("History");
        private final Button consultBtn = new Button("Consult");

        {
          viewBtn.getStyleClass().add("table-btn");
          historyBtn.getStyleClass().add("table-btn");
          consultBtn.getStyleClass().add("table-btn");

          viewBtn.setOnAction(event -> {
            Patient patient = getTableView().getItems().get(getIndex());
            viewPatientDetails(patient);
          });

          historyBtn.setOnAction(event -> {
            Patient patient = getTableView().getItems().get(getIndex());
            viewPatientHistory(patient);
          });

          consultBtn.setOnAction(event -> {
            Patient patient = getTableView().getItems().get(getIndex());
            createConsultation(patient);
          });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
          super.updateItem(item, empty);
          if (empty) {
            setGraphic(null);
          } else {
            Patient patient = getTableView().getItems().get(getIndex());

            // Check if this patient already has an active consultation
            boolean hasActiveConsultation = false;
            try {
              hasActiveConsultation = hasActiveConsultation(patient.getId(), currentDoctorId);
            } catch (SQLException e) {
              e.printStackTrace();
            }

            if (hasActiveConsultation) {
              // If patient already has an active consultation, show "In Consultation" instead
              // of "Consult"
              consultBtn.setText("In Consultation");
              consultBtn.setDisable(true);
            } else {
              // Reset to normal state if no active consultation
              consultBtn.setText("Consult");
              consultBtn.setDisable(false);
            }

            HBox buttons = new HBox(5, viewBtn, historyBtn, consultBtn);
            setGraphic(buttons);
          }
        }
      };
    });
  }

  // Helper method to check if a patient already has an active consultation
  private boolean hasActiveConsultation(int patientId, int doctorId) throws SQLException {
    // The doctorId parameter is already the user_id from the users table
    // We can use it directly with the consultations table
    String sql = "SELECT COUNT(*) FROM consultations WHERE patient_id = ? AND doctor_id = ? AND (status = 'SCHEDULED' OR status = 'PENDING')";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, patientId);
      stmt.setInt(2, doctorId); // Use the user_id directly as that's what's stored in consultations table

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return rs.getInt(1) > 0;
        }
      }
    }

    return false;
  }

  private void loadPatients() {
    try {
      List<Patient> patients = patientService.getPatientsForDoctor(currentDoctorId);
      patientsList.setAll(patients);
      patientsTable.setItems(patientsList);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to load patients: " + e.getMessage());
    }
  }

  @FXML
  private void handleSearch() {
    try {
      String searchTerm = searchField.getText().trim();
      if (searchTerm.isEmpty()) {
        loadPatients();
        return;
      }

      List<Patient> patients = patientService.searchPatients(currentDoctorId, searchTerm);
      patientsList.setAll(patients);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Search failed: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    searchField.clear();
    loadPatients();
  }

  @FXML
  private void handleRefresh() {
    loadPatients();
  }

  private void viewPatientDetails(Patient patient) {
    AlertHelper.showInformationAlert("Patient Details",
        "Name: " + patient.getFirstName() + " " + patient.getLastName() + "\n" + "Gender: " + patient.getGender() + "\n"
            + "Date of Birth: "
            + (patient.getDob() != null ? patient.getDob().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "N/A")
            + "\n" + "Contact: " + patient.getContactNumber() + "\n" + "Email: " + patient.getEmail() + "\n"
            + "Address: " + patient.getAddress());
  }

  private void viewPatientHistory(Patient patient) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/doctor/patient_history.fxml"));
      Parent root = loader.load();

      // Apply the application stylesheet
      root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

      PatientHistoryController controller = loader.getController();
      controller.initData(patient.getId(), currentDoctorId);

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle("Patient History - " + patient.getFirstName() + " " + patient.getLastName());
      stage.setMinWidth(800);
      stage.setMinHeight(600);

      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.showAndWait();
    } catch (IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open patient history: " + e.getMessage());
    }
  }

  private void createConsultation(Patient patient) {
    try {
      // Check if patient already has an active consultation before creating a new one
      if (hasActiveConsultation(patient.getId(), currentDoctorId)) {
        AlertHelper.showInformationAlert("Active Consultation Exists",
            "This patient already has an active consultation scheduled.");
        return;
      }

      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/doctor/consultation_detail.fxml"));
      Parent root = loader.load();

      // Apply the application stylesheet
      root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

      ConsultationDetailController controller = loader.getController();
      controller.initNewConsultation(currentDoctorId);

      // Pre-select the patient
      controller.setSelectedPatient(patient);

      controller.setOnSaveHandler(() -> {
        // Refresh the patient list to update button states
        loadPatients();
      });

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle("New Consultation");
      stage.setMinWidth(600);
      stage.setMinHeight(500);

      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.showAndWait();
    } catch (IOException | SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open consultation form: " + e.getMessage());
    }
  }
}