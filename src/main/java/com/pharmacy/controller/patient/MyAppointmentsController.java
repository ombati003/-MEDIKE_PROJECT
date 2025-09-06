package com.pharmacy.controller.patient;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.service.patient.Appointment;
import com.pharmacy.service.patient.AppointmentService;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyAppointmentsController implements Initializable {

  @FXML
  private TableView<Appointment> appointmentsTable;
  @FXML
  private TableColumn<Appointment, Integer> idColumn;
  @FXML
  private TableColumn<Appointment, String> doctorColumn;
  @FXML
  private TableColumn<Appointment, String> dateTimeColumn;
  @FXML
  private TableColumn<Appointment, String> reasonColumn;
  @FXML
  private TableColumn<Appointment, String> statusColumn;
  @FXML
  private TableColumn<Appointment, Void> actionsColumn;
  @FXML
  private DatePicker datePicker;
  @FXML
  private ComboBox<String> statusFilter;

  private AppointmentService appointmentService;
  private ObservableList<Appointment> appointmentsList = FXCollections.observableArrayList();
  private int currentPatientId;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    appointmentService = new AppointmentService();
    currentPatientId = SessionManager.getCurrentUser().getId();

    // Initialize status filter options - Add CONVERTED status
    statusFilter.setItems(
        FXCollections.observableArrayList("All", "SCHEDULED", "COMPLETED", "CANCELLED", "PENDING", "CONVERTED"));
    statusFilter.setValue("All");

    // Configure table columns
    idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

    doctorColumn.setCellValueFactory(cellData -> {
      String doctorName = cellData.getValue().getDoctorFirstName() + " " + cellData.getValue().getDoctorLastName();
      return new SimpleStringProperty(doctorName);
    });

    dateTimeColumn.setCellValueFactory(cellData -> {
      return new SimpleStringProperty(
          cellData.getValue().getAppointmentTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    });

    reasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));
    statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

    setupActionsColumn();

    // Add listeners for filters
    datePicker.valueProperty().addListener((obs, oldVal, newVal) -> handleSearch());
    statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> handleSearch());

    // Load initial data
    loadAppointments();
  }

  private void setupActionsColumn() {
    actionsColumn.setCellFactory(col -> {
      return new TableCell<Appointment, Void>() {
        private final Button viewBtn = new Button("View");
        private final Button cancelBtn = new Button("Cancel");
        private final Button prescriptionBtn = new Button("View Prescription");

        {
          viewBtn.getStyleClass().add("table-btn");
          cancelBtn.getStyleClass().add("table-btn");
          prescriptionBtn.getStyleClass().add("table-btn");

          viewBtn.setOnAction(event -> {
            Appointment appointment = getTableView().getItems().get(getIndex());
            viewAppointment(appointment);
          });

          cancelBtn.setOnAction(event -> {
            Appointment appointment = getTableView().getItems().get(getIndex());
            cancelAppointment(appointment);
          });

          prescriptionBtn.setOnAction(event -> {
            Appointment appointment = getTableView().getItems().get(getIndex());
            viewPrescriptionForAppointment(appointment);
          });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
          super.updateItem(item, empty);
          if (empty) {
            setGraphic(null);
          } else {
            Appointment appointment = getTableView().getItems().get(getIndex());

            if ("SCHEDULED".equals(appointment.getStatus())) {
              HBox buttons = new HBox(5, viewBtn, cancelBtn);
              setGraphic(buttons);
            } else if ("CONVERTED".equals(appointment.getStatus())) {
              // For converted appointments, show View and View Prescription buttons
              HBox buttons = new HBox(5, viewBtn, prescriptionBtn);
              setGraphic(buttons);
            } else {
              setGraphic(viewBtn);
            }
          }
        }
      };
    });
  }

  // New method to view prescription associated with a converted appointment
  private void viewPrescriptionForAppointment(Appointment appointment) {
    try {
      // Find the consultation ID from the appointment ID
      int consultationId = appointmentService.findConsultationIdFromAppointment(appointment.getId());

      if (consultationId > 0) {
        // Load and open the prescription view
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/prescription_detail.fxml"));
        Parent root = loader.load();

        PrescriptionDetailController controller = loader.getController();
        controller.initDataByConsultationId(consultationId);

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Prescription Details");
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        stage.setScene(scene);
        stage.showAndWait();
      } else {
        AlertHelper.showWarningAlert("No Prescription", "No prescription found for this appointment yet.");
      }
    } catch (SQLException | IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not load prescription: " + e.getMessage());
    }
  }

  private void loadAppointments() {
    try {
      List<Appointment> appointments = appointmentService.getAppointmentsForPatient(currentPatientId);
      appointmentsList.setAll(appointments);
      appointmentsTable.setItems(appointmentsList);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to load appointments: " + e.getMessage());
    }
  }

  @FXML
  private void handleSearch() {
    try {
      LocalDate date = datePicker.getValue();
      String status = "All".equals(statusFilter.getValue()) ? null : statusFilter.getValue();

      List<Appointment> appointments = appointmentService.searchAppointments(currentPatientId, date, status);

      appointmentsList.setAll(appointments);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Search Error", "Failed to search appointments: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    datePicker.setValue(null);
    statusFilter.setValue("All");
    loadAppointments();
  }

  @FXML
  private void handleRefresh() {
    loadAppointments();
  }

  @FXML
  private void handleNewAppointment() {
    try {
      // Check if patient already has an active appointment
      if (appointmentService.hasActiveAppointment(currentPatientId)) {
        // Get the active appointment details for better user feedback
        Appointment activeAppointment = appointmentService.getActiveAppointment(currentPatientId);

        if (activeAppointment != null) {
          String doctorName = activeAppointment.getDoctorFirstName() + " " + activeAppointment.getDoctorLastName();
          String appointmentDate = activeAppointment.getAppointmentTime()
              .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

          AlertHelper.showWarningAlert("Cannot Create New Appointment",
              "You already have a scheduled appointment with Dr. " + doctorName + " on " + appointmentDate + ".\n\n"
                  + "Please complete or cancel your existing appointment before creating a new one.");
        } else {
          AlertHelper.showWarningAlert("Cannot Create New Appointment",
              "You already have a scheduled appointment. Please complete or cancel "
                  + "your existing appointment before creating a new one.");
        }
        return;
      }

      // If no active appointments, proceed with creating a new one
      openAppointmentDetail(null);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to check appointment status: " + e.getMessage());
    }
  }

  private void viewAppointment(Appointment appointment) {
    openAppointmentDetail(appointment);
  }

  private void cancelAppointment(Appointment appointment) {
    boolean confirm = AlertHelper.showConfirmationAlert("Cancel Appointment",
        "Are you sure you want to cancel this appointment? This action cannot be undone.");

    if (confirm) {
      try {
        appointmentService.updateAppointmentStatus(appointment.getId(), "CANCELLED");
        AlertHelper.showInformationAlert("Success", "Appointment has been cancelled.");
        loadAppointments();
      } catch (SQLException e) {
        e.printStackTrace();
        AlertHelper.showErrorAlert("Error", "Failed to cancel appointment: " + e.getMessage());
      }
    }
  }

  private void openAppointmentDetail(Appointment appointment) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/appointment_detail.fxml"));
      Parent root = loader.load();

      // Apply the application stylesheet
      root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

      AppointmentDetailController controller = loader.getController();
      if (appointment != null) {
        controller.initForView(appointment);
      } else {
        controller.initForNew(currentPatientId);
      }

      controller.setOnSaveHandler(() -> {
        loadAppointments();
      });

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle(appointment == null ? "New Appointment" : "View Appointment");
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