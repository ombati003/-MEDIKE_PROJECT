package com.pharmacy.controller.patient;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import com.pharmacy.model.Medicine;
import com.pharmacy.model.Order;
import com.pharmacy.model.OrderItem;
import com.pharmacy.model.doctor.Prescription;
import com.pharmacy.service.PatientService;
import com.pharmacy.service.doctor.MedicineService;
import com.pharmacy.service.doctor.PrescriptionDetail;
import com.pharmacy.service.patient.OrderService;
import com.pharmacy.service.patient.PatientPrescriptionService;
import com.pharmacy.util.AlertHelper;
import com.pharmacy.util.DbConnection;
import com.pharmacy.util.PDFGenerator;
import com.pharmacy.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class CreateOrderController implements Initializable {

    @FXML
    private ComboBox<Prescription> prescriptionComboBox;
    @FXML
    private Label doctorLabel;
    @FXML
    private Label issueDateLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private TableView<PrescriptionDetail> medicationsTable;
    @FXML
    private TableColumn<PrescriptionDetail, String> medicineNameColumn;
    @FXML
    private TableColumn<PrescriptionDetail, String> dosageColumn;
    @FXML
    private TableColumn<PrescriptionDetail, String> durationColumn;
    @FXML
    private TableColumn<PrescriptionDetail, String> instructionsColumn;
    @FXML
    private Label consultationFeeLabel;
    @FXML
    private TextArea addressTextArea;
    @FXML
    private Button createOrderButton;
    @FXML
    private Button cancelButton;

    private PatientPrescriptionService prescriptionService;
    private MedicineService medicineService;
    private OrderService orderService;
    private PatientService patientService;

    private int currentPatientId;
    private final BigDecimal CONSULTATION_FEE = new BigDecimal("500.00");
    private List<Medicine> medicines = new ArrayList<>();
    private Runnable onOrderCreatedHandler;
    
    // New field to store a prescription ID passed directly to this controller
    private Integer initialPrescriptionId = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        prescriptionService = new PatientPrescriptionService();
        medicineService = new MedicineService();
        orderService = new OrderService();
        patientService = new PatientService();

        // Get the patient ID from the current user session
        try {
            int userId = SessionManager.getCurrentUser().getId();
            String sql = "SELECT id FROM patients WHERE user_id = ?";

            try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, userId);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        currentPatientId = rs.getInt("id");
                    } else {
                        AlertHelper.showErrorAlert("Error", "No patient record found for the current user.");
                        return;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Failed to retrieve patient information: " + e.getMessage());
            return;
        }

        // Configure prescription combobox
        prescriptionComboBox.setConverter(new StringConverter<Prescription>() {
            @Override
            public String toString(Prescription prescription) {
                if (prescription == null) {
                    return "";
                }
                return "Prescription #" + prescription.getPrescriptionId() +
                        " - " + prescription.getIssueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            }

            @Override
            public Prescription fromString(String string) {
                return null; // Not needed for ComboBox
            }
        });

        // Configure table columns
        medicineNameColumn
                .setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMedicineName()));
        dosageColumn.setCellValueFactory(new PropertyValueFactory<>("dosage"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));
        instructionsColumn.setCellValueFactory(new PropertyValueFactory<>("instructions"));

        // Set the consultation fee label if it exists in the FXML
        if (consultationFeeLabel != null) {
            consultationFeeLabel.setText("$" + CONSULTATION_FEE);
        }

        // Load active prescriptions
        loadPrescriptions();

        // Add listener to selection changes
        prescriptionComboBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                displayPrescriptionDetails(newValue);
            } else {
                clearPrescriptionDetails();
            }
        });

        // Pre-fill address from patient profile
        preloadPatientAddress();
    }

    // Method to handle prescription passed directly from details view
    public void initData(Prescription prescription) {
        if (prescription != null) {
            // Store the prescription
            displayPrescriptionDetails(prescription);
            
            // Set the prescription in the combo box
            for (Prescription p : prescriptionComboBox.getItems()) {
                if (p.getPrescriptionId() == prescription.getPrescriptionId()) {
                    prescriptionComboBox.setValue(p);
                    break;
                }
            }

            // Disable selector since we already have a prescription
            prescriptionComboBox.setDisable(true);
        }
    }
    
    // Method to initialize with prescription ID
    public void initWithPrescriptionId(int prescriptionId) {
        this.initialPrescriptionId = prescriptionId;
        
        try {
            Prescription prescription = prescriptionService.getPrescriptionById(prescriptionId);
            if (prescription != null) {
                // Use the existing initData method to avoid duplication
                initData(prescription);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Failed to load prescription: " + e.getMessage());
        }
    }

    // Method to initialize from a consultation ID
    public void initFromConsultationId(int consultationId) {
        try {
            // Find prescription associated with this consultation
            String sql = "SELECT prescription_id FROM prescriptions WHERE consultation_id = ?";
            try (Connection conn = DbConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, consultationId);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        int prescriptionId = rs.getInt("prescription_id");
                        initWithPrescriptionId(prescriptionId);
                    } else {
                        AlertHelper.showErrorAlert("No Prescription", 
                            "No prescription found for this consultation.");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Failed to load prescription from consultation: " + e.getMessage());
        }
    }

    public void setOnOrderCreatedHandler(Runnable handler) {
        this.onOrderCreatedHandler = handler;
    }

    private void loadPrescriptions() {
        try {
            List<Prescription> prescriptions = prescriptionService.getActivePrescriptionsForPatient(currentPatientId);
            prescriptionComboBox.setItems(FXCollections.observableArrayList(prescriptions));

            // Load all medicines for later use
            medicines = medicineService.getAllMedicines();

            // Disable Create Order button if no prescriptions
            createOrderButton.setDisable(prescriptions.isEmpty());

            // If initial prescription ID is set, select that prescription
            if (initialPrescriptionId != null) {
                for (Prescription p : prescriptions) {
                    if (p.getPrescriptionId() == initialPrescriptionId) {
                        prescriptionComboBox.setValue(p);
                        prescriptionComboBox.setDisable(true);
                        break;
                    }
                }
            } else if (!prescriptions.isEmpty()) {
                prescriptionComboBox.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Failed to load prescriptions: " + e.getMessage());
        }
    }

    private void displayPrescriptionDetails(Prescription prescription) {
        if (prescription == null) {
            clearPrescriptionDetails();
            return;
        }
        
        // Show doctor name
        doctorLabel.setText(prescription.getDoctorName());

        // Show issue date
        issueDateLabel.setText(prescription.getIssueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        // Show status
        statusLabel.setText(prescription.getStatus());

        // Load prescription details
        loadPrescriptionDetails(prescription.getPrescriptionId());
    }

    private void loadPrescriptionDetails(int prescriptionId) {
        try {
            List<PrescriptionDetail> details = prescriptionService.getPrescriptionDetails(prescriptionId);
            medicationsTable.setItems(FXCollections.observableArrayList(details));
        } catch (SQLException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Failed to load prescription details: " + e.getMessage());
        }
    }

    private void clearPrescriptionDetails() {
        doctorLabel.setText("");
        issueDateLabel.setText("");
        statusLabel.setText("");
        medicationsTable.getItems().clear();
    }

    private void preloadPatientAddress() {
        try {
            String address = patientService.getPatientAddress(currentPatientId);
            if (address != null && !address.isEmpty()) {
                addressTextArea.setText(address);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Just log error, don't show alert
            System.err.println("Could not load patient address: " + e.getMessage());
        }
    }

    @FXML
    private void handleCreateOrder() {
        if (!validateInputs()) {
            return;
        }

        Prescription selectedPrescription = prescriptionComboBox.getValue();

        try {
            // Calculate subtotal based on prescription items
            BigDecimal subtotal = calculateSubtotal(selectedPrescription.getPrescriptionId());

            // Create the order with the correct patient ID
            Order order = new Order();
            order.setPatientId(currentPatientId); // Use the correct patient ID
            order.setPrescriptionId(selectedPrescription.getPrescriptionId());
            order.setTotalAmount(subtotal.add(CONSULTATION_FEE));
            order.setStatus("PENDING");
            order.setDeliveryAddress(addressTextArea.getText());

            int orderId = orderService.createOrder(order);

            // Add order items based on prescription
            addOrderItems(orderId, selectedPrescription.getPrescriptionId());

            // Update prescription status to "FILLED"
            prescriptionService.updatePrescriptionStatus(selectedPrescription.getPrescriptionId(), "FILLED");

            // Generate and show receipt
            showOrderConfirmation(orderId, selectedPrescription, subtotal);

        } catch (SQLException | IOException e) {
            e.printStackTrace();
            AlertHelper.showErrorAlert("Error", "Failed to create order: " + e.getMessage());
        }
    }

    private BigDecimal calculateSubtotal(int prescriptionId) throws SQLException {
        BigDecimal subtotal = BigDecimal.ZERO;

        List<PrescriptionDetail> details = prescriptionService.getPrescriptionDetails(prescriptionId);

        for (PrescriptionDetail detail : details) {
            Medicine medicine = findMedicineById(detail.getMedicineId());
            if (medicine != null) {
                // Default quantity is 1
                BigDecimal itemPrice = new BigDecimal(Double.toString(medicine.getPrice()));
                subtotal = subtotal.add(itemPrice);
            }
        }

        return subtotal;
    }

    private Medicine findMedicineById(int medicineId) {
        for (Medicine medicine : medicines) {
            if (medicine.getMedicineId() == medicineId) {
                return medicine;
            }
        }
        return null;
    }

    private void addOrderItems(int orderId, int prescriptionId) throws SQLException {
        List<PrescriptionDetail> details = prescriptionService.getPrescriptionDetails(prescriptionId);

        for (PrescriptionDetail detail : details) {
            Medicine medicine = findMedicineById(detail.getMedicineId());
            if (medicine != null) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(orderId);
                orderItem.setMedicineId(medicine.getMedicineId());
                orderItem.setQuantity(1); // Default quantity
                orderItem.setPricePerUnit(new BigDecimal(Double.toString(medicine.getPrice())));

                orderService.addOrderItem(orderItem);
            }
        }
    }

    private void showOrderConfirmation(int orderId, Prescription prescription, BigDecimal subtotal) throws IOException {
        // Convert prescription details to order items for PDF generation
        List<OrderItem> items = new ArrayList<>();
        for (PrescriptionDetail detail : medicationsTable.getItems()) {
            Medicine medicine = findMedicineById(detail.getMedicineId());
            if (medicine != null) {
                OrderItem item = new OrderItem();
                item.setMedicineId(medicine.getMedicineId());
                item.setQuantity(1);
                item.setPricePerUnit(new BigDecimal(Double.toString(medicine.getPrice())));
                item.setMedicine(medicine);
                items.add(item);
            }
        }

        // Generate PDF receipt
        String pdfPath = PDFGenerator.generateOrderReceipt(
                orderId,
                prescription.getPrescriptionId(),
                prescription.getDoctorName(),
                addressTextArea.getText(),
                items,
                subtotal,
                CONSULTATION_FEE);

        // Show confirmation dialog
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/order_confirmation.fxml"));
        Parent root = loader.load();

        // Apply the application stylesheet
        root.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        OrderConfirmationController controller = loader.getController();
        controller.initData(orderId, pdfPath);

        controller.setOnCloseHandler(() -> {
            // Close the order creation window
            ((Stage) createOrderButton.getScene().getWindow()).close();
        });

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Order Confirmation");
        stage.setMinWidth(500);
        stage.setMinHeight(400);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.showAndWait();

        // Call the order created handler if available
        if (onOrderCreatedHandler != null) {
            onOrderCreatedHandler.run();
        }
    }

    @FXML
    private void handleCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private boolean validateInputs() {
        if (prescriptionComboBox.getValue() == null) {
            AlertHelper.showWarningAlert("Validation Error", "Please select a prescription.");
            return false;
        }

        if (addressTextArea.getText().trim().isEmpty()) {
            AlertHelper.showWarningAlert("Validation Error", "Please enter a delivery address.");
            return false;
        }

        return true;
    }
}