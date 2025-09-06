package com.pharmacy.controller.admin;

import com.pharmacy.dao.MedicineDAO;
import com.pharmacy.dao.MedicineDAOImpl;
import com.pharmacy.model.Medicine;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.time.LocalDate;

public class ManageMedicinesController {
    @FXML private TableView<Medicine> medicineTable;
    @FXML private TableColumn<Medicine, Integer> idColumn;
    @FXML private TableColumn<Medicine, String> nameColumn;
    @FXML private TableColumn<Medicine, String> descriptionColumn;
    @FXML private TableColumn<Medicine, Double> priceColumn;
    @FXML private TableColumn<Medicine, Integer> quantityColumn;
    @FXML private TableColumn<Medicine, LocalDate> expiryColumn;
    @FXML private TableColumn<Medicine, String> manufacturerColumn;
    
    @FXML private TextField searchField;
    @FXML private VBox formContainer;
    @FXML private TextField nameField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField priceField;
    @FXML private TextField quantityField;
    @FXML private DatePicker expiryDatePicker;
    @FXML private TextField manufacturerField;
    
    private MedicineDAO medicineDAO;
    private ObservableList<Medicine> medicineList;
    private FilteredList<Medicine> filteredMedicines;
    private Medicine currentMedicine;
    
    @FXML
    public void initialize() {
        medicineDAO = new MedicineDAOImpl();
        medicineList = FXCollections.observableArrayList();
        
        // Initialize table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("medicineId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantityAvailable"));
        expiryColumn.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        manufacturerColumn.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        
        // Setup search functionality
        filteredMedicines = new FilteredList<>(medicineList, p -> true);
        medicineTable.setItems(filteredMedicines);
        
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredMedicines.setPredicate(medicine -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                
                String lowerCaseFilter = newValue.toLowerCase();
                
                return medicine.getName().toLowerCase().contains(lowerCaseFilter)
                    || medicine.getManufacturer().toLowerCase().contains(lowerCaseFilter)
                    || medicine.getDescription().toLowerCase().contains(lowerCaseFilter);
            });
        });
        
        loadMedicines();
        
        // Add listener for table selection
        medicineTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    showMedicineDetails(newSelection);
                    formContainer.setVisible(true);
                    formContainer.setManaged(true);
                }
            });
    }
    
    @FXML
    private void handleAddMedicineButton() {
        currentMedicine = null;
        clearFields();
        formContainer.setVisible(true);
        formContainer.setManaged(true);
    }
    
    @FXML
    private void handleSave() {
        try {
            if (currentMedicine == null) {
                // Add new medicine
                Medicine medicine = new Medicine();
                populateMedicineFromFields(medicine);
                
                if (medicineDAO.addMedicine(medicine)) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Medicine added successfully!");
                    loadMedicines();
                    handleClear();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to add medicine!");
                }
            } else {
                // Update existing medicine
                populateMedicineFromFields(currentMedicine);
                
                if (medicineDAO.updateMedicine(currentMedicine)) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Medicine updated successfully!");
                    loadMedicines();
                    handleClear();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to update medicine!");
                }
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Invalid number format!");
        }
    }
    
    private void populateMedicineFromFields(Medicine medicine) {
        medicine.setName(nameField.getText());
        medicine.setDescription(descriptionArea.getText());
        medicine.setPrice(Double.parseDouble(priceField.getText()));
        medicine.setQuantityAvailable(Integer.parseInt(quantityField.getText()));
        medicine.setExpiryDate(expiryDatePicker.getValue());
        medicine.setManufacturer(manufacturerField.getText());
    }
    
    private void loadMedicines() {
        medicineList.clear();
        medicineList.addAll(medicineDAO.getAllMedicines());
    }
    
    private void showMedicineDetails(Medicine medicine) {
        currentMedicine = medicine;
        nameField.setText(medicine.getName());
        descriptionArea.setText(medicine.getDescription());
        priceField.setText(String.valueOf(medicine.getPrice()));
        quantityField.setText(String.valueOf(medicine.getQuantityAvailable()));
        expiryDatePicker.setValue(medicine.getExpiryDate());
        manufacturerField.setText(medicine.getManufacturer());
    }
    
    @FXML
    private void handleClear() {
        clearFields();
        medicineTable.getSelectionModel().clearSelection();
        formContainer.setVisible(false);
        formContainer.setManaged(false);
        currentMedicine = null;
    }
    
    private void clearFields() {
        nameField.clear();
        descriptionArea.clear();
        priceField.clear();
        quantityField.clear();
        expiryDatePicker.setValue(null);
        manufacturerField.clear();
    }
    
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}