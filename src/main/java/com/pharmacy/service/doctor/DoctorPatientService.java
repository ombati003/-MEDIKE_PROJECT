package com.pharmacy.service.doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pharmacy.model.Patient;
import com.pharmacy.util.DbConnection;

public class DoctorPatientService {

  public List<Patient> getPatientsForDoctor(int doctorId) throws SQLException {
    List<Patient> patients = new ArrayList<>();

    String sql = "SELECT DISTINCT p.* FROM patients p " + "LEFT JOIN users u ON p.user_id = u.id "
        + "LEFT JOIN appointments a ON u.id = a.patient_id " + "LEFT JOIN consultations c ON p.id = c.patient_id "
        + "WHERE a.doctor_id = ? OR c.doctor_id = ? " + "ORDER BY p.first_name, p.last_name";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, doctorId);
      pstmt.setInt(2, doctorId);

      try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
          patients.add(extractPatientFromResultSet(rs));
        }
      }
    }

    return patients;
  }

  public List<Patient> searchPatients(int doctorId, String searchTerm) throws SQLException {
    List<Patient> patients = new ArrayList<>();

    // Fixed SQL query for search
    String sql = "SELECT DISTINCT p.* FROM patients p " + "LEFT JOIN users u ON p.user_id = u.id "
        + "LEFT JOIN appointments a ON u.id = a.patient_id " + "LEFT JOIN consultations c ON p.id = c.patient_id "
        + "WHERE (a.doctor_id = ? OR c.doctor_id = ?) AND "
        + "(p.first_name LIKE ? OR p.last_name LIKE ? OR p.contact_number LIKE ? OR p.email LIKE ?) "
        + "ORDER BY p.first_name, p.last_name";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      String searchPattern = "%" + searchTerm + "%";

      pstmt.setInt(1, doctorId);
      pstmt.setInt(2, doctorId);
      pstmt.setString(3, searchPattern);
      pstmt.setString(4, searchPattern);
      pstmt.setString(5, searchPattern);
      pstmt.setString(6, searchPattern);

      try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
          patients.add(extractPatientFromResultSet(rs));
        }
      }
    }

    return patients;
  }

  private Patient extractPatientFromResultSet(ResultSet rs) throws SQLException {
    Patient patient = new Patient();
    patient.setId(rs.getInt("id"));
    patient.setUserId(rs.getInt("user_id"));
    patient.setFirstName(rs.getString("first_name"));
    patient.setLastName(rs.getString("last_name"));

    java.sql.Date dobSql = rs.getDate("dob");
    if (dobSql != null) {
      patient.setDob(dobSql.toLocalDate());
    }

    patient.setGender(rs.getString("gender"));
    patient.setContactNumber(rs.getString("contact_number"));
    patient.setEmail(rs.getString("email"));
    patient.setAddress(rs.getString("address"));

    return patient;
  }
}