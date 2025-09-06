package com.pharmacy.dao;

import com.pharmacy.model.Doctor;
import java.util.List;

public interface DoctorDAO {
    List<Doctor> getAllDoctors();
    Doctor getDoctorById(int id);
    void addDoctor(Doctor doctor, String password);
    void updateDoctor(Doctor doctor);
    void deleteDoctor(int id);
    List<Doctor> searchDoctors(String searchTerm);
}