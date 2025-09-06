package com.pharmacy.service.doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.pharmacy.model.doctor.Prescription;
import com.pharmacy.util.DbConnection;

public class PrescriptionService {

    public List<Prescription> getPrescriptionsForDoctor(int doctorId) throws SQLException {
        List<Prescription> prescriptions = new ArrayList<>();

        String sql = "SELECT p.*, pa.first_name as patient_first_name, pa.last_name as patient_last_name "
                + "FROM prescriptions p " + "JOIN patients pa ON p.patient_id = pa.id " + "WHERE p.doctor_id = ? "
                + "ORDER BY p.issue_date DESC";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, doctorId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    prescriptions.add(extractPrescriptionFromResultSet(rs));
                }
            }
        }

        return prescriptions;
    }

    public List<Prescription> searchPrescriptions(int doctorId, String searchTerm, LocalDate date, String status)
            throws SQLException {
        List<Prescription> prescriptions = new ArrayList<>();

        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT p.*, pa.first_name as patient_first_name, pa.last_name as patient_last_name "
                        + "FROM prescriptions p " + "JOIN patients pa ON p.patient_id = pa.id "
                        + "WHERE p.doctor_id = ? ");

        // Add filters if provided
        if (searchTerm != null && !searchTerm.isEmpty()) {
            sqlBuilder.append("AND (pa.first_name LIKE ? OR pa.last_name LIKE ?) ");
        }

        if (date != null) {
            sqlBuilder.append("AND DATE(p.issue_date) = ? ");
        }

        if (status != null && !status.isEmpty() && !"All".equals(status)) {
            sqlBuilder.append("AND p.status = ? ");
        }

        sqlBuilder.append("ORDER BY p.issue_date DESC");

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {

            int paramIndex = 1;
            pstmt.setInt(paramIndex++, doctorId);

            if (searchTerm != null && !searchTerm.isEmpty()) {
                String searchPattern = "%" + searchTerm + "%";
                pstmt.setString(paramIndex++, searchPattern);
                pstmt.setString(paramIndex++, searchPattern);
            }

            if (date != null) {
                pstmt.setString(paramIndex++, date.toString());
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

    // Overloaded method for PrescriptionsController
    public List<Prescription> searchPrescriptions(int doctorId, String searchTerm, String status) throws SQLException {
        // This overload method calls the main method with null date
        return searchPrescriptions(doctorId, searchTerm, null, status);
    }

    public Prescription getPrescriptionById(int prescriptionId) throws SQLException {
        String sql = "SELECT p.*, pa.first_name as patient_first_name, pa.last_name as patient_last_name, "
                + "d.first_name as doctor_first_name, d.last_name as doctor_last_name " + "FROM prescriptions p "
                + "JOIN patients pa ON p.patient_id = pa.id " + "JOIN doctors d ON p.doctor_id = d.id "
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

    public List<Prescription> getPrescriptionsForPatient(int patientId, int doctorId) throws SQLException {
        List<Prescription> prescriptions = new ArrayList<>();

        String sql = "SELECT p.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name "
                + "FROM prescriptions p " + "JOIN doctors d ON p.doctor_id = d.id "
                + "WHERE p.patient_id = ? AND p.doctor_id = ? " + "ORDER BY p.issue_date DESC";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientId);
            pstmt.setInt(2, doctorId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    prescriptions.add(extractPrescriptionFromResultSet(rs));
                }
            }
        }

        return prescriptions;
    }

    public int createPrescription(Prescription prescription, List<PrescriptionDetail> details) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int prescriptionId = 0;

        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);

            // Insert prescription
            String insertPrescriptionSql = "INSERT INTO prescriptions (patient_id, doctor_id, issue_date, notes, status, consultation_id) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            pstmt = conn.prepareStatement(insertPrescriptionSql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, prescription.getPatientId());
            pstmt.setInt(2, prescription.getDoctorId());
            pstmt.setTimestamp(3, Timestamp.valueOf(prescription.getIssueDate()));
            pstmt.setString(4, prescription.getNotes());
            pstmt.setString(5, prescription.getStatus());
            pstmt.setInt(6, prescription.getConsultationId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    prescriptionId = rs.getInt(1);

                    // Insert prescription details
                    String insertDetailSql = "INSERT INTO prescription_details (prescription_id, medicine_id, dosage, duration, instructions) "
                            + "VALUES (?, ?, ?, ?, ?)";

                    PreparedStatement detailStmt = conn.prepareStatement(insertDetailSql);

                    for (PrescriptionDetail detail : details) {
                        detailStmt.setInt(1, prescriptionId);
                        detailStmt.setInt(2, detail.getMedicineId());
                        detailStmt.setString(3, detail.getDosage());
                        detailStmt.setString(4, detail.getDuration());
                        detailStmt.setString(5, detail.getInstructions());
                        detailStmt.addBatch();
                    }

                    detailStmt.executeBatch();
                    detailStmt.close();

                    conn.commit();
                }
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new SQLException("Error rolling back transaction", ex);
                }
            }
            throw e;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    /* ignored */ }
            }
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    /* ignored */ }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    /* ignored */ }
            }
        }

        return prescriptionId;
    }

    // Overloaded version without details for PrescriptionDetailController
    public int createPrescription(Prescription prescription) throws SQLException {
        List<PrescriptionDetail> emptyDetails = new ArrayList<>();
        return createPrescription(prescription, emptyDetails);
    }

    public boolean markConsultationPrescribed(int consultationId) throws SQLException {
        String sql = "UPDATE consultations SET status = 'PRESCRIBED' WHERE consultation_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, consultationId);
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

    // Method to add a single prescription detail - for PrescriptionDetailController
    public boolean addPrescriptionDetail(PrescriptionDetail detail) throws SQLException {
        String sql = "INSERT INTO prescription_details (prescription_id, medicine_id, dosage, duration, instructions) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, detail.getPrescriptionId());
            pstmt.setInt(2, detail.getMedicineId());
            pstmt.setString(3, detail.getDosage());
            pstmt.setString(4, detail.getDuration());
            pstmt.setString(5, detail.getInstructions());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Method for updating prescription - for PrescriptionDetailController
    public boolean updatePrescription(Prescription prescription) throws SQLException {
        String sql = "UPDATE prescriptions SET status = ?, notes = ? WHERE prescription_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, prescription.getStatus());
            pstmt.setString(2, prescription.getNotes());
            pstmt.setInt(3, prescription.getPrescriptionId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Method for updating prescription status - for PrescriptionsController
    public boolean updatePrescriptionStatus(int prescriptionId, String status) throws SQLException {
        String sql = "UPDATE prescriptions SET status = ? WHERE prescription_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, prescriptionId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Method to delete all prescription details - for PrescriptionDetailController
    public boolean deletePrescriptionDetails(int prescriptionId) throws SQLException {
        String sql = "DELETE FROM prescription_details WHERE prescription_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, prescriptionId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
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

        prescription.setStatus(rs.getString("status"));
        prescription.setNotes(rs.getString("notes"));

        // Set doctor fields if available
        try {
            prescription.setDoctorFirstName(rs.getString("doctor_first_name"));
            prescription.setDoctorLastName(rs.getString("doctor_last_name"));
            String doctorName = rs.getString("doctor_first_name") + " " + rs.getString("doctor_last_name");
            prescription.setDoctorName(doctorName);
        } catch (SQLException e) {
            // Ignore if fields don't exist
        }

        // Set patient fields if available
        try {
            prescription.setPatientFirstName(rs.getString("patient_first_name"));
            prescription.setPatientLastName(rs.getString("patient_last_name"));
            String patientName = rs.getString("patient_first_name") + " " + rs.getString("patient_last_name");
            prescription.setPatientName(patientName);
        } catch (SQLException e) {
            // Ignore if fields don't exist
        }

        // Set consultation ID if available
        try {
            prescription.setConsultationId(rs.getInt("consultation_id"));
        } catch (SQLException e) {
            // Ignore if field doesn't exist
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