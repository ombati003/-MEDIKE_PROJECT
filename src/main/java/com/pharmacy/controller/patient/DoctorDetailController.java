package com.pharmacy.controller.patient;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import com.pharmacy.model.Doctor;
import com.pharmacy.service.patient.AppointmentService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DoctorDetailController implements Initializable {

    @FXML
    private Label doctorNameLabel;
    @FXML
    private Label specialtyLabel;
    @FXML
    private Label contactLabel;
    @FXML
    private Label emailLabel;
    @FXML
    private Label appointmentCountLabel;

    private Doctor doctor;
    private int patientId;
    private AppointmentService appointmentService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        appointmentService = new AppointmentService();
    }

    public void initData(Doctor doctor, int patientId) {
        this.doctor = doctor;
        this.patientId = patientId;

        doctorNameLabel.setText("Dr. " + doctor.getFirstName() + " " + doctor.getLastName());
        specialtyLabel.setText(doctor.getSpecialty());
        contactLabel.setText(doctor.getContactNumber());
        emailLabel.setText(doctor.getEmail());

        // Get appointment count
        try {
            int count = appointmentService.getAppointmentCountForDoctorAndPatient(doctor.getId(), patientId);
            appointmentCountLabel.setText(String.valueOf(count));
        } catch (SQLException e) {
            e.printStackTrace();
            appointmentCountLabel.setText("N/A");
        }
    }

    @FXML
    private void handleClose() {
        ((Stage) doctorNameLabel.getScene().getWindow()).close();
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public int getPatientId() {
        return patientId;
    }
}