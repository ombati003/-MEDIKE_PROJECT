package com.pharmacy.dao;

import com.pharmacy.model.Patient;
import com.pharmacy.util.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAOImpl implements PatientDAO {

    @Override
    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT p.*, u.username FROM patients p JOIN users u ON p.user_id = u.id";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                patients.add(extractPatientFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }

    @Override
    public Patient getPatientById(int id) {
        String sql = "SELECT p.*, u.username FROM patients p JOIN users u ON p.user_id = u.id WHERE p.id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractPatientFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean addPatient(Patient patient, String username, String password) {
        Connection conn = null;
        try {
            System.out.println("Adding patient: " + patient.getFirstName() + " " + patient.getLastName()
                    + " with email: " + patient.getEmail());

            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);

            // Modified to include email in the users table insert
            String userSql = "INSERT INTO users (username, password, role, email) VALUES (?, ?, 'PATIENT', ?)";
            PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, username);
            userStmt.setString(2, password);
            userStmt.setString(3, patient.getEmail()); // Add email to users table

            int userRows = userStmt.executeUpdate();
            System.out.println("User rows affected: " + userRows);

            // Get the generated user ID
            ResultSet rs = userStmt.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                System.out.println("Generated user ID: " + userId);

                // Now insert the patient
                String patientSql = "INSERT INTO patients (user_id, first_name, last_name, dob, gender, contact_number, email, address) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement patientStmt = conn.prepareStatement(patientSql);
                patientStmt.setInt(1, userId);
                patientStmt.setString(2, patient.getFirstName());
                patientStmt.setString(3, patient.getLastName());
                patientStmt.setDate(4, patient.getDob() != null ? Date.valueOf(patient.getDob()) : null);
                patientStmt.setString(5, patient.getGender());
                patientStmt.setString(6, patient.getContactNumber());
                patientStmt.setString(7, patient.getEmail());
                patientStmt.setString(8, patient.getAddress());

                int patientRows = patientStmt.executeUpdate();
                System.out.println("Patient rows affected: " + patientRows);
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("SQL Error in addPatient: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public boolean updatePatient(Patient patient) {
        String sql = "UPDATE patients SET first_name=?, last_name=?, dob=?, gender=?, contact_number=?, email=?, address=? WHERE id=?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, patient.getFirstName());
            stmt.setString(2, patient.getLastName());
            stmt.setDate(3, patient.getDob() != null ? Date.valueOf(patient.getDob()) : null);
            stmt.setString(4, patient.getGender());
            stmt.setString(5, patient.getContactNumber());
            stmt.setString(6, patient.getEmail());
            stmt.setString(7, patient.getAddress());
            stmt.setInt(8, patient.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deletePatient(int id) {
        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);

            // First get the user_id
            String selectSql = "SELECT user_id FROM patients WHERE id = ?";
            PreparedStatement selectStmt = conn.prepareStatement(selectSql);
            selectStmt.setInt(1, id);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");

                // Delete patient first
                String patientSql = "DELETE FROM patients WHERE id = ?";
                PreparedStatement patientStmt = conn.prepareStatement(patientSql);
                patientStmt.setInt(1, id);
                patientStmt.executeUpdate();

                // Then delete user
                String userSql = "DELETE FROM users WHERE id = ?";
                PreparedStatement userStmt = conn.prepareStatement(userSql);
                userStmt.setInt(1, userId);
                userStmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public List<Patient> searchPatients(String searchTerm) {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT p.*, u.username FROM patients p JOIN users u ON p.user_id = u.id "
                + "WHERE p.first_name LIKE ? OR p.last_name LIKE ? OR p.email LIKE ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                patients.add(extractPatientFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }

    private Patient extractPatientFromResultSet(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getInt("id"));
        patient.setUserId(rs.getInt("user_id"));
        patient.setFirstName(rs.getString("first_name"));
        patient.setLastName(rs.getString("last_name"));
        Date dob = rs.getDate("dob");
        if (dob != null) {
            patient.setDob(dob.toLocalDate());
        }
        patient.setGender(rs.getString("gender"));
        patient.setContactNumber(rs.getString("contact_number"));
        patient.setEmail(rs.getString("email"));
        patient.setAddress(rs.getString("address"));
        return patient;
    }
}