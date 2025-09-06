package com.pharmacy.controller.patient;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.Doctor;
import com.pharmacy.service.patient.Appointment;
import com.pharmacy.service.patient.AppointmentService;
import com.pharmacy.service.patient.DoctorService;
import com.pharmacy.util.AlertHelper;
import com.pharmacy.util.ValidationHelper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class AppointmentDetailController implements Initializable {

  @FXML
  private Label titleLabel;
  @FXML
  private Label appointmentIdLabel;
  @FXML
  private ComboBox<Doctor> doctorComboBox;
  @FXML
  private DatePicker datePicker;
  @FXML
  private TextField timeField;
  @FXML
  private TextField reasonField;
  @FXML
  private TextArea notesTextArea;
  @FXML
  private Button saveButton;
  @FXML
  private Button cancelButton;

  private AppointmentService appointmentService;
  private DoctorService doctorService;
  private boolean isNewAppointment = false;
  private int patientId;
  private Runnable onSaveHandler;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    appointmentService = new AppointmentService();
    doctorService = new DoctorService();

    // Configure doctor combobox display
    doctorComboBox.setConverter(new StringConverter<Doctor>() {
      @Override
      public String toString(Doctor doctor) {
        return doctor == null ? ""
            : doctor.getFirstName() + " " + doctor.getLastName() + " (" + doctor.getSpecialty() + ")";
      }

      @Override
      public Doctor fromString(String string) {
        return null; // Not needed for ComboBox
      }
    });

    // Load doctors
    loadDoctors();
  }

  public void initForView(Appointment appointment) {
    titleLabel.setText("View Appointment");
    appointmentIdLabel.setText("ID: " + appointment.getId());

    // Disable editable fields
    doctorComboBox.setDisable(true);
    datePicker.setDisable(true);
    timeField.setDisable(true);
    reasonField.setDisable(true);
    notesTextArea.setDisable(true);

    // Hide save button
    saveButton.setVisible(false);

    // Find the doctor in the combobox
    findAndSelectDoctor(appointment.getDoctorId());

    LocalDateTime appointmentTime = appointment.getAppointmentTime();
    datePicker.setValue(appointmentTime.toLocalDate());
    timeField.setText(appointmentTime.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));

    reasonField.setText(appointment.getReason());
    notesTextArea.setText(appointment.getNotes());
  }

  public void initForNew(int patientId) {
    // Enhanced validation for patient ID
    try {
      // Verify that the patient ID is valid and has a corresponding user ID
      int userId = appointmentService.getUserIdFromPatientId(patientId);
      if (userId == -1) {
        // Show a more informative error
        AlertHelper.showErrorAlert("Error",
            "Invalid patient ID: " + patientId + ". Please contact system administrator.");
        return;
      }

      this.patientId = patientId;
      this.isNewAppointment = true;

      titleLabel.setText("New Appointment");
      appointmentIdLabel.setText("");

      // Set default values
      datePicker.setValue(LocalDate.now());
      timeField.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Database Error", "Could not validate patient information: " + e.getMessage());
    }
  }

  void findAndSelectDoctor(int doctorId) {
    for (Doctor doctor : doctorComboBox.getItems()) {
      if (doctor.getId() == doctorId) {
        doctorComboBox.setValue(doctor);
        break;
      }
    }
  }

  private void loadDoctors() {
    try {
      List<Doctor> doctors = doctorService.getAllDoctors();
      doctorComboBox.setItems(FXCollections.observableArrayList(doctors));
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not load doctors: " + e.getMessage());
    }
  }

  public void setOnSaveHandler(Runnable handler) {
    this.onSaveHandler = handler;
  }

  @FXML
  private void handleSave() {
    if (!validateInputs()) {
      return;
    }

    try {
      Doctor selectedDoctor = doctorComboBox.getValue();
      LocalDate date = datePicker.getValue();
      LocalTime time = LocalTime.parse(timeField.getText(), DateTimeFormatter.ofPattern("HH:mm"));
      LocalDateTime appointmentTime = LocalDateTime.of(date, time);
      String reason = reasonField.getText();
      String notes = notesTextArea.getText();

      if (isNewAppointment) {
        // Create new appointment
        Appointment newAppointment = new Appointment();
        newAppointment.setPatientId(patientId);
        newAppointment.setDoctorId(selectedDoctor.getId());
        newAppointment.setAppointmentTime(appointmentTime);
        newAppointment.setReason(reason);
        newAppointment.setNotes(notes);
        newAppointment.setStatus("SCHEDULED");

        appointmentService.createAppointment(newAppointment);
        AlertHelper.showInformationAlert("Success", "Appointment created successfully.");
      }

      if (onSaveHandler != null) {
        onSaveHandler.run();
      }

      ((Stage) saveButton.getScene().getWindow()).close();
    } catch (SQLException e) {
      e.printStackTrace();
      // More detailed error handling
      String errorMessage = "Could not save appointment: " + e.getMessage();
      AlertHelper.showErrorAlert("Error", errorMessage);
    }
  }

  @FXML
  private void handleCancel() {
    ((Stage) cancelButton.getScene().getWindow()).close();
  }

  private boolean validateInputs() {
    if (doctorComboBox.getValue() == null) {
      AlertHelper.showWarningAlert("Validation Error", "Please select a doctor.");
      return false;
    }

    if (datePicker.getValue() == null) {
      AlertHelper.showWarningAlert("Validation Error", "Please select a date.");
      return false;
    }

    if (datePicker.getValue().isBefore(LocalDate.now())) {
      AlertHelper.showWarningAlert("Validation Error", "Appointment date cannot be in the past.");
      return false;
    }

    if (!ValidationHelper.isValidTimeFormat(timeField.getText())) {
      AlertHelper.showWarningAlert("Validation Error", "Please enter a valid time in HH:MM format.");
      return false;
    }

    if (reasonField.getText().isEmpty()) {
      AlertHelper.showWarningAlert("Validation Error", "Please enter a reason for the appointment.");
      return false;
    }

    return true;
  }
}