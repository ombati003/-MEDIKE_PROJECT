package com.pharmacy.controller.admin;

import com.pharmacy.model.Patient;
import com.pharmacy.dao.PatientDAO;
import com.pharmacy.dao.PatientDAOImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.util.Optional;

public class ManagePatientsController {

  @FXML
  private TableView<Patient> patientsTable;
  @FXML
  private TableColumn<Patient, Integer> idColumn;
  @FXML
  private TableColumn<Patient, String> firstNameColumn;
  @FXML
  private TableColumn<Patient, String> lastNameColumn;
  @FXML
  private TableColumn<Patient, LocalDate> dobColumn;
  @FXML
  private TableColumn<Patient, String> genderColumn;
  @FXML
  private TableColumn<Patient, String> contactColumn;
  @FXML
  private TableColumn<Patient, String> emailColumn;
  @FXML
  private TableColumn<Patient, String> addressColumn;
  @FXML
  private TableColumn<Patient, Void> actionsColumn;
  @FXML
  private TextField searchField;

  @FXML
  private VBox formContainer;
  @FXML
  private TextField firstNameField;
  @FXML
  private TextField lastNameField;
  @FXML
  private DatePicker dobPicker;
  @FXML
  private ComboBox<String> genderCombo;
  @FXML
  private TextField contactField;
  @FXML
  private TextField emailField;
  @FXML
  private TextArea addressArea;
  @FXML
  private TextField usernameField;
  @FXML
  private PasswordField passwordField;

  private PatientDAO patientDAO;
  private ObservableList<Patient> patientList;
  private Patient currentPatient;

  @FXML
  public void initialize() {
    patientDAO = new PatientDAOImpl();
    patientList = FXCollections.observableArrayList();

    // Hide form initially
    formContainer.setVisible(false);
    formContainer.setManaged(false);

    // Initialize gender combo box
    genderCombo.getItems().addAll("MALE", "FEMALE");

    setupTableColumns();
    loadPatients();
    setupSearch();

    // Remove the table selection listener to prevent automatic form showing
    patientsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
      if (newSelection != null) {
        patientsTable.getSelectionModel().clearSelection();
      }
    });
  }

  @FXML
  private void handleAddPatientButton() {
    handleClear(); // Clear the form first
    showForm();
  }

  private void showForm() {
    formContainer.setVisible(true);
    formContainer.setManaged(true);
  }

  private void hideForm() {
    formContainer.setVisible(false);
    formContainer.setManaged(false);
  }

  @FXML
  private void handleSearch() {
    String searchTerm = searchField.getText().trim();
    if (searchTerm.isEmpty()) {
      loadPatients();
    } else {
      patientList.clear();
      patientList.addAll(patientDAO.searchPatients(searchTerm));
    }
  }

  private void setupTableColumns() {
    idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
    firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
    lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
    dobColumn.setCellValueFactory(new PropertyValueFactory<>("dob"));
    genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
    contactColumn.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));
    emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
    addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));

    setupActionsColumn();
  }

  private void setupActionsColumn() {
    actionsColumn.setCellFactory(param -> new TableCell<>() {
      private final Button editBtn = new Button("Edit");
      private final Button deleteBtn = new Button("Delete");
      private final HBox pane = new HBox(5, editBtn, deleteBtn);

      {
        editBtn.setOnAction(event -> {
          Patient patient = getTableView().getItems().get(getIndex());
          showPatientDetails(patient);
          showForm();
        });

        deleteBtn.setOnAction(event -> {
          Patient patient = getTableView().getItems().get(getIndex());
          handleDeletePatient(patient);
        });
      }

      @Override
      protected void updateItem(Void item, boolean empty) {
        super.updateItem(item, empty);
        setGraphic(empty ? null : pane);
      }
    });
  }

  private void loadPatients() {
    patientList.clear();
    patientList.addAll(patientDAO.getAllPatients());
    patientsTable.setItems(patientList);
  }

  private void setupSearch() {
    searchField.textProperty().addListener((observable, oldValue, newValue) -> {
      if (newValue.trim().isEmpty()) {
        loadPatients();
      } else {
        patientList.clear();
        patientList.addAll(patientDAO.searchPatients(newValue.trim()));
      }
    });
  }

  private void showPatientDetails(Patient patient) {
    currentPatient = patient;
    firstNameField.setText(patient.getFirstName());
    lastNameField.setText(patient.getLastName());
    dobPicker.setValue(patient.getDob());
    genderCombo.setValue(patient.getGender());
    contactField.setText(patient.getContactNumber());
    emailField.setText(patient.getEmail());
    addressArea.setText(patient.getAddress());

    usernameField.clear();
    passwordField.clear();
    usernameField.setDisable(true);
    passwordField.setDisable(true);
  }

  @FXML
  private void handleClear() {
    currentPatient = null;
    firstNameField.clear();
    lastNameField.clear();
    dobPicker.setValue(null);
    genderCombo.setValue(null);
    contactField.clear();
    emailField.clear();
    addressArea.clear();
    usernameField.clear();
    passwordField.clear();

    usernameField.setDisable(false);
    passwordField.setDisable(false);

    patientsTable.getSelectionModel().clearSelection();
    hideForm();
  }

  @FXML
  private void handleSave() {
    if (!isPatientValid()) {
      showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all required fields.");
      return;
    }

    // Additional validation for email format
    if (!isValidEmail(emailField.getText())) {
      showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter a valid email address.");
      return;
    }

    Patient patient = new Patient();
    patient.setFirstName(firstNameField.getText().trim());
    patient.setLastName(lastNameField.getText().trim());
    patient.setDob(dobPicker.getValue());
    patient.setGender(genderCombo.getValue());
    patient.setContactNumber(contactField.getText().trim());
    patient.setEmail(emailField.getText().trim()); // Make sure email is trimmed
    patient.setAddress(addressArea.getText().trim());

    boolean success;
    if (currentPatient == null) {
      if (usernameField.getText().isEmpty() || passwordField.getText().isEmpty()) {
        showAlert(Alert.AlertType.ERROR, "Error", "Username and password are required for new patients.");
        return;
      }

      System.out.println("Adding new patient with email: " + patient.getEmail());

      success = patientDAO.addPatient(patient, usernameField.getText().trim(), passwordField.getText());
    } else {
      patient.setId(currentPatient.getId());
      patient.setUserId(currentPatient.getUserId());
      success = patientDAO.updatePatient(patient);
    }

    if (success) {
      showAlert(Alert.AlertType.INFORMATION, "Success",
          currentPatient == null ? "Patient added successfully." : "Patient updated successfully.");
      handleClear();
      loadPatients();
    } else {
      showAlert(Alert.AlertType.ERROR, "Error",
          currentPatient == null ? "Failed to add patient." : "Failed to update patient.");
    }
  }

  private void handleDeletePatient(Patient patient) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Confirm Delete");
    alert.setHeaderText("Delete Patient");
    alert.setContentText("Are you sure you want to delete this patient?");

    Optional<ButtonType> result = alert.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {
      boolean success = patientDAO.deletePatient(patient.getId());
      if (success) {
        loadPatients();
        handleClear();
        showAlert(Alert.AlertType.INFORMATION, "Success", "Patient deleted successfully.");
      } else {
        showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete patient.");
      }
    }
  }

  private boolean isPatientValid() {
    return firstNameField.getText() != null && !firstNameField.getText().trim().isEmpty()
        && lastNameField.getText() != null && !lastNameField.getText().trim().isEmpty() && dobPicker.getValue() != null
        && genderCombo.getValue() != null && !genderCombo.getValue().trim().isEmpty() && contactField.getText() != null
        && !contactField.getText().trim().isEmpty() && emailField.getText() != null
        && !emailField.getText().trim().isEmpty() && addressArea.getText() != null
        && !addressArea.getText().trim().isEmpty();
  }

  // Add email validation method
  private boolean isValidEmail(String email) {
    if (email == null || email.trim().isEmpty()) {
      return false;
    }
    // Basic email validation pattern
    return email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
  }

  private void showAlert(Alert.AlertType alertType, String title, String content) {
    Alert alert = new Alert(alertType);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(content);
    alert.showAndWait();
  }
}