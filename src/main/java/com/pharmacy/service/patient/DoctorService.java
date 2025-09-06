package com.pharmacy.service.patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pharmacy.model.Doctor;
import com.pharmacy.util.DbConnection;

public class DoctorService {

  public List<Doctor> getAllDoctors() throws SQLException {
    List<Doctor> doctors = new ArrayList<>();

    String sql = "SELECT * FROM doctors ORDER BY first_name, last_name";

    try (Connection conn = DbConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery()) {

      while (rs.next()) {
        doctors.add(extractDoctorFromResultSet(rs));
      }
    }

    return doctors;
  }

  public Doctor getDoctorById(int doctorId) throws SQLException {
    String sql = "SELECT * FROM doctors WHERE id = ?";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, doctorId);

      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          return extractDoctorFromResultSet(rs);
        }
      }
    }

    return null;
  }

  public List<Doctor> getDoctorsForPatient(int patientId) throws SQLException {
    // First, get the list of all doctors (this will be our fallback)
    List<Doctor> allDoctors = getAllDoctors();

    // Then, try to get doctors specifically associated with this patient
    List<Doctor> patientDoctors = new ArrayList<>();

    String sql = "SELECT DISTINCT d.* FROM doctors d " + "JOIN appointments a ON d.id = a.doctor_id "
        + "WHERE a.patient_id = ? " + "ORDER BY d.first_name, d.last_name";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, patientId);

      try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
          patientDoctors.add(extractDoctorFromResultSet(rs));
        }
      }
    }

    // If we found doctors for this patient, return that list
    // Otherwise, return all doctors
    return patientDoctors.isEmpty() ? allDoctors : patientDoctors;
  }

  public List<Doctor> searchDoctors(String searchTerm) throws SQLException {
    List<Doctor> doctors = new ArrayList<>();

    String sql = "SELECT * FROM doctors WHERE " + "first_name LIKE ? OR last_name LIKE ? OR specialty LIKE ? "
        + "ORDER BY first_name, last_name";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      String searchPattern = "%" + searchTerm + "%";
      pstmt.setString(1, searchPattern);
      pstmt.setString(2, searchPattern);
      pstmt.setString(3, searchPattern);

      try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
          doctors.add(extractDoctorFromResultSet(rs));
        }
      }
    }

    return doctors;
  }

  private Doctor extractDoctorFromResultSet(ResultSet rs) throws SQLException {
    Doctor doctor = new Doctor();
    doctor.setId(rs.getInt("id"));
    doctor.setUserId(rs.getInt("user_id"));
    doctor.setFirstName(rs.getString("first_name"));
    doctor.setLastName(rs.getString("last_name"));
    doctor.setSpecialty(rs.getString("specialty"));
    doctor.setContactNumber(rs.getString("contact_number"));
    doctor.setEmail(rs.getString("email"));
    return doctor;
  }
}