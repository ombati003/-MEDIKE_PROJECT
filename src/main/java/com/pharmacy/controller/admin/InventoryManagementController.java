package com.pharmacy.controller.admin;

import com.pharmacy.model.admin.MedicineInventory;
import com.pharmacy.service.admin.InventoryService;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class InventoryManagementController implements Initializable {

    @FXML
    private Label totalMedicinesLabel;
    
    @FXML
    private Label lowStockLabel;
    
    @FXML
    private Label nearExpiryLabel;
    
    @FXML
    private ComboBox<String> filterComboBox;
    
    @FXML
    private TextField searchField;
    
    @FXML
    private TableView<MedicineInventory> medicineTable;
    
    @FXML
    private TableColumn<MedicineInventory, Integer> idColumn;
    
    @FXML
    private TableColumn<MedicineInventory, String> nameColumn;
    
    @FXML
    private TableColumn<MedicineInventory, String> descriptionColumn;
    
    @FXML
    private TableColumn<MedicineInventory, Double> priceColumn;
    
    @FXML
    private TableColumn<MedicineInventory, Integer> quantityColumn;
    
    @FXML
    private TableColumn<MedicineInventory, LocalDate> expiryColumn;
    
    @FXML
    private TableColumn<MedicineInventory, String> manufacturerColumn;
    
    @FXML
    private TableColumn<MedicineInventory, String> statusColumn;
    
    private InventoryService inventoryService;
    private ObservableList<MedicineInventory> medicineList;
    private FilteredList<MedicineInventory> filteredMedicines;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        inventoryService = new InventoryService();
        
        // Initialize table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("medicineId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantityAvailable"));
        expiryColumn.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        manufacturerColumn.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("stockStatus"));
        
        // Format date column
        expiryColumn.setCellFactory(column -> new TableCell<MedicineInventory, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(formatter.format(date));
                }
            }
        });
        
        // Format status column with colors
        statusColumn.setCellFactory(column -> new TableCell<MedicineInventory, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "NORMAL":
                            setStyle("-fx-background-color: #c8e6c9; -fx-text-fill: #2e7d32;");
                            break;
                        case "LOW STOCK":
                            setStyle("-fx-background-color: #fff9c4; -fx-text-fill: #f57f17;");
                            break;
                        case "NEAR EXPIRY":
                            setStyle("-fx-background-color: #ffccbc; -fx-text-fill: #d84315;");
                            break;
                        case "EXPIRED":
                            setStyle("-fx-background-color: #ffcdd2; -fx-text-fill: #b71c1c;");
                            break;
                        case "CRITICAL":
                            setStyle("-fx-background-color: #ef9a9a; -fx-text-fill: #b71c1c;");
                            break;
                        default:
                            setStyle("");
                            break;
                    }
                }
            }
        });
        
        // Initialize filter combo box
        filterComboBox.setItems(FXCollections.observableArrayList(
            "All Medicines", "Low Stock", "Near Expiry", "Expired", "Critical"
        ));
        filterComboBox.getSelectionModel().selectFirst();
        
        filterComboBox.setOnAction(event -> applyFilter());
        
        // Load data
        loadMedicinesData();
        
        // Add listener for search field
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            applyFilter();
        });
    }
    
    private void loadMedicinesData() {
        List<MedicineInventory> medicines = inventoryService.getAllMedicines();
        medicineList = FXCollections.observableArrayList(medicines);
        filteredMedicines = new FilteredList<>(medicineList, p -> true);
        medicineTable.setItems(filteredMedicines);
        
        // Update summary labels
        totalMedicinesLabel.setText(String.valueOf(inventoryService.getTotalMedicines()));
        lowStockLabel.setText(String.valueOf(inventoryService.getLowStockCount()));
        nearExpiryLabel.setText(String.valueOf(inventoryService.getNearExpiryCount()));
    }
    
    private void applyFilter() {
        String filterOption = filterComboBox.getValue();
        String searchText = searchField.getText().toLowerCase();
        
        filteredMedicines.setPredicate(medicine -> {
            boolean matchesSearch = searchText.isEmpty() ||
                    medicine.getName().toLowerCase().contains(searchText) ||
                    (medicine.getDescription() != null && medicine.getDescription().toLowerCase().contains(searchText)) ||
                    (medicine.getManufacturer() != null && medicine.getManufacturer().toLowerCase().contains(searchText));
            
            if (!matchesSearch) {
                return false;
            }
            
            switch (filterOption) {
                case "Low Stock":
                    return medicine.isLowStock();
                case "Near Expiry":
                    return medicine.isNearExpiry() && !medicine.getStockStatus().equals("EXPIRED");
                case "Expired":
                    return medicine.getStockStatus().equals("EXPIRED");
                case "Critical":
                    return medicine.getStockStatus().equals("CRITICAL");
                default:
                    return true;
            }
        });
    }
    
    @FXML
    private void handleSearch(ActionEvent event) {
        applyFilter();
    }
    
    @FXML
    private void handleRefresh(ActionEvent event) {
        loadMedicinesData();
        searchField.clear();
        filterComboBox.getSelectionModel().selectFirst();
    }
    
    @FXML
    private void handleAddMedicine(ActionEvent event) {
        // Create a dialog for adding new medicine
        Dialog<MedicineInventory> dialog = new Dialog<>();
        dialog.setTitle("Add New Medicine");
        dialog.setHeaderText("Enter medicine details");
        
        // Set the button types
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        
        // Apply CSS to dialog buttons
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.getStyleClass().add("register-button");
        
        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.getStyleClass().add("cancel-button");
        
        // Create the form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        grid.getStyleClass().add("form-box");

        TextField nameField = new TextField();
        nameField.setPromptText("Medicine name");
        nameField.getStyleClass().add("text-field");
        
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description");
        descriptionArea.setPrefRowCount(3);
        
        TextField priceField = new TextField();
        priceField.setPromptText("Price");
        priceField.getStyleClass().add("text-field");
        
        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity");
        quantityField.getStyleClass().add("text-field");
        
        DatePicker expiryPicker = new DatePicker();
        expiryPicker.setValue(LocalDate.now().plusYears(2));
        
        TextField manufacturerField = new TextField();
        manufacturerField.setPromptText("Manufacturer");
        manufacturerField.getStyleClass().add("text-field");
        
        // Add form labels with styling
        Label nameLabel = new Label("Name:");
        nameLabel.getStyleClass().add("form-label");
        
        Label descriptionLabel = new Label("Description:");
        descriptionLabel.getStyleClass().add("form-label");
        
        Label priceLabel = new Label("Price:");
        priceLabel.getStyleClass().add("form-label");
        
        Label quantityLabel = new Label("Quantity:");
        quantityLabel.getStyleClass().add("form-label");
        
        Label expiryLabel = new Label("Expiry Date:");
        expiryLabel.getStyleClass().add("form-label");
        
        Label manufacturerLabel = new Label("Manufacturer:");
        manufacturerLabel.getStyleClass().add("form-label");
        
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(descriptionLabel, 0, 1);
        grid.add(descriptionArea, 1, 1);
        grid.add(priceLabel, 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(quantityLabel, 0, 3);
        grid.add(quantityField, 1, 3);
        grid.add(expiryLabel, 0, 4);
        grid.add(expiryPicker, 1, 4);
        grid.add(manufacturerLabel, 0, 5);
        grid.add(manufacturerField, 1, 5);
        
        dialog.getDialogPane().setContent(grid);
        
        // Request focus on the name field by default
        Platform.runLater(() -> nameField.requestFocus());
        
        // Convert the result to a medicine object when the save button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String name = nameField.getText().trim();
                    String description = descriptionArea.getText().trim();
                    double price = Double.parseDouble(priceField.getText().trim());
                    int quantity = Integer.parseInt(quantityField.getText().trim());
                    LocalDate expiryDate = expiryPicker.getValue();
                    String manufacturer = manufacturerField.getText().trim();
                    
                    if (name.isEmpty() || manufacturer.isEmpty()) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Validation Error");
                        alert.setHeaderText(null);
                        alert.setContentText("Please fill in all required fields.");
                        alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                        Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                        okButton.getStyleClass().add("button");
                        alert.showAndWait();
                        return null;
                    }
                    
                    if (expiryDate == null || expiryDate.isBefore(LocalDate.now())) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Validation Error");
                        alert.setHeaderText(null);
                        alert.setContentText("Please select a valid future expiry date.");
                        alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                        Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                        okButton.getStyleClass().add("button");
                        alert.showAndWait();
                        return null;
                    }
                    
                    // Create a temporary medicine object to return
                    return new MedicineInventory(0, name, description, price, quantity, expiryDate, manufacturer);
                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Validation Error");
                    alert.setHeaderText(null);
                    alert.setContentText("Please enter valid numbers for price and quantity.");
                    alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                    Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                    okButton.getStyleClass().add("button");
                    alert.showAndWait();
                    return null;
                }
            }
            return null;
        });
        
        Optional<MedicineInventory> result = dialog.showAndWait();
        
        result.ifPresent(medicine -> {
            boolean success = inventoryService.addNewMedicine(
                medicine.getName(),
                medicine.getDescription(),
                medicine.getPrice(),
                medicine.getQuantityAvailable(),
                medicine.getExpiryDate(),
                medicine.getManufacturer()
            );
            
            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Medicine added successfully.");
                alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                okButton.getStyleClass().add("button");
                alert.showAndWait();
                loadMedicinesData();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Failed to add medicine.");
                alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                okButton.getStyleClass().add("button");
                alert.showAndWait();
            }
        });
    }
    
    @FXML
    private void handleUpdateStock(ActionEvent event) {
        MedicineInventory selectedMedicine = medicineTable.getSelectionModel().getSelectedItem();
        
        if (selectedMedicine == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Selection Error");
            alert.setHeaderText(null);
            alert.setContentText("Please select a medicine to update.");
            alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
            okButton.getStyleClass().add("button");
            alert.showAndWait();
            return;
        }
        
        // Create a dialog for updating stock
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Update Stock");
        dialog.setHeaderText("Update stock quantity for " + selectedMedicine.getName());
        
        // Set the button types
        ButtonType updateButtonType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);
        
        // Apply CSS to dialog buttons
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        
        Button updateButton = (Button) dialog.getDialogPane().lookupButton(updateButtonType);
        updateButton.getStyleClass().add("register-button");
        
        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.getStyleClass().add("cancel-button");
        
        // Create the form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        grid.getStyleClass().add("form-box");
        
        TextField quantityField = new TextField();
        quantityField.setText(String.valueOf(selectedMedicine.getQuantityAvailable()));
        quantityField.getStyleClass().add("text-field");
        
        Label currentLabel = new Label("Current Quantity:");
        currentLabel.getStyleClass().add("form-label");
        
        Label newLabel = new Label("New Quantity:");
        newLabel.getStyleClass().add("form-label");
        
        Label currentValue = new Label(String.valueOf(selectedMedicine.getQuantityAvailable()));
        
        grid.add(currentLabel, 0, 0);
        grid.add(currentValue, 1, 0);
        grid.add(newLabel, 0, 1);
        grid.add(quantityField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        // Request focus on the quantity field by default
        Platform.runLater(() -> quantityField.requestFocus());
        
        // Convert the result when the update button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType) {
                try {
                    return Integer.parseInt(quantityField.getText().trim());
                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Validation Error");
                    alert.setHeaderText(null);
                    alert.setContentText("Please enter a valid number for quantity.");
                    alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                    Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                    okButton.getStyleClass().add("button");
                    alert.showAndWait();
                    return null;
                }
            }
            return null;
        });
        
        Optional<Integer> result = dialog.showAndWait();
        
        result.ifPresent(newQuantity -> {
            if (newQuantity < 0) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Validation Error");
                alert.setHeaderText(null);
                alert.setContentText("Quantity cannot be negative.");
                alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                okButton.getStyleClass().add("button");
                alert.showAndWait();
                return;
            }
            
            boolean success = inventoryService.updateStock(selectedMedicine.getMedicineId(), newQuantity);
            
            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Stock updated successfully.");
                alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                okButton.getStyleClass().add("button");
                alert.showAndWait();
                loadMedicinesData();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Failed to update stock.");
                alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
                okButton.getStyleClass().add("button");
                alert.showAndWait();
            }
        });
    }
    
    @FXML
    private void handleDeleteMedicine(ActionEvent event) {
        MedicineInventory selectedMedicine = medicineTable.getSelectionModel().getSelectedItem();
        
        if (selectedMedicine == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Selection Error");
            alert.setHeaderText(null);
            alert.setContentText("Please select a medicine to delete.");
            alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
            okButton.getStyleClass().add("button");
            alert.showAndWait();
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Delete Medicine");
        alert.setContentText("Are you sure you want to delete " + selectedMedicine.getName() + "?");
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        
        Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
        okButton.getStyleClass().add("button delete");
        
        Button cancelButton = (Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.getStyleClass().add("button");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = inventoryService.deleteMedicine(selectedMedicine.getMedicineId());
            
            if (success) {
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Medicine deleted successfully.");
                successAlert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                Button successOkButton = (Button) successAlert.getDialogPane().lookupButton(ButtonType.OK);
                successOkButton.getStyleClass().add("button");
                successAlert.showAndWait();
                loadMedicinesData();
            } else {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Error");
                errorAlert.setHeaderText(null);
                errorAlert.setContentText("Failed to delete medicine. It may be referenced in prescriptions or orders.");
                errorAlert.getDialogPane().getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
                Button errorOkButton = (Button) errorAlert.getDialogPane().lookupButton(ButtonType.OK);
                errorOkButton.getStyleClass().add("button");
                errorAlert.showAndWait();
            }
        }
    }
}