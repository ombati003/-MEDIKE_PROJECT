package com.pharmacy.controller.doctor;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.Medicine;
import com.pharmacy.model.doctor.Consultation;
import com.pharmacy.model.doctor.Prescription;
import com.pharmacy.service.doctor.MedicineService;
import com.pharmacy.service.doctor.PrescriptionDetail;
import com.pharmacy.service.doctor.PrescriptionService;
import com.pharmacy.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class CreatePrescriptionController implements Initializable {

    @FXML
    private Label patientLabel;
    @FXML
    private Label consultationIdLabel;
    @FXML
    private Label consultationDateLabel;
    @FXML
    private Label consultationReasonLabel;

    @FXML
    private ComboBox<Medicine> medicineComboBox;
    @FXML
    private TextField dosageField;
    @FXML
    private TextField durationField;
    @FXML
    private TextArea instructionsTextArea;
    @FXML
    private Button addMedicineButton;

    @FXML
    private TableView<PrescriptionDetail> medicinesTable;
    @FXML
    private TableColumn<PrescriptionDetail, String> medicineNameColumn;
    @FXML
    private TableColumn<PrescriptionDetail, String> dosageColumn;
    @FXML
    private TableColumn<PrescriptionDetail, String> durationColumn;
    @FXML
    private TableColumn<PrescriptionDetail, String> instructionsColumn;

    @FXML
    private TextArea notesTextArea;

    private Consultation consultation;
    private PrescriptionService prescriptionService;
    private MedicineService medicineService;
    private ObservableList<PrescriptionDetail> medicinesList = FXCollections.observableArrayList();
    private List<PrescriptionDetail> prescriptionDetails = new ArrayList<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        prescriptionService = new PrescriptionService();
        medicineService = new MedicineService();

        // Configure medicine combobox
        medicineComboBox.setConverter(new StringConverter<Medicine>() {
            @Override
            public String toString(Medicine medicine) {
                return medicine == null ? "" : medicine.getName() + " (" + medicine.getDescription() + ")";
            }

            @Override
            public Medicine fromString(String string) {
                return null; // Not needed for ComboBox
            }
        });

        // Configure table columns
        medicineNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMedicineName()));
        dosageColumn.setCellValueFactory(new PropertyValueFactory<>("dosage"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));
        instructionsColumn.setCellValueFactory(new PropertyValueFactory<>("instructions"));

        // Add column for removing items
        TableColumn<PrescriptionDetail, Void> removeColumn = new TableColumn<>("Remove");
        removeColumn.setCellFactory(col -> {
            return new TableCell<PrescriptionDetail, Void>() {
                private final Button removeBtn = new Button("Remove");

                {
                    removeBtn.getStyleClass().add("button");
                    removeBtn.getStyleClass().add("delete");

                    removeBtn.setOnAction(event -> {
                        PrescriptionDetail detail = getTableView().getItems().get(getIndex());
                        medicinesList.remove(detail);
                        prescriptionDetails.remove(detail);
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        setGraphic(removeBtn);
                    }
                }
            };
        });

        medicinesTable.getColumns().add(removeColumn);
        medicinesTable.setItems(medicinesList);

        loadMedicines();
    }

    public void initData(Consultation consultation) {
        this.consultation = consultation;

        String patientName = consultation.getPatientFirstName() + " " + consultation.getPatientLastName();
        patientLabel.setText(patientName);
        consultationIdLabel.setText("Consultation ID: " + consultation.getConsultationId());
        consultationDateLabel.setText("Date: " + consultation.getAppointmentTime().toString());
        consultationReasonLabel.setText("Reason: " + consultation.getReason());
    }

    private void loadMedicines() {
        try {
            List<Medicine> medicines = medicineService.getAllMedicines();
            medicineComboBox.setItems(FXCollections.observableArrayList(medicines));
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not load medicines: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddMedicine() {
        if (!validateMedicineInputs()) {
            return;
        }

        Medicine selectedMedicine = medicineComboBox.getValue();
        String dosage = dosageField.getText();
        String duration = durationField.getText();
        String instructions = instructionsTextArea.getText();

        PrescriptionDetail detail = new PrescriptionDetail();
        detail.setMedicineId(selectedMedicine.getMedicineId());
        detail.setMedicineName(selectedMedicine.getName());
        detail.setMedicineDescription(selectedMedicine.getDescription());
        detail.setMedicinePrice(selectedMedicine.getPrice());
        detail.setDosage(dosage);
        detail.setDuration(duration);
        detail.setInstructions(instructions);

        prescriptionDetails.add(detail);
        medicinesList.add(detail);

        // Clear input fields
        medicineComboBox.setValue(null);
        dosageField.clear();
        durationField.clear();
        instructionsTextArea.clear();
    }

    @FXML
    private void handleSave() {
        if (prescriptionDetails.isEmpty()) {
            AlertHelper.showWarningAlert("Warning", "Please add at least one medicine to the prescription.");
            return;
        }

        try {
            // Create prescription
            Prescription prescription = new Prescription();
            prescription.setPatientId(consultation.getPatientId());
            prescription.setDoctorId(consultation.getDoctorId());
            prescription.setIssueDate(LocalDateTime.now());
            prescription.setStatus("ACTIVE");
            prescription.setNotes(notesTextArea.getText());
            prescription.setConsultationId(consultation.getConsultationId());

            // Set patient and doctor names for display
            prescription.setPatientFirstName(consultation.getPatientFirstName());
            prescription.setPatientLastName(consultation.getPatientLastName());
            prescription.setDoctorFirstName(consultation.getDoctorFirstName());
            prescription.setDoctorLastName(consultation.getDoctorLastName());

            int prescriptionId = prescriptionService.createPrescription(prescription, prescriptionDetails);

            if (prescriptionId > 0) {
                // Update consultation status to indicate prescription created
                prescriptionService.markConsultationPrescribed(consultation.getConsultationId());

                AlertHelper.showInformationAlert("Success", "Prescription created successfully.");
                ((Stage) patientLabel.getScene().getWindow()).close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Could not create prescription: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        ((Stage) patientLabel.getScene().getWindow()).close();
    }

    private boolean validateMedicineInputs() {
        if (medicineComboBox.getValue() == null) {
            AlertHelper.showWarningAlert("Validation Error", "Please select a medicine.");
            return false;
        }

        if (dosageField.getText().isEmpty()) {
            AlertHelper.showWarningAlert("Validation Error", "Please enter dosage.");
            return false;
        }

        if (durationField.getText().isEmpty()) {
            AlertHelper.showWarningAlert("Validation Error", "Please enter duration.");
            return false;
        }

        return true;
    }
}