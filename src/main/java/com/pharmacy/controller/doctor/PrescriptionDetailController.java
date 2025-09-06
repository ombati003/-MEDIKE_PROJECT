package com.pharmacy.controller.doctor;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.Patient;
import com.pharmacy.model.doctor.Prescription;
import com.pharmacy.service.PatientService;
import com.pharmacy.service.doctor.PrescriptionDetail;
import com.pharmacy.service.doctor.PrescriptionService;
import com.pharmacy.util.AlertHelper;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class PrescriptionDetailController implements Initializable {

    @FXML private Label titleLabel;
    @FXML private Label prescriptionIdLabel;
    @FXML private ComboBox<Patient> patientComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TableView<PrescriptionDetail> medicationsTable;
    @FXML private TableColumn<PrescriptionDetail, String> medicineNameColumn;
    @FXML private TableColumn<PrescriptionDetail, String> dosageColumn;
    @FXML private TableColumn<PrescriptionDetail, String> durationColumn;
    @FXML private TableColumn<PrescriptionDetail, String> instructionsColumn;
    @FXML private TableColumn<PrescriptionDetail, Void> medicineActionsColumn;
    @FXML private TextArea notesTextArea;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    private Prescription prescription;
    private PrescriptionService prescriptionService;
    private PatientService patientService;
    private boolean isViewOnly = false;
    private boolean isNewPrescription = false;
    private int doctorId;
    private Runnable onSaveHandler;
    
    private ObservableList<PrescriptionDetail> medicationsList = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        prescriptionService = new PrescriptionService();
        patientService = new PatientService();
        
        // Configure status options
        statusComboBox.setItems(FXCollections.observableArrayList(
            "ACTIVE", "FILLED", "EXPIRED"
        ));
        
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
        
        // Configure table columns
        medicineNameColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(cellData.getValue().getMedicineName());
        });
        
        dosageColumn.setCellValueFactory(new PropertyValueFactory<>("dosage"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));
        instructionsColumn.setCellValueFactory(new PropertyValueFactory<>("instructions"));
        
        setupMedicineActionsColumn();
        
        // Load patients for doctor
        loadPatients();
        
        medicationsTable.setItems(medicationsList);
    }
    
    public void initForView(Prescription prescription) {
        this.prescription = prescription;
        this.isViewOnly = true;
        
        titleLabel.setText("View Prescription");
        prescriptionIdLabel.setText("ID: " + prescription.getPrescriptionId());
        
        // Disable editable fields
        patientComboBox.setDisable(true);
        statusComboBox.setDisable(true);
        notesTextArea.setEditable(false);
        
        // Hide action buttons
        saveButton.setVisible(false);
        
        // Find the patient in the combobox
        findAndSelectPatient(prescription.getPatientId());
        
        statusComboBox.setValue(prescription.getStatus());
        notesTextArea.setText(prescription.getNotes());
        
        // Load prescription details
        loadPrescriptionDetails();
    }
    
    public void initForEdit(Prescription prescription) {
        this.prescription = prescription;
        this.doctorId = prescription.getDoctorId();
        this.isNewPrescription = false;
        
        titleLabel.setText("Edit Prescription");
        prescriptionIdLabel.setText("ID: " + prescription.getPrescriptionId());
        
        // Find the patient in the combobox
        findAndSelectPatient(prescription.getPatientId());
        
        statusComboBox.setValue(prescription.getStatus());
        notesTextArea.setText(prescription.getNotes());
        
        // Load prescription details
        loadPrescriptionDetails();
    }
    
    public void initForNew(int doctorId) {
        this.doctorId = doctorId;
        this.isNewPrescription = true;
        this.prescription = new Prescription();
        
        titleLabel.setText("New Prescription");
        prescriptionIdLabel.setText("");
        
        // Set default values
        statusComboBox.setValue("ACTIVE");
    }
    
    private void findAndSelectPatient(int patientId) {
        for (Patient patient : patientComboBox.getItems()) {
            if (patient.getId() == patientId) {
                patientComboBox.setValue(patient);
                break;
            }
        }
    }
    
    private void loadPatients() {
        try {
            List<Patient> patients = patientService.getAllPatients();
            patientComboBox.setItems(FXCollections.observableArrayList(patients));
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not load patients: " + e.getMessage());
        }
    }
    
    private void loadPrescriptionDetails() {
        try {
            List<PrescriptionDetail> details = prescriptionService.getPrescriptionDetails(prescription.getPrescriptionId());
            medicationsList.setAll(details);
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not load prescription details: " + e.getMessage());
        }
    }
    
    private void setupMedicineActionsColumn() {
        medicineActionsColumn.setCellFactory(col -> {
            return new TableCell<PrescriptionDetail, Void>() {
                private final Button removeBtn = new Button("Remove");
                
                {
                    removeBtn.getStyleClass().add("table-btn");
                    
                    removeBtn.setOnAction(event -> {
                        if (!isViewOnly) {
                            PrescriptionDetail detail = getTableView().getItems().get(getIndex());
                            medicationsList.remove(detail);
                        }
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || isViewOnly) {
                        setGraphic(null);
                    } else {
                        setGraphic(removeBtn);
                    }
                }
            };
        });
    }
    
    public void setOnSaveHandler(Runnable handler) {
        this.onSaveHandler = handler;
    }
    
    @FXML
    private void handleAddMedication() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/doctor/add_medication.fxml"));
            Parent root = loader.load();
            
            // Apply the application stylesheet
            root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            
            AddMedicationController controller = loader.getController();
            controller.setOnAddHandler(detail -> {
                medicationsList.add(detail);
            });
            
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Add Medication");
            stage.setMinWidth(500);
            stage.setMinHeight(400);
            
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not open add medication form: " + e.getMessage());
        }
    }
    
    @FXML
private void handleSave() {
    if (!validateInputs()) {
        return;
    }
    
    try {
        Patient selectedPatient = patientComboBox.getValue();
        String status = statusComboBox.getValue();
        String notes = notesTextArea.getText();
        
        if (isNewPrescription) {
            // Create new prescription
            Prescription newPrescription = new Prescription();
            newPrescription.setPatientId(selectedPatient.getId());
            newPrescription.setDoctorId(doctorId);
            newPrescription.setIssueDate(LocalDateTime.now());
            newPrescription.setStatus(status);
            newPrescription.setNotes(notes);
            // If this prescription is associated with a consultation, set it
            if (prescription.getConsultationId() > 0) {
                newPrescription.setConsultationId(prescription.getConsultationId());
            }
            
            int prescriptionId = prescriptionService.createPrescription(newPrescription);
            newPrescription.setPrescriptionId(prescriptionId);
            
            // Save prescription details
            for (PrescriptionDetail detail : medicationsList) {
                detail.setPrescriptionId(prescriptionId);
                prescriptionService.addPrescriptionDetail(detail);
            }
            
            AlertHelper.showInformationAlert("Success", "Prescription created successfully.");
        } else {
            // Update existing prescription
            prescription.setPatientId(selectedPatient.getId());
            prescription.setStatus(status);
            prescription.setNotes(notes);
            // ConsultationId is preserved from the original prescription object
            
            prescriptionService.updatePrescription(prescription);
            
            // First delete existing details
            prescriptionService.deletePrescriptionDetails(prescription.getPrescriptionId());
            
            // Then save new details
            for (PrescriptionDetail detail : medicationsList) {
                detail.setPrescriptionId(prescription.getPrescriptionId());
                prescriptionService.addPrescriptionDetail(detail);
            }
            
            AlertHelper.showInformationAlert("Success", "Prescription updated successfully.");
        }
        
        if (onSaveHandler != null) {
            onSaveHandler.run();
        }
        
        ((Stage) saveButton.getScene().getWindow()).close();
    } catch (SQLException e) {
        e.printStackTrace();
        AlertHelper.showErrorAlert("Error", "Could not save prescription: " + e.getMessage());
    }
}
    
    @FXML
    private void handleCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }
    
    private boolean validateInputs() {
        if (patientComboBox.getValue() == null) {
            AlertHelper.showWarningAlert("Validation Error", "Please select a patient.");
            return false;
        }
        
        if (statusComboBox.getValue() == null) {
            AlertHelper.showWarningAlert("Validation Error", "Please select a status.");
            return false;
        }
        
        if (medicationsList.isEmpty()) {
            AlertHelper.showWarningAlert("Validation Error", "Please add at least one medication.");
            return false;
        }
        
        return true;
    }
}