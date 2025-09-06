package com.pharmacy.controller.patient;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

import com.pharmacy.model.Doctor;
import com.pharmacy.service.patient.Appointment;
import com.pharmacy.service.patient.AppointmentService;
import com.pharmacy.service.patient.DoctorService;
import com.pharmacy.util.AlertHelper;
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
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyDoctorsController implements Initializable {

  @FXML
  private TableView<Doctor> doctorsTable;
  @FXML
  private TableColumn<Doctor, String> nameColumn;
  @FXML
  private TableColumn<Doctor, String> specialtyColumn;
  @FXML
  private TableColumn<Doctor, String> contactColumn;
  @FXML
  private TableColumn<Doctor, String> emailColumn;
  @FXML
  private TableColumn<Doctor, Void> actionsColumn;
  @FXML
  private TextField searchField;

  private DoctorService doctorService;
  private AppointmentService appointmentService;
  private ObservableList<Doctor> doctorsList = FXCollections.observableArrayList();
  private int currentPatientId;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    doctorService = new DoctorService();
    appointmentService = new AppointmentService();
    currentPatientId = SessionManager.getCurrentUser().getId();

    // Configure table columns
    nameColumn.setCellValueFactory(cellData -> {
      String fullName = cellData.getValue().getFirstName() + " " + cellData.getValue().getLastName();
      return new SimpleStringProperty(fullName);
    });

    specialtyColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSpecialty()));

    contactColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getContactNumber()));

    emailColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));

    setupActionsColumn();

    // Load all doctors by default for booking purposes
    loadAllDoctors();
  }

  private void setupActionsColumn() {
    actionsColumn.setCellFactory(col -> {
      return new TableCell<Doctor, Void>() {
        private final Button viewBtn = new Button("View");
        private final Button appointBtn = new Button("Book");

        {
          viewBtn.getStyleClass().add("table-btn");
          appointBtn.getStyleClass().add("table-btn");

          viewBtn.setOnAction(event -> {
            Doctor doctor = getTableView().getItems().get(getIndex());
            viewDoctorDetails(doctor);
          });

          appointBtn.setOnAction(event -> {
            Doctor doctor = getTableView().getItems().get(getIndex());
            bookAppointment(doctor);
          });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
          super.updateItem(item, empty);
          if (empty) {
            setGraphic(null);
          } else {
            HBox buttons = new HBox(5, viewBtn, appointBtn);
            setGraphic(buttons);
          }
        }
      };
    });
  }

  private void loadAllDoctors() {
    try {
      List<Doctor> doctors = doctorService.getAllDoctors();
      doctorsList.setAll(doctors);
      doctorsTable.setItems(doctorsList);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to load doctors: " + e.getMessage());
    }
  }

  @FXML
  private void handleSearch() {
    try {
      String searchTerm = searchField.getText().trim();
      if (searchTerm.isEmpty()) {
        loadAllDoctors();
        return;
      }

      List<Doctor> doctors = doctorService.searchDoctors(searchTerm);
      doctorsList.setAll(doctors);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Search Error", "Failed to search doctors: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    searchField.clear();
    loadAllDoctors();
  }

  @FXML
  private void handleRefresh() {
    loadAllDoctors();
  }

  private void viewDoctorDetails(Doctor doctor) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/doctor_detail.fxml"));
      Parent root = loader.load();

      // Apply the application stylesheet
      root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

      DoctorDetailController controller = loader.getController();
      controller.initData(doctor, currentPatientId);

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle("Doctor Details");
      stage.setMinWidth(600);
      stage.setMinHeight(400);

      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.showAndWait();
    } catch (IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open doctor details: " + e.getMessage());
    }
  }

  private void bookAppointment(Doctor doctor) {
    try {
      // Check if patient already has an active appointment
      if (appointmentService.hasActiveAppointment(currentPatientId)) {
        // Get the active appointment details for better user feedback
        Appointment activeAppointment = appointmentService.getActiveAppointment(currentPatientId);

        if (activeAppointment != null) {
          String doctorName = activeAppointment.getDoctorFirstName() + " " + activeAppointment.getDoctorLastName();
          String appointmentDate = activeAppointment.getAppointmentTime()
              .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

          AlertHelper.showWarningAlert("Cannot Book New Appointment",
              "You already have a scheduled appointment with Dr. " + doctorName + " on " + appointmentDate + ".\n\n"
                  + "Please complete or cancel your existing appointment before booking a new one.");
        } else {
          AlertHelper.showWarningAlert("Cannot Book New Appointment",
              "You already have a scheduled appointment. Please complete or cancel "
                  + "your existing appointment before booking a new one.");
        }
        return;
      }

      // If no active appointments, proceed with creating a new one
      scheduleAppointment(doctor);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to check appointment status: " + e.getMessage());
    }
  }

  private void scheduleAppointment(Doctor doctor) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/appointment_detail.fxml"));
      Parent root = loader.load();

      // Apply the application stylesheet
      root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

      AppointmentDetailController controller = loader.getController();
      controller.initForNew(currentPatientId);

      // Pre-select the doctor
      controller.findAndSelectDoctor(doctor.getId());

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle("New Appointment");
      stage.setMinWidth(600);
      stage.setMinHeight(500);

      Scene scene = new Scene(root);
      stage.setScene(scene);
      stage.showAndWait();
    } catch (IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open appointment form: " + e.getMessage());
    }
  }
}