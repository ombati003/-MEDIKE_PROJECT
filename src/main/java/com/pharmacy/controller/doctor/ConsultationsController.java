package com.pharmacy.controller.doctor;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.doctor.Consultation;
import com.pharmacy.model.doctor.Appointment;
import com.pharmacy.service.doctor.ConsultationService;
import com.pharmacy.service.doctor.AppointmentService;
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ConsultationsController implements Initializable {

    @FXML
    private TableView<Consultation> consultationsTable;
    @FXML
    private TableColumn<Consultation, Integer> idColumn;
    @FXML
    private TableColumn<Consultation, String> patientColumn;
    @FXML
    private TableColumn<Consultation, String> dateColumn;
    @FXML
    private TableColumn<Consultation, String> reasonColumn;
    @FXML
    private TableColumn<Consultation, String> statusColumn;
    @FXML
    private TableColumn<Consultation, Void> actionsColumn;
    @FXML
    private DatePicker datePicker;
    @FXML
    private ComboBox<String> statusFilter;
    @FXML
    private TextField searchField;
    @FXML
    private TableView<Appointment> appointmentsTable;
    @FXML
    private TableColumn<Appointment, Integer> apptIdColumn;
    @FXML
    private TableColumn<Appointment, String> apptPatientColumn;
    @FXML
    private TableColumn<Appointment, String> apptDateColumn;
    @FXML
    private TableColumn<Appointment, String> apptReasonColumn;
    @FXML
    private TableColumn<Appointment, String> apptStatusColumn;
    @FXML
    private TableColumn<Appointment, Void> apptActionsColumn;

    private ConsultationService consultationService;
    private AppointmentService appointmentService;
    private ObservableList<Consultation> consultationsList = FXCollections.observableArrayList();
    private ObservableList<Appointment> appointmentsList = FXCollections.observableArrayList();
    private int currentDoctorId;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        consultationService = new ConsultationService();
        appointmentService = new AppointmentService();
        currentDoctorId = SessionManager.getCurrentUser().getId();

        System.out.println("Current doctor ID: " + currentDoctorId);

        // Initialize status filter options
        statusFilter
                .setItems(FXCollections.observableArrayList("All", "SCHEDULED", "COMPLETED", "CANCELLED", "PENDING"));
        statusFilter.setValue("All");

        // Configure consultation table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("consultationId"));

        patientColumn.setCellValueFactory(cellData -> {
            String fullName = cellData.getValue().getPatientFirstName() + " "
                    + cellData.getValue().getPatientLastName();
            return new SimpleStringProperty(fullName);
        });

        dateColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(
                    cellData.getValue().getAppointmentTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        });

        reasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        setupActionsColumn();

        // Configure appointment table columns
        apptIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        apptPatientColumn.setCellValueFactory(cellData -> {
            String fullName = cellData.getValue().getPatientFirstName() + " "
                    + cellData.getValue().getPatientLastName();
            return new SimpleStringProperty(fullName);
        });

        apptDateColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(
                    cellData.getValue().getAppointmentTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        });

        apptReasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));
        apptStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        setupAppointmentActionsColumn();

        // Add listeners for filters
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> handleSearch());

        // Load initial data
        loadConsultations();
        loadAppointments();
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(col -> {
            return new TableCell<Consultation, Void>() {
                private final Button viewBtn = new Button("View");
                private final Button prescribeBtn = new Button("Prescribe");

                {
                    viewBtn.getStyleClass().add("table-btn");
                    prescribeBtn.getStyleClass().add("table-btn");

                    viewBtn.setOnAction(event -> {
                        Consultation consultation = getTableView().getItems().get(getIndex());
                        viewConsultation(consultation);
                    });

                    prescribeBtn.setOnAction(event -> {
                        Consultation consultation = getTableView().getItems().get(getIndex());
                        createPrescription(consultation);
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        Consultation consultation = getTableView().getItems().get(getIndex());

                        // Check if this consultation has already been prescribed
                        boolean isPrescribed = false;
                        try {
                            isPrescribed = hasExistingPrescription(consultation.getConsultationId());
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }

                        if (isPrescribed) {
                            // If already prescribed, show "Prescribed" text instead of a button
                            prescribeBtn.setText("Prescribed");
                            prescribeBtn.setDisable(true);
                        } else {
                            // Reset to normal state if not prescribed
                            prescribeBtn.setText("Prescribe");
                            prescribeBtn.setDisable(!"COMPLETED".equals(consultation.getStatus()));
                        }

                        HBox buttons = new HBox(5, viewBtn, prescribeBtn);
                        setGraphic(buttons);
                    }
                }
            };
        });
    }

    // Helper method to check if a consultation already has a prescription
    private boolean hasExistingPrescription(int consultationId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM prescriptions WHERE consultation_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, consultationId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    private void setupAppointmentActionsColumn() {
        apptActionsColumn.setCellFactory(col -> {
            return new TableCell<Appointment, Void>() {
                private final Button convertBtn = new Button("Convert");

                {
                    convertBtn.getStyleClass().add("table-btn");

                    convertBtn.setOnAction(event -> {
                        Appointment appointment = getTableView().getItems().get(getIndex());
                        convertToConsultation(appointment);
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        setGraphic(convertBtn);
                    }
                }
            };
        });
    }

    private void loadConsultations() {
        try {
            List<Consultation> consultations = consultationService.getConsultationsForDoctor(currentDoctorId);
            consultationsList.setAll(consultations);
            consultationsTable.setItems(consultationsList);

            System.out.println("Loaded " + consultations.size() + " consultations for doctor ID: " + currentDoctorId);
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error loading consultations", e.getMessage());
        }
    }

    private void loadAppointments() {
        try {
            List<Appointment> appointments = appointmentService.getAppointmentsForDoctor(currentDoctorId);
            appointmentsList.setAll(appointments);
            appointmentsTable.setItems(appointmentsList);

            System.out.println("Loaded " + appointments.size() + " appointments for doctor ID: " + currentDoctorId);
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error loading appointments", e.getMessage());
        }
    }

    private void convertToConsultation(Appointment appointment) {
        try {
            boolean confirm = AlertHelper.showConfirmationAlert("Convert Appointment",
                    "Are you sure you want to convert this appointment to a consultation?");

            if (confirm) {
                // This method is enhanced to properly find the patient ID
                int patientId = getPatientIdFromUserId(appointment.getPatientId());

                if (patientId > 0) {
                    Consultation consultation = consultationService
                            .createConsultationFromAppointmentWithPatientId(appointment.getId(), patientId);

                    if (consultation != null) {
                        AlertHelper.showInformationAlert("Success", "Appointment has been converted to consultation.");
                        // Refresh both tables
                        loadConsultations();
                        loadAppointments();
                    }
                } else {
                    AlertHelper.showErrorAlert("Error", "Could not find patient record for this appointment.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not convert appointment: " + e.getMessage());
        }
    }

    private int getPatientIdFromUserId(int userId) throws SQLException {
        String sql = "SELECT id FROM patients WHERE user_id = ?";
        int patientId = 0;

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    patientId = rs.getInt("id");
                    System.out.println("Found patient ID: " + patientId + " for user ID: " + userId);
                } else {
                    System.out.println("No patient found for user ID: " + userId);
                }
            }
        }

        return patientId;
    }

    @FXML
    private void handleSearch() {
        try {
            String searchTerm = searchField.getText();
            LocalDate date = datePicker.getValue();
            String status = "All".equals(statusFilter.getValue()) ? null : statusFilter.getValue();

            List<Consultation> consultations = consultationService.searchConsultations(currentDoctorId, searchTerm,
                    date, status);
            consultationsList.setAll(consultations);

            // Also search appointments
            List<Appointment> appointments = appointmentService.searchAppointments(currentDoctorId, searchTerm, date,
                    status);
            appointmentsList.setAll(appointments);
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Search Error", e.getMessage());
        }
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        datePicker.setValue(null);
        statusFilter.setValue("All");
        loadConsultations();
        loadAppointments();
    }

    @FXML
    private void handleRefresh() {
        loadConsultations();
        loadAppointments();
    }

    @FXML
    private void handleNewConsultation() {
        openConsultationDetail(null);
    }

    private void viewConsultation(Consultation consultation) {
        openConsultationDetail(consultation);
    }

    private void createPrescription(Consultation consultation) {
        try {
            // First check if this consultation already has a prescription
            if (hasExistingPrescription(consultation.getConsultationId())) {
                AlertHelper.showInformationAlert("Prescription Exists",
                        "This consultation already has a prescription created.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/doctor/create_prescription.fxml"));
            Parent root = loader.load();

            CreatePrescriptionController controller = loader.getController();
            controller.initData(consultation);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Create Prescription");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            // Refresh the table after prescribing
            loadConsultations();
        } catch (IOException | SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not load prescription form: " + e.getMessage());
        }
    }

    private void openConsultationDetail(Consultation consultation) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/doctor/consultation_detail.fxml"));
            Parent root = loader.load();

            // Apply stylesheet
            root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

            ConsultationDetailController controller = loader.getController();
            if (consultation != null) {
                controller.initData(consultation);
            } else {
                controller.initNewConsultation(currentDoctorId);
            }

            controller.setOnSaveHandler(() -> {
                loadConsultations();
            });

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(consultation == null ? "New Consultation" : "Edit Consultation");
            stage.setMinWidth(600);
            stage.setMinHeight(500);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not open consultation details: " + e.getMessage());
        }
    }
}