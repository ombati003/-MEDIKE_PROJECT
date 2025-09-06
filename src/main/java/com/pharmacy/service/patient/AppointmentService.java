package com.pharmacy.service.patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.pharmacy.util.DbConnection;

public class AppointmentService {
    private static final Logger LOGGER = Logger.getLogger(AppointmentService.class.getName());

    public List<Appointment> getAppointmentsForPatient(int patientId) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT a.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name "
            + "FROM appointments a " 
            + "JOIN doctors d ON a.doctor_id = d.user_id "
            + "JOIN patients p ON a.patient_id = p.user_id " 
            + "WHERE p.id = ? " 
            + "ORDER BY a.appointment_time DESC";

        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            LOGGER.info("Fetching appointments for patient ID: " + patientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    appointments.add(extractAppointmentFromResultSet(rs));
                }
                LOGGER.info("Found " + count + " appointments for patient ID: " + patientId);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching appointments for patient ID: " + patientId, e);
            throw e;
        }

        return appointments;
    }

    public int getUserIdFromPatientId(int patientId) throws SQLException {
        String sql = "SELECT user_id, first_name, last_name FROM patients WHERE id = ?";

        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Integer userId = rs.getObject("user_id", Integer.class);
                    String firstName = rs.getString("first_name");
                    String lastName = rs.getString("last_name");
                    
                    if (userId != null) {
                        LOGGER.info(String.format(
                            "Successfully retrieved user ID for patient: %s %s (Patient ID: %d, User ID: %d)", 
                            firstName, lastName, patientId, userId
                        ));
                        return userId;
                    } else {
                        LOGGER.warning(String.format(
                            "User ID is null for patient: %s %s (Patient ID: %d)", 
                            firstName, lastName, patientId
                        ));
                        throw new SQLException("Invalid patient record: User ID is null for patient ID " + patientId);
                    }
                } else {
                    LOGGER.severe("No patient found with ID: " + patientId);
                    throw new SQLException("No patient found with ID: " + patientId);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving user ID for patient ID: " + patientId, e);
            throw e;
        }
    }

    public void createAppointment(Appointment appointment) throws SQLException {
        // Validate patient ID first
        if (appointment.getPatientId() <= 0) {
            LOGGER.severe("Invalid patient ID: " + appointment.getPatientId());
            throw new SQLException("Invalid patient ID: " + appointment.getPatientId());
        }

        // Get the user_id for the patient from the patients table
        int userId = getUserIdFromPatientId(appointment.getPatientId());
        if (userId == -1) {
            LOGGER.severe("Could not find user_id for patient ID: " + appointment.getPatientId());
            throw new SQLException("Could not find user_id for patient ID: " + appointment.getPatientId() + 
                                   ". Please verify the patient exists in the database.");
        }

        String sql = "INSERT INTO appointments (doctor_id, patient_id, appointment_time, status, reason, notes, created_at) "
            + "VALUES (?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, appointment.getDoctorId());
            pstmt.setInt(2, userId); // Use user_id as patient_id in appointments table
            pstmt.setTimestamp(3, Timestamp.valueOf(appointment.getAppointmentTime()));
            pstmt.setString(4, appointment.getStatus());
            pstmt.setString(5, appointment.getReason());
            pstmt.setString(6, appointment.getNotes());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                LOGGER.severe("Creating appointment failed, no rows affected.");
                throw new SQLException("Creating appointment failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    appointment.setId(generatedKeys.getInt(1));
                    LOGGER.info("Successfully created appointment with ID: " + appointment.getId());
                } else {
                    LOGGER.severe("Creating appointment failed, no ID obtained.");
                    throw new SQLException("Creating appointment failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating appointment", e);
            throw e;
        }
    }

    public int findConsultationIdFromAppointment(int appointmentId) throws SQLException {
        String sql = "SELECT consultation_id FROM consultations c "
            + "JOIN appointments a ON a.appointment_time = c.appointment_time " 
            + "WHERE a.id = ? LIMIT 1";

        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, appointmentId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("consultation_id");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding consultation ID for appointment ID: " + appointmentId, e);
            throw e;
        }
        return -1;
    }

    public boolean hasActiveAppointment(int patientId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments a " 
            + "JOIN patients p ON a.patient_id = p.user_id "
            + "WHERE p.id = ? AND a.status = 'SCHEDULED'";

        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    boolean hasActive = rs.getInt(1) > 0;
                    LOGGER.info("Patient ID " + patientId + " has active appointment: " + hasActive);
                    return hasActive;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking active appointments for patient ID: " + patientId, e);
            throw e;
        }
        return false;
    }

    public Appointment getActiveAppointment(int patientId) throws SQLException {
        String sql = "SELECT a.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name "
            + "FROM appointments a " 
            + "JOIN doctors d ON a.doctor_id = d.user_id "
            + "JOIN patients p ON a.patient_id = p.user_id " 
            + "WHERE p.id = ? AND a.status = 'SCHEDULED' "
            + "ORDER BY a.appointment_time ASC LIMIT 1";

        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractAppointmentFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting active appointment for patient ID: " + patientId, e);
            throw e;
        }
        return null;
    }

    public List<Appointment> searchAppointments(int patientId, LocalDate date, String status) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();

        StringBuilder sqlBuilder = new StringBuilder(
            "SELECT a.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name "
            + "FROM appointments a "
            + "JOIN doctors d ON a.doctor_id = d.user_id "
            + "JOIN patients p ON a.patient_id = p.user_id "
            + "WHERE p.id = ? ");

        // Add filters if provided
        if (date != null) {
            sqlBuilder.append("AND DATE(a.appointment_time) = ? ");
        }

        if (status != null && !status.isEmpty() && !status.equals("All")) {
            sqlBuilder.append("AND a.status = ? ");
        }

        sqlBuilder.append("ORDER BY a.appointment_time DESC");

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {

            int paramIndex = 1;
            pstmt.setInt(paramIndex++, patientId);

            if (date != null) {
                pstmt.setString(paramIndex++, date.toString());
            }

            if (status != null && !status.isEmpty() && !status.equals("All")) {
                pstmt.setString(paramIndex++, status);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    appointments.add(extractAppointmentFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching appointments for patient ID: " + patientId, e);
            throw e;
        }

        return appointments;
    }

    public void updateAppointmentStatus(int appointmentId, String status) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";

        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, appointmentId);

            int updatedRows = pstmt.executeUpdate();
            
            if (updatedRows == 0) {
                LOGGER.warning("No appointment found with ID: " + appointmentId);
                throw new SQLException("No appointment found with ID: " + appointmentId);
            }

            LOGGER.info("Updated appointment " + appointmentId + " status to: " + status);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating appointment status", e);
            throw e;
        }
    }

    public int getAppointmentCountForDoctorAndPatient(int doctorId, int patientId) throws SQLException {
        // Get the user_id for the patient
        int userId = getUserIdFromPatientId(patientId);
        if (userId == -1) {
            return 0;
        }

        String sql = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND patient_id = ?";

        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, doctorId);
            pstmt.setInt(2, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting appointments for doctor " + doctorId + " and patient " + patientId, e);
            throw e;
        }

        return 0;
    }

    public Appointment getAppointmentById(int appointmentId) throws SQLException {
        String sql = "SELECT a.*, d.first_name as doctor_first_name, d.last_name as doctor_last_name, "
            + "p.first_name as patient_first_name, p.last_name as patient_last_name " 
            + "FROM appointments a "
            + "JOIN doctors d ON a.doctor_id = d.user_id "
            + "JOIN patients p ON a.patient_id = p.user_id "
            + "WHERE a.id = ?";

        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointmentId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractAppointmentFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting appointment by ID: " + appointmentId, e);
            throw e;
        }

        return null;
    }

    private Appointment extractAppointmentFromResultSet(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setId(rs.getInt("id"));
        appointment.setDoctorId(rs.getInt("doctor_id"));
        appointment.setPatientId(rs.getInt("patient_id"));

        Timestamp appointmentTimeStamp = rs.getTimestamp("appointment_time");
        if (appointmentTimeStamp != null) {
            appointment.setAppointmentTime(appointmentTimeStamp.toLocalDateTime());
        }

        appointment.setStatus(rs.getString("status"));
        appointment.setReason(rs.getString("reason"));
        appointment.setNotes(rs.getString("notes"));

        Timestamp createdAtTimestamp = rs.getTimestamp("created_at");
        if (createdAtTimestamp != null) {
            appointment.setCreatedAt(createdAtTimestamp.toLocalDateTime());
        }

        // Set additional display fields if available
        try {
            appointment.setDoctorFirstName(rs.getString("doctor_first_name"));
            appointment.setDoctorLastName(rs.getString("doctor_last_name"));
        } catch (SQLException e) {
            LOGGER.warning("Could not set doctor name: " + e.getMessage());
        }

        try {
            appointment.setPatientFirstName(rs.getString("patient_first_name"));
            appointment.setPatientLastName(rs.getString("patient_last_name"));
        } catch (SQLException e) {
            LOGGER.warning("Could not set patient name: " + e.getMessage());
        }

        return appointment;
    }
}