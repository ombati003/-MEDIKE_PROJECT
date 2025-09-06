package com.pharmacy.controller.doctor;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.doctor.Prescription;
import com.pharmacy.service.doctor.PrescriptionService;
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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PrescriptionsController implements Initializable {

    @FXML private TableView<Prescription> prescriptionsTable;
    @FXML private TableColumn<Prescription, Integer> idColumn;
    @FXML private TableColumn<Prescription, String> patientColumn;
    @FXML private TableColumn<Prescription, String> dateColumn;
    @FXML private TableColumn<Prescription, String> statusColumn;
    @FXML private TableColumn<Prescription, String> notesColumn;
    @FXML private TableColumn<Prescription, Void> actionsColumn;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TextField searchField;
    
    private PrescriptionService prescriptionService;
    private ObservableList<Prescription> prescriptionsList = FXCollections.observableArrayList();
    private int currentDoctorId;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        prescriptionService = new PrescriptionService();
        currentDoctorId = SessionManager.getCurrentUser().getId();
        
        // Initialize status filter options
        statusFilter.setItems(FXCollections.observableArrayList(
            "All", "ACTIVE", "FILLED", "EXPIRED"
        ));
        statusFilter.setValue("All");
        
        // Configure table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("prescriptionId"));
        
        patientColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(cellData.getValue().getPatientName());
        });
        
        dateColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(
                cellData.getValue().getIssueDate().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd")
                )
            );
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
                private final Button editBtn = new Button("Edit");
                private final Button cancelBtn = new Button("Cancel");
                
                {
                    viewBtn.getStyleClass().add("table-btn");
                    editBtn.getStyleClass().add("table-btn");
                    cancelBtn.getStyleClass().add("table-btn");
                    
                    viewBtn.setOnAction(event -> {
                        Prescription prescription = getTableView().getItems().get(getIndex());
                        viewPrescription(prescription);
                    });
                    
                    editBtn.setOnAction(event -> {
                        Prescription prescription = getTableView().getItems().get(getIndex());
                        editPrescription(prescription);
                    });
                    
                    cancelBtn.setOnAction(event -> {
                        Prescription prescription = getTableView().getItems().get(getIndex());
                        cancelPrescription(prescription);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        Prescription prescription = getTableView().getItems().get(getIndex());
                        
                        if ("ACTIVE".equals(prescription.getStatus())) {
                            HBox buttons = new HBox(5, viewBtn, editBtn, cancelBtn);
                            setGraphic(buttons);
                        } else {
                            // Only allow viewing if not active
                            setGraphic(viewBtn);
                        }
                    }
                }
            };
        });
    }
    
    private void loadPrescriptions() {
        try {
            List<Prescription> prescriptions = prescriptionService.getPrescriptionsForDoctor(currentDoctorId);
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
                currentDoctorId, searchTerm, status
            );
            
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
    
    @FXML
    private void handleNewPrescription() {
        openPrescriptionDetail(null);
    }
    
    private void viewPrescription(Prescription prescription) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/doctor/prescription_detail.fxml"));
            Parent root = loader.load();
            
            // Apply the application stylesheet
            root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            
            PrescriptionDetailController controller = loader.getController();
            controller.initForView(prescription);
            
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("View Prescription");
            stage.setMinWidth(800);
            stage.setMinHeight(600);
            
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not open prescription details: " + e.getMessage());
        }
    }
    
    private void editPrescription(Prescription prescription) {
        openPrescriptionDetail(prescription);
    }
    
    private void cancelPrescription(Prescription prescription) {
        boolean confirm = AlertHelper.showConfirmationAlert(
            "Cancel Prescription", 
            "Are you sure you want to cancel this prescription? This action cannot be undone."
        );
        
        if (confirm) {
            try {
                prescriptionService.updatePrescriptionStatus(prescription.getPrescriptionId(), "EXPIRED");
                AlertHelper.showInformationAlert("Success", "Prescription has been cancelled.");
                loadPrescriptions();
            } catch (SQLException e) {
                e.printStackTrace();
                AlertHelper.showErrorAlert("Error", "Failed to cancel prescription: " + e.getMessage());
            }
        }
    }
    
    private void openPrescriptionDetail(Prescription prescription) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/doctor/prescription_detail.fxml"));
            Parent root = loader.load();
            
            // Apply the application stylesheet
            root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            
            PrescriptionDetailController controller = loader.getController();
            if (prescription != null) {
                controller.initForEdit(prescription);
            } else {
                controller.initForNew(currentDoctorId);
            }
            
            controller.setOnSaveHandler(() -> {
                loadPrescriptions();
            });
            
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(prescription == null ? "New Prescription" : "Edit Prescription");
            stage.setMinWidth(800);
            stage.setMinHeight(600);
            
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not open prescription form: " + e.getMessage());
        }
    }
}