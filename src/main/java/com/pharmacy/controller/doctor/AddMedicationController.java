package com.pharmacy.controller.doctor;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import com.pharmacy.model.Medicine;
import com.pharmacy.service.doctor.MedicineService;
import com.pharmacy.service.doctor.PrescriptionDetail;
import com.pharmacy.util.AlertHelper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddMedicationController implements Initializable {

  @FXML
  private ComboBox<Medicine> medicineComboBox;
  @FXML
  private TextField dosageField;
  @FXML
  private TextField durationField;
  @FXML
  private TextArea instructionsArea;
  @FXML
  private Button addButton;
  @FXML
  private Button cancelButton;

  private MedicineService medicineService;
  private Consumer<PrescriptionDetail> onAddHandler;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    medicineService = new MedicineService();

    loadMedicines();

    // Set up medicine combo box display
    medicineComboBox.setConverter(new javafx.util.StringConverter<Medicine>() {
      @Override
      public String toString(Medicine medicine) {
        if (medicine == null)
          return "";
        return medicine.getName();
      }

      @Override
      public Medicine fromString(String string) {
        return null; // Not needed for ComboBox
      }
    });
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
  private void handleAdd() {
    if (!validateInputs()) {
      return;
    }

    Medicine selectedMedicine = medicineComboBox.getValue();
    String dosage = dosageField.getText();
    String duration = durationField.getText();
    String instructions = instructionsArea.getText();

    PrescriptionDetail detail = new PrescriptionDetail();
    detail.setMedicineId(selectedMedicine.getMedicineId());
    detail.setMedicineName(selectedMedicine.getName());
    detail.setDosage(dosage);
    detail.setDuration(duration);
    detail.setInstructions(instructions);

    if (onAddHandler != null) {
      onAddHandler.accept(detail);
    }

    ((Stage) addButton.getScene().getWindow()).close();
  }

  @FXML
  private void handleCancel() {
    ((Stage) cancelButton.getScene().getWindow()).close();
  }

  private boolean validateInputs() {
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

  public void setOnAddHandler(Consumer<PrescriptionDetail> handler) {
    this.onAddHandler = handler;
  }
}