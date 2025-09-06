package com.pharmacy.dao;

import com.pharmacy.model.Patient;
import java.util.List;

public interface PatientDAO {
    List<Patient> getAllPatients();
    Patient getPatientById(int id);
    boolean addPatient(Patient patient, String username, String password);
    boolean updatePatient(Patient patient);
    boolean deletePatient(int id);
    List<Patient> searchPatients(String searchTerm);
}