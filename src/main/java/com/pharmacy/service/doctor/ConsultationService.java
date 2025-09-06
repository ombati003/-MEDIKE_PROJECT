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
import com.pharmacy.model.doctor.Consultation;
import com.pharmacy.util.DbConnection;

public class ConsultationService {

    public Consultation createConsultationFromAppointment(int appointmentId) throws SQLException {
        Consultation consultation = null;

        String getAppointmentSql = "SELECT a.*, p.id as patient_table_id FROM appointments a "
                + "JOIN patients p ON a.patient_id = p.user_id " + "WHERE a.id = ?";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(getAppointmentSql)) {

            pstmt.setInt(1, appointmentId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Create consultation object with patient ID from patients table
                    consultation = new Consultation();
                    consultation.setPatientId(rs.getInt("patient_table_id"));
                    consultation.setDoctorId(rs.getInt("doctor_id"));
                    consultation.setAppointmentTime(rs.getTimestamp("appointment_time").toLocalDateTime());
                    consultation.setReason(rs.getString("reason"));
                    consultation.setStatus("SCHEDULED"); // Default status
                    consultation.setNotes(rs.getString("notes"));

                    // Insert consultation
                    String createConsultSql = "INSERT INTO consultations (patient_id, doctor_id, appointment_time, reason, status, notes) "
                            + "VALUES (?, ?, ?, ?, ?, ?)";

                    try (PreparedStatement insertStmt = conn.prepareStatement(createConsultSql,
                            Statement.RETURN_GENERATED_KEYS)) {
                        insertStmt.setInt(1, consultation.getPatientId());
                        insertStmt.setInt(2, consultation.getDoctorId());
                        insertStmt.setTimestamp(3, Timestamp.valueOf(consultation.getAppointmentTime()));
                        insertStmt.setString(4, consultation.getReason());
                        insertStmt.setString(5, consultation.getStatus());
                        insertStmt.setString(6, consultation.getNotes());

                        int affectedRows = insertStmt.executeUpdate();

                        if (affectedRows > 0) {
                            try (ResultSet generatedKeys = insertStmt.getGeneratedKeys()) {
                                if (generatedKeys.next()) {
                                    consultation.setConsultationId(generatedKeys.getInt(1));

                                    // Update appointment status
                                    String updateAppointmentSql = "UPDATE appointments SET status = 'CONVERTED' WHERE id = ?";
                                    try (PreparedStatement updateStmt = conn.prepareStatement(updateAppointmentSql)) {
                                        updateStmt.setInt(1, appointmentId);
                                        updateStmt.executeUpdate();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return consultation;
    }

    public Consultation createConsultationFromAppointmentWithPatientId(int appointmentId, int patientId)
            throws SQLException {
        Consultation consultation = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);

            // Get appointment details
            String getAppointmentSql = "SELECT * FROM appointments WHERE id = ?";
            pstmt = conn.prepareStatement(getAppointmentSql);
            pstmt.setInt(1, appointmentId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                // Create new consultation from appointment
                String insertSql = "INSERT INTO consultations (patient_id, doctor_id, appointment_time, reason, status, notes) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";

                PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
                insertStmt.setInt(1, patientId);
                insertStmt.setInt(2, rs.getInt("doctor_id"));
                insertStmt.setTimestamp(3, rs.getTimestamp("appointment_time"));
                insertStmt.setString(4, rs.getString("reason"));
                insertStmt.setString(5, "SCHEDULED"); // Default to SCHEDULED
                insertStmt.setString(6, rs.getString("notes"));

                int affectedRows = insertStmt.executeUpdate();

                if (affectedRows > 0) {
                    ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        int consultationId = generatedKeys.getInt(1);

                        // Get the doctor and patient details for the result object
                        String getDetailsSql = "SELECT p.first_name as patient_first_name, p.last_name as patient_last_name, "
                                + "d.first_name as doctor_first_name, d.last_name as doctor_last_name "
                                + "FROM patients p " + "JOIN doctors d ON d.user_id = ? " + "WHERE p.id = ?";

                        PreparedStatement detailsStmt = conn.prepareStatement(getDetailsSql);
                        detailsStmt.setInt(1, rs.getInt("doctor_id"));
                        detailsStmt.setInt(2, patientId);
                        ResultSet detailsRs = detailsStmt.executeQuery();

                        String patientFirstName = "";
                        String patientLastName = "";
                        String doctorFirstName = "";
                        String doctorLastName = "";

                        if (detailsRs.next()) {
                            patientFirstName = detailsRs.getString("patient_first_name");
                            patientLastName = detailsRs.getString("patient_last_name");
                            doctorFirstName = detailsRs.getString("doctor_first_name");
                            doctorLastName = detailsRs.getString("doctor_last_name");
                        }
                        detailsRs.close();
                        detailsStmt.close();

                        // Update appointment status to CONVERTED
                        String updateSql = "UPDATE appointments SET status = 'CONVERTED' WHERE id = ?";
                        PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                        updateStmt.setInt(1, appointmentId);
                        updateStmt.executeUpdate();
                        updateStmt.close();

                        // Create and return the new consultation object
                        consultation = new Consultation();
                        consultation.setConsultationId(consultationId);
                        consultation.setPatientId(patientId);
                        consultation.setDoctorId(rs.getInt("doctor_id"));
                        consultation.setAppointmentTime(rs.getTimestamp("appointment_time").toLocalDateTime());
                        consultation.setReason(rs.getString("reason"));
                        consultation.setStatus("SCHEDULED");
                        consultation.setNotes(rs.getString("notes"));
                        consultation.setPatientFirstName(patientFirstName);
                        consultation.setPatientLastName(patientLastName);
                        consultation.setDoctorFirstName(doctorFirstName);
                        consultation.setDoctorLastName(doctorLastName);

                        // Commit the transaction
                        conn.commit();
                    }
                    generatedKeys.close();
                }
                insertStmt.close();
            }
        } catch (SQLException e) {
            // Roll back the transaction if something goes wrong
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new SQLException("Error rolling back transaction", ex);
                }
            }
            throw e;
        } finally {
            // Close resources and restore auto-commit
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

        return consultation;
    }

    public List<Consultation> getConsultationsForDoctor(int doctorId) throws SQLException {
        List<Consultation> consultations = new ArrayList<>();

        String sql = "SELECT c.*, p.first_name as patient_first_name, p.last_name as patient_last_name "
                + "FROM consultations c " + "JOIN patients p ON c.patient_id = p.id " + "WHERE c.doctor_id = ? "
                + "ORDER BY c.appointment_time DESC";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, doctorId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    consultations.add(extractConsultationFromResultSet(rs));
                }
            }
        }

        return consultations;
    }

    public List<Consultation> searchConsultations(int doctorId, String searchTerm, LocalDate date, String status)
            throws SQLException {
        List<Consultation> consultations = new ArrayList<>();

        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT c.*, p.first_name as patient_first_name, p.last_name as patient_last_name "
                        + "FROM consultations c " + "JOIN patients p ON c.patient_id = p.id "
                        + "WHERE c.doctor_id = ? ");

        // Add filters if provided
        if (searchTerm != null && !searchTerm.isEmpty()) {
            sqlBuilder.append("AND (p.first_name LIKE ? OR p.last_name LIKE ?) ");
        }

        if (date != null) {
            sqlBuilder.append("AND DATE(c.appointment_time) = ? ");
        }

        if (status != null && !status.isEmpty()) {
            sqlBuilder.append("AND c.status = ? ");
        }

        sqlBuilder.append("ORDER BY c.appointment_time DESC");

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

            if (status != null && !status.isEmpty()) {
                pstmt.setString(paramIndex++, status);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    consultations.add(extractConsultationFromResultSet(rs));
                }
            }
        }

        return consultations;
    }

    public Consultation getConsultationById(int consultationId) throws SQLException {
        String sql = "SELECT c.*, p.first_name as patient_first_name, p.last_name as patient_last_name, "
                + "d.first_name as doctor_first_name, d.last_name as doctor_last_name " + "FROM consultations c "
                + "JOIN patients p ON c.patient_id = p.id " + "JOIN doctors d ON c.doctor_id = d.user_id "
                + "WHERE c.consultation_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, consultationId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractConsultationFromResultSet(rs);
                }
            }
        }

        return null;
    }

    public void createConsultation(Consultation consultation) throws SQLException {
        String sql = "INSERT INTO consultations (patient_id, doctor_id, appointment_time, reason, status, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, consultation.getPatientId());
            pstmt.setInt(2, consultation.getDoctorId());
            pstmt.setTimestamp(3, Timestamp.valueOf(consultation.getAppointmentTime()));
            pstmt.setString(4, consultation.getReason());
            pstmt.setString(5, consultation.getStatus());
            pstmt.setString(6, consultation.getNotes());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating consultation failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    consultation.setConsultationId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating consultation failed, no ID obtained.");
                }
            }
        }
    }

    public void updateConsultation(Consultation consultation) throws SQLException {
        String sql = "UPDATE consultations "
                + "SET patient_id = ?, appointment_time = ?, reason = ?, status = ?, notes = ?, "
                + "updated_at = CURRENT_TIMESTAMP " + "WHERE consultation_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, consultation.getPatientId());
            pstmt.setTimestamp(2, Timestamp.valueOf(consultation.getAppointmentTime()));
            pstmt.setString(3, consultation.getReason());
            pstmt.setString(4, consultation.getStatus());
            pstmt.setString(5, consultation.getNotes());
            pstmt.setInt(6, consultation.getConsultationId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Updating consultation failed, no rows affected.");
            }
        }
    }

    public void deleteConsultation(int consultationId) throws SQLException {
        String sql = "DELETE FROM consultations WHERE consultation_id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, consultationId);
            pstmt.executeUpdate();
        }
    }

    public List<Consultation> getConsultationsForPatient(int patientId, int doctorId) throws SQLException {
        List<Consultation> consultations = new ArrayList<>();

        String sql = "SELECT c.* " + "FROM consultations c " + "WHERE c.patient_id = ? AND c.doctor_id = ? "
                + "ORDER BY c.appointment_time DESC";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientId);
            pstmt.setInt(2, doctorId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    consultations.add(extractConsultationFromResultSet(rs));
                }
            }
        }

        return consultations;
    }

    private Consultation extractConsultationFromResultSet(ResultSet rs) throws SQLException {
        Consultation consultation = new Consultation();
        consultation.setConsultationId(rs.getInt("consultation_id"));
        consultation.setPatientId(rs.getInt("patient_id"));
        consultation.setDoctorId(rs.getInt("doctor_id"));
        consultation.setAppointmentTime(rs.getTimestamp("appointment_time").toLocalDateTime());
        consultation.setReason(rs.getString("reason"));
        consultation.setStatus(rs.getString("status"));
        consultation.setNotes(rs.getString("notes"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            consultation.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            consultation.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        try {
            consultation.setPatientFirstName(rs.getString("patient_first_name"));
            consultation.setPatientLastName(rs.getString("patient_last_name"));
        } catch (SQLException e) {
            // Ignore if columns don't exist
        }

        // These columns might not be present in all queries
        try {
            consultation.setDoctorFirstName(rs.getString("doctor_first_name"));
            consultation.setDoctorLastName(rs.getString("doctor_last_name"));
        } catch (SQLException e) {
            // Ignore if columns don't exist
        }

        return consultation;
    }
}