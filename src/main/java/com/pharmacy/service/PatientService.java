package com.pharmacy.service;

import com.pharmacy.model.Patient;
import com.pharmacy.util.DbConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientService {

    // patient register
    public void registerPatient(Patient patient) throws SQLException {
        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);

            // First insert into users table (Include email)
            String userSql = "INSERT INTO users (username, password, role, email) VALUES (?, ?, 'PATIENT', ?)";
            PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, patient.getUsername());
            userStmt.setString(2, patient.getPassword());
            userStmt.setString(3, patient.getEmail());

            userStmt.executeUpdate();
            ResultSet rs = userStmt.getGeneratedKeys();

            if (rs.next()) {
                int userId = rs.getInt(1);

                // Then insert into patients table
                String patientSql = "INSERT INTO patients (user_id, first_name, last_name, dob, gender, contact_number, email, address) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement patientStmt = conn.prepareStatement(patientSql);
                patientStmt.setInt(1, userId);
                patientStmt.setString(2, patient.getFirstName());
                patientStmt.setString(3, patient.getLastName());
                patientStmt.setDate(4, Date.valueOf(patient.getDob()));
                patientStmt.setString(5, patient.getGender());
                patientStmt.setString(6, patient.getContactNumber());
                patientStmt.setString(7, patient.getEmail());
                patientStmt.setString(8, patient.getAddress());

                patientStmt.executeUpdate();
                conn.commit();
            }
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public Patient getPatientById(int patientId) throws SQLException {
        String sql = "SELECT * FROM patients WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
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
        }

        return null;
    }

    public Patient getPatientByUserId(int userId) throws SQLException {
        Patient patient = null;

        String sql = "SELECT * FROM patients WHERE user_id = ?";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    patient = new Patient();
                    patient.setId(rs.getInt("id"));
                    patient.setUserId(rs.getInt("user_id"));
                    patient.setFirstName(rs.getString("first_name"));
                    patient.setLastName(rs.getString("last_name"));
                    patient.setDob(rs.getDate("dob") != null ? rs.getDate("dob").toLocalDate() : null);
                    patient.setGender(rs.getString("gender"));
                    patient.setContactNumber(rs.getString("contact_number"));
                    patient.setEmail(rs.getString("email"));
                    patient.setAddress(rs.getString("address"));
                }
            }
        }

        return patient;
    }

    public List<Patient> getAllPatients() throws SQLException {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patients";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Patient patient = new Patient();
                patient.setId(rs.getInt("id"));
                patient.setUserId(rs.getInt("user_id"));
                patient.setFirstName(rs.getString("first_name"));
                patient.setLastName(rs.getString("last_name"));
                patient.setDob(rs.getDate("dob") != null ? rs.getDate("dob").toLocalDate() : null);
                patient.setGender(rs.getString("gender"));
                patient.setContactNumber(rs.getString("contact_number"));
                patient.setEmail(rs.getString("email"));
                patient.setAddress(rs.getString("address"));
                patients.add(patient);
            }
        }

        return patients;
    }

    public String getPatientAddress(int patientId) throws SQLException {
        String sql = "SELECT address FROM patients WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("address");
                }
            }
        }

        return "";
    }
}