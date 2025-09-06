package com.pharmacy.controller.admin;

import com.pharmacy.dao.DoctorDAO;
import com.pharmacy.dao.DoctorDAOImpl;
import com.pharmacy.model.Doctor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

public class ManageDoctorsController {

    @FXML
    private TableView<Doctor> doctorTable;
    @FXML
    private TableColumn<Doctor, Integer> idColumn;
    @FXML
    private TableColumn<Doctor, String> firstNameColumn;
    @FXML
    private TableColumn<Doctor, String> lastNameColumn;
    @FXML
    private TableColumn<Doctor, String> specialtyColumn;
    @FXML
    private TableColumn<Doctor, String> contactColumn;
    @FXML
    private TableColumn<Doctor, String> emailColumn;
    @FXML
    private TableColumn<Doctor, Void> actionsColumn;

    @FXML
    private TextField searchField;
    @FXML
    private VBox formBox;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField specialtyField;
    @FXML
    private TextField contactField;
    @FXML
    private TextField emailField;

    private DoctorDAO doctorDAO;
    private ObservableList<Doctor> doctorList;
    private Doctor selectedDoctor;
    private boolean isEditing = false;

    @FXML
    public void initialize() {
        doctorDAO = new DoctorDAOImpl();
        doctorList = FXCollections.observableArrayList();

        setupTableColumns();
        setupSearchField();
        loadDoctors();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        specialtyColumn.setCellValueFactory(new PropertyValueFactory<>("specialty"));
        contactColumn.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        setupActionsColumn();

        doctorTable.setItems(doctorList);
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(new Callback<TableColumn<Doctor, Void>, TableCell<Doctor, Void>>() {
            @Override
            public TableCell<Doctor, Void> call(TableColumn<Doctor, Void> param) {
                return new TableCell<>() {
                    private final Button editBtn = new Button("Edit");
                    private final Button deleteBtn = new Button("Delete");
                    {
                        editBtn.setOnAction(event -> {
                            Doctor doctor = getTableView().getItems().get(getIndex());
                            handleEdit(doctor);
                        });

                        deleteBtn.setOnAction(event -> {
                            Doctor doctor = getTableView().getItems().get(getIndex());
                            handleDelete(doctor);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            javafx.scene.layout.HBox buttons = new javafx.scene.layout.HBox(5);
                            buttons.getChildren().addAll(editBtn, deleteBtn);
                            setGraphic(buttons);
                        }
                    }
                };
            }
        });
    }

    private void setupSearchField() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                loadDoctors();
            } else {
                doctorList.setAll(doctorDAO.searchDoctors(newValue));
            }
        });
    }

    private void loadDoctors() {
        doctorList.setAll(doctorDAO.getAllDoctors());
    }

    @FXML
    private void handleAddDoctor() {
        clearForm();
        isEditing = false;
        formBox.setVisible(true);
        usernameField.setDisable(false);
        passwordField.setDisable(false);
    }

    private void handleEdit(Doctor doctor) {
        selectedDoctor = doctor;
        isEditing = true;

        // Populate form fields
        usernameField.setText(doctor.getUsername());
        firstNameField.setText(doctor.getFirstName());
        lastNameField.setText(doctor.getLastName());
        specialtyField.setText(doctor.getSpecialty());
        contactField.setText(doctor.getContactNumber());
        emailField.setText(doctor.getEmail());

        // Disable username and password fields for editing
        usernameField.setDisable(true);
        passwordField.setDisable(true);
        passwordField.clear();

        formBox.setVisible(true);
    }

    private void handleDelete(Doctor doctor) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Doctor");
        alert.setHeaderText("Delete Doctor: " + doctor.getFirstName() + " " + doctor.getLastName());
        alert.setContentText("Are you sure you want to delete this doctor?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                doctorDAO.deleteDoctor(doctor.getId());
                loadDoctors();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Doctor deleted successfully!");
            }
        });
    }

    @FXML
    private void handleSave() {
        if (!validateForm()) {
            return;
        }

        Doctor doctor = new Doctor();
        doctor.setUsername(usernameField.getText());
        doctor.setFirstName(firstNameField.getText());
        doctor.setLastName(lastNameField.getText());
        doctor.setSpecialty(specialtyField.getText());
        doctor.setContactNumber(contactField.getText());
        doctor.setEmail(emailField.getText());

        try {
            if (isEditing) {
                doctor.setId(selectedDoctor.getId());
                doctor.setUserId(selectedDoctor.getUserId());
                doctorDAO.updateDoctor(doctor);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Doctor updated successfully!");
            } else {
                doctorDAO.addDoctor(doctor, passwordField.getText());
                showAlert(Alert.AlertType.INFORMATION, "Success", "Doctor added successfully!");
            }

            loadDoctors();
            handleCancel();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Error saving doctor: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        formBox.setVisible(false);
        clearForm();
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (!isEditing && (usernameField.getText().isEmpty() || passwordField.getText().isEmpty())) {
            errors.append("Username and password are required for new doctors.\n");
        }
        if (firstNameField.getText().isEmpty())
            errors.append("First name is required.\n");
        if (lastNameField.getText().isEmpty())
            errors.append("Last name is required.\n");
        if (specialtyField.getText().isEmpty())
            errors.append("Specialty is required.\n");
        if (contactField.getText().isEmpty())
            errors.append("Contact number is required.\n");
        if (emailField.getText().isEmpty())
            errors.append("Email is required.\n");

        if (errors.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", errors.toString());
            return false;
        }

        return true;
    }

    private void clearForm() {
        usernameField.clear();
        passwordField.clear();
        firstNameField.clear();
        lastNameField.clear();
        specialtyField.clear();
        contactField.clear();
        emailField.clear();
        selectedDoctor = null;
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}