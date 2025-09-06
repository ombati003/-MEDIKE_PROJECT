package com.pharmacy.controller.doctor;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.Patient;
import com.pharmacy.model.doctor.Consultation;
import com.pharmacy.model.doctor.Prescription;
import com.pharmacy.service.PatientService;
import com.pharmacy.service.doctor.ConsultationService;
import com.pharmacy.service.doctor.PrescriptionService;
import com.pharmacy.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PatientHistoryController implements Initializable {

    @FXML private Label patientNameLabel;
    
    @FXML private TableView<Consultation> consultationsTable;
    @FXML private TableColumn<Consultation, String> consultDateColumn;
    @FXML private TableColumn<Consultation, String> consultReasonColumn;
    @FXML private TableColumn<Consultation, String> consultStatusColumn;
    @FXML private TableColumn<Consultation, String> consultNotesColumn;
    
    @FXML private TableView<Prescription> prescriptionsTable;
    @FXML private TableColumn<Prescription, String> prescDateColumn;
    @FXML private TableColumn<Prescription, String> prescStatusColumn;
    @FXML private TableColumn<Prescription, String> prescNotesColumn;
    @FXML private TableColumn<Prescription, Void> prescActionsColumn;
    
    private int patientId;
    private int doctorId;
    private Patient patient;
    
    private ConsultationService consultationService;
    private PrescriptionService prescriptionService;
    private PatientService patientService;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        consultationService = new ConsultationService();
        prescriptionService = new PrescriptionService();
        patientService = new PatientService();
        
        // Configure consultation table
        consultDateColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(
                cellData.getValue().getAppointmentTime().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                )
            );
        });
        
        consultReasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));
        consultStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        consultNotesColumn.setCellValueFactory(new PropertyValueFactory<>("notes"));
        
        // Configure prescription table
        prescDateColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(
                cellData.getValue().getIssueDate().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd")
                )
            );
        });
        
        prescStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        prescNotesColumn.setCellValueFactory(new PropertyValueFactory<>("notes"));
        
        setupPrescriptionActions();
    }
    
    public void initData(int patientId, int doctorId) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        
        try {
            // Load patient details
            patient = patientService.getPatientById(patientId);
            if (patient != null) {
                patientNameLabel.setText("History for " + patient.getFirstName() + " " + patient.getLastName());
            }
            
            // Load consultations
            List<Consultation> consultations = consultationService.getConsultationsForPatient(patientId, doctorId);
            consultationsTable.setItems(FXCollections.observableArrayList(consultations));
            
            // Load prescriptions
            List<Prescription> prescriptions = prescriptionService.getPrescriptionsForPatient(patientId, doctorId);
            prescriptionsTable.setItems(FXCollections.observableArrayList(prescriptions));
            
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Failed to load patient history: " + e.getMessage());
        }
    }
    
    private void setupPrescriptionActions() {
        prescActionsColumn.setCellFactory(col -> {
            return new TableCell<Prescription, Void>() {
                private final Button viewBtn = new Button("View");
                
                {
                    viewBtn.getStyleClass().add("table-btn");
                    
                    viewBtn.setOnAction(event -> {
                        Prescription prescription = getTableView().getItems().get(getIndex());
                        viewPrescriptionDetails(prescription);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        setGraphic(viewBtn);
                    }
                }
            };
        });
    }
    
    private void viewPrescriptionDetails(Prescription prescription) {
        // For now, just show basic details
        AlertHelper.showInformationAlert("Prescription Details", 
            "Prescription ID: " + prescription.getPrescriptionId() + "\n" +
            "Issue Date: " + prescription.getIssueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "\n" +
            "Status: " + prescription.getStatus() + "\n" +
            "Notes: " + prescription.getNotes()
        );
    }
    
    @FXML
    private void handleNewConsultation() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/doctor/consultation_detail.fxml"));
            Parent root = loader.load();
            
            // Apply the application stylesheet
            root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            
            ConsultationDetailController controller = loader.getController();
            controller.initNewConsultation(doctorId);
            
            // Pre-select the patient
            controller.setSelectedPatient(patient);
            
            controller.setOnSaveHandler(() -> {
                try {
                    // Refresh consultations
                    List<Consultation> consultations = consultationService.getConsultationsForPatient(patientId, doctorId);
                    consultationsTable.setItems(FXCollections.observableArrayList(consultations));
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            });
            
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("New Consultation");
            stage.setMinWidth(600);
            stage.setMinHeight(500);
            
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not open consultation form: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleClose() {
        ((Stage) patientNameLabel.getScene().getWindow()).close();
    }
}