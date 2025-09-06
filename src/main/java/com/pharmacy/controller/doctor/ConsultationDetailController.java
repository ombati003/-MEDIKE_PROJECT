package com.pharmacy.controller.doctor;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.Patient;
import com.pharmacy.model.doctor.Consultation;
import com.pharmacy.service.PatientService;
import com.pharmacy.service.doctor.ConsultationService;
import com.pharmacy.service.doctor.DoctorPatientService;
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

public class ConsultationDetailController implements Initializable {

  @FXML
  private Label titleLabel;
  @FXML
  private Label consultationIdLabel;
  @FXML
  private ComboBox<Patient> patientComboBox;
  @FXML
  private DatePicker datePicker;
  @FXML
  private TextField timeField;
  @FXML
  private TextField reasonField;
  @FXML
  private ComboBox<String> statusComboBox;
  @FXML
  private Label patientHistoryLink;
  @FXML
  private TextArea notesTextArea;
  @FXML
  private Button createPrescriptionButton;
  @FXML
  private Button saveButton;

  private Consultation consultation;
  private ConsultationService consultationService;
  private PatientService patientService;
  private DoctorPatientService doctorPatientService;
  private boolean isNewConsultation = false;
  private int doctorId;
  private Runnable onSaveHandler;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    consultationService = new ConsultationService();
    patientService = new PatientService();
    doctorPatientService = new DoctorPatientService();

    // Configure status options
    statusComboBox.setItems(FXCollections.observableArrayList("SCHEDULED", "COMPLETED", "CANCELLED", "PENDING"));

    // Configure patient combobox display
    patientComboBox.setConverter(new StringConverter<Patient>() {
      @Override
      public String toString(Patient patient) {
        return patient == null ? "" : patient.getFirstName() + " " + patient.getLastName();
      }

      @Override
      public Patient fromString(String string) {
        return null; // Not needed for ComboBox
      }
    });
  }

  public void initData(Consultation consultation) {
    this.consultation = consultation;
    this.doctorId = consultation.getDoctorId();
    this.isNewConsultation = false;

    titleLabel.setText("Edit Consultation");
    consultationIdLabel.setText("ID: " + consultation.getConsultationId());

    // Load patients for doctor first, then set the selected patient
    loadPatientsForDoctor();

    // Find the patient in the combobox
    for (Patient patient : patientComboBox.getItems()) {
      if (patient.getId() == consultation.getPatientId()) {
        patientComboBox.setValue(patient);
        break;
      }
    }

    LocalDateTime appointmentTime = consultation.getAppointmentTime();
    datePicker.setValue(appointmentTime.toLocalDate());
    timeField.setText(appointmentTime.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));

    reasonField.setText(consultation.getReason());
    statusComboBox.setValue(consultation.getStatus());
    notesTextArea.setText(consultation.getNotes());

    // Enable prescription button only if consultation is completed
    createPrescriptionButton.setDisable(!"COMPLETED".equals(consultation.getStatus()));
  }

  public void initNewConsultation(int doctorId) {
    this.doctorId = doctorId;
    this.isNewConsultation = true;
    this.consultation = new Consultation();

    titleLabel.setText("New Consultation");
    consultationIdLabel.setText("");

    // Load patients for the doctor
    loadPatientsForDoctor();

    // Set default values
    datePicker.setValue(LocalDate.now());
    timeField.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
    statusComboBox.setValue("SCHEDULED");

    // Hide prescription button for new consultations
    createPrescriptionButton.setVisible(false);
  }

  public void setOnSaveHandler(Runnable handler) {
    this.onSaveHandler = handler;
  }

  public void setSelectedPatient(Patient patient) {
    if (patient != null && patientComboBox != null) {
      patientComboBox.setValue(patient);
    }
  }

  private void loadPatientsForDoctor() {
    try {
      // Try to load only patients for this doctor first
      List<Patient> patients = doctorPatientService.getPatientsForDoctor(doctorId);

      // If no patients found for this doctor, load all patients as fallback
      if (patients.isEmpty()) {
        patients = patientService.getAllPatients();
      }

      patientComboBox.setItems(FXCollections.observableArrayList(patients));
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not load patients: " + e.getMessage());

      // Attempt to load all patients as fallback
      try {
        List<Patient> allPatients = patientService.getAllPatients();
        patientComboBox.setItems(FXCollections.observableArrayList(allPatients));
      } catch (SQLException ex) {
        ex.printStackTrace();
        AlertHelper.showErrorAlert("Error", "Failed to load any patients: " + ex.getMessage());
      }
    }
  }

  @FXML
  private void handleViewPatientHistory() {
    Patient selectedPatient = patientComboBox.getValue();
    if (selectedPatient == null) {
      AlertHelper.showWarningAlert("Warning", "Please select a patient first.");
      return;
    }

    // This should be replaced with actual patient history view functionality
    AlertHelper.showInformationAlert("Patient History",
        "Patient history for " + selectedPatient.getFirstName() + " " + selectedPatient.getLastName());
  }

  @FXML
  private void handleCreatePrescription() {
    if (consultation != null && consultation.getConsultationId() > 0) {
      // Close this window
      ((Stage) saveButton.getScene().getWindow()).close();

      // Create prescription (this would be handled by the parent controller)
      // This is just a placeholder - actual implementation in ConsultationsController
    }
  }

  @FXML
  private void handleSave() {
    if (!validateInputs()) {
      return;
    }

    try {
      Patient selectedPatient = patientComboBox.getValue();
      LocalDate date = datePicker.getValue();
      LocalTime time = LocalTime.parse(timeField.getText(), DateTimeFormatter.ofPattern("HH:mm"));
      LocalDateTime appointmentTime = LocalDateTime.of(date, time);
      String reason = reasonField.getText();
      String status = statusComboBox.getValue();
      String notes = notesTextArea.getText();

      if (isNewConsultation) {
        // Create new consultation
        Consultation newConsultation = new Consultation();
        newConsultation.setPatientId(selectedPatient.getId());
        newConsultation.setDoctorId(doctorId);
        newConsultation.setAppointmentTime(appointmentTime);
        newConsultation.setReason(reason);
        newConsultation.setStatus(status);
        newConsultation.setNotes(notes);

        consultationService.createConsultation(newConsultation);
        AlertHelper.showInformationAlert("Success", "Consultation created successfully.");
      } else {
        // Update existing consultation
        consultation.setPatientId(selectedPatient.getId());
        consultation.setAppointmentTime(appointmentTime);
        consultation.setReason(reason);
        consultation.setStatus(status);
        consultation.setNotes(notes);

        consultationService.updateConsultation(consultation);
        AlertHelper.showInformationAlert("Success", "Consultation updated successfully.");
      }

      if (onSaveHandler != null) {
        onSaveHandler.run();
      }

      ((Stage) saveButton.getScene().getWindow()).close();
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not save consultation: " + e.getMessage());
    }
  }

  @FXML
  private void handleCancel() {
    ((Stage) saveButton.getScene().getWindow()).close();
  }

  private boolean validateInputs() {
    if (patientComboBox.getValue() == null) {
      AlertHelper.showWarningAlert("Validation Error", "Please select a patient.");
      return false;
    }

    if (datePicker.getValue() == null) {
      AlertHelper.showWarningAlert("Validation Error", "Please select a date.");
      return false;
    }

    if (!ValidationHelper.isValidTimeFormat(timeField.getText())) {
      AlertHelper.showWarningAlert("Validation Error", "Please enter a valid time in HH:MM format.");
      return false;
    }

    if (reasonField.getText().isEmpty()) {
      AlertHelper.showWarningAlert("Validation Error", "Please enter a reason for the consultation.");
      return false;
    }

    if (statusComboBox.getValue() == null) {
      AlertHelper.showWarningAlert("Validation Error", "Please select a status.");
      return false;
    }

    return true;
  }
}