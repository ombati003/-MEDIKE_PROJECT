package com.pharmacy.service.patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import com.pharmacy.model.doctor.Prescription;
import com.pharmacy.service.doctor.PrescriptionDetail;
import com.pharmacy.util.DbConnection;

public class PatientPrescriptionService {

    public List<Prescription> getPrescriptionsForPatient(int patientId) throws SQLException {
        List<Prescription> prescriptions = new ArrayList<>();

        // Fix the SQL query to properly get prescriptions for a patient
        String sql = "SELECT p.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name "
                + "FROM prescriptions p " + "JOIN doctors d ON p.doctor_id = d.user_id " + "WHERE p.patient_id = ? "
                + "ORDER BY p.issue_date DESC";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientId);
            System.out.println("Searching prescriptions for patient ID: " + patientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    prescriptions.add(extractPrescriptionFromResultSet(rs));
                }
                System.out.println("Found " + count + " prescriptions");
            }
        }

        return prescriptions;
    }

    public List<Prescription> getActivePrescriptionsForPatient(int patientId) throws SQLException {
        List<Prescription> prescriptions = new ArrayList<>();

        // Fix the SQL query to properly get active prescriptions
        String sql = "SELECT p.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name "
                + "FROM prescriptions p " + "JOIN doctors d ON p.doctor_id = d.user_id "
                + "WHERE p.patient_id = ? AND p.status = 'ACTIVE' " + "ORDER BY p.issue_date DESC";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    prescriptions.add(extractPrescriptionFromResultSet(rs));
                }
            }
        }

        return prescriptions;
    }

    // Search prescriptions with specified criteria
    public List<Prescription> searchPrescriptions(int patientId, String searchTerm, String status) throws SQLException {
        List<Prescription> prescriptions = new ArrayList<>();

        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT p.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name "
                        + "FROM prescriptions p " + "JOIN doctors d ON p.doctor_id = d.user_id "
                        + "WHERE p.patient_id = ? ");

        // Add filters if provided
        if (searchTerm != null && !searchTerm.isEmpty()) {
            sqlBuilder.append("AND (d.first_name LIKE ? OR d.last_name LIKE ?) ");
        }

        if (status != null && !status.isEmpty() && !"All".equals(status)) {
            sqlBuilder.append("AND p.status = ? ");
        }

        sqlBuilder.append("ORDER BY p.issue_date DESC");

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {

            int paramIndex = 1;
            pstmt.setInt(paramIndex++, patientId);

            if (searchTerm != null && !searchTerm.isEmpty()) {
                String searchPattern = "%" + searchTerm + "%";
                pstmt.setString(paramIndex++, searchPattern);
                pstmt.setString(paramIndex++, searchPattern);
            }

            if (status != null && !status.isEmpty() && !"All".equals(status)) {
                pstmt.setString(paramIndex++, status);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    prescriptions.add(extractPrescriptionFromResultSet(rs));
                }
            }
        }

        return prescriptions;
    }

    public Prescription getPrescriptionById(int prescriptionId) throws SQLException {
        String sql = "SELECT p.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name, "
                + "pat.first_name as patient_first_name, pat.last_name as patient_last_name " + "FROM prescriptions p "
                + "JOIN doctors d ON p.doctor_id = d.user_id " + "JOIN patients pat ON p.patient_id = pat.id "
                + "WHERE p.prescription_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, prescriptionId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractPrescriptionFromResultSet(rs);
                }
            }
        }

        return null;
    }

    public boolean markPrescriptionAsFilled(int prescriptionId) throws SQLException {
        String sql = "UPDATE prescriptions SET status = 'FILLED' WHERE prescription_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, prescriptionId);
            int affectedRows = pstmt.executeUpdate();

            return affectedRows > 0;
        }
    }

    // Method for updating prescription status
    public boolean updatePrescriptionStatus(int prescriptionId, String status) throws SQLException {
        String sql = "UPDATE prescriptions SET status = ? WHERE prescription_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, prescriptionId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public List<PrescriptionDetail> getPrescriptionDetails(int prescriptionId) throws SQLException {
        List<PrescriptionDetail> details = new ArrayList<>();

        String sql = "SELECT pd.*, m.name as medicine_name, m.description as medicine_description, m.price as medicine_price "
                + "FROM prescription_details pd " + "JOIN medicines m ON pd.medicine_id = m.medicine_id "
                + "WHERE pd.prescription_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, prescriptionId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    PrescriptionDetail detail = extractPrescriptionDetailFromResultSet(rs);
                    details.add(detail);
                }
            }
        }

        return details;
    }

    public boolean isOrderCreatedForPrescription(int prescriptionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE prescription_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, prescriptionId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    private Prescription extractPrescriptionFromResultSet(ResultSet rs) throws SQLException {
        Prescription prescription = new Prescription();
        prescription.setPrescriptionId(rs.getInt("prescription_id"));
        prescription.setPatientId(rs.getInt("patient_id"));
        prescription.setDoctorId(rs.getInt("doctor_id"));

        Timestamp issueDate = rs.getTimestamp("issue_date");
        if (issueDate != null) {
            prescription.setIssueDate(issueDate.toLocalDateTime());
        }

        prescription.setNotes(rs.getString("notes"));
        prescription.setStatus(rs.getString("status"));

        try {
            prescription.setDoctorFirstName(rs.getString("doctor_first_name"));
            prescription.setDoctorLastName(rs.getString("doctor_last_name"));
            prescription.setDoctorName(rs.getString("doctor_first_name") + " " + rs.getString("doctor_last_name"));
        } catch (SQLException e) {
            // Ignore if these columns don't exist
        }

        try {
            prescription.setPatientFirstName(rs.getString("patient_first_name"));
            prescription.setPatientLastName(rs.getString("patient_last_name"));
            prescription.setPatientName(rs.getString("patient_first_name") + " " + rs.getString("patient_last_name"));
        } catch (SQLException e) {
            // Ignore if these columns don't exist
        }

        try {
            prescription.setConsultationId(rs.getInt("consultation_id"));
        } catch (SQLException e) {
            // Ignore if column doesn't exist
        }

        return prescription;
    }

    private PrescriptionDetail extractPrescriptionDetailFromResultSet(ResultSet rs) throws SQLException {
        PrescriptionDetail detail = new PrescriptionDetail();
        detail.setId(rs.getInt("id"));
        detail.setPrescriptionId(rs.getInt("prescription_id"));
        detail.setMedicineId(rs.getInt("medicine_id"));
        detail.setDosage(rs.getString("dosage"));
        detail.setDuration(rs.getString("duration"));
        detail.setInstructions(rs.getString("instructions"));

        // Additional fields
        detail.setMedicineName(rs.getString("medicine_name"));
        detail.setMedicineDescription(rs.getString("medicine_description"));
        detail.setMedicinePrice(rs.getDouble("medicine_price"));

        return detail;
    }
}