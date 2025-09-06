package com.pharmacy.service.doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.pharmacy.model.doctor.Appointment;
import com.pharmacy.util.DbConnection;

public class AppointmentService {

    public List<Appointment> getAppointmentsForDoctor(int doctorId) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT a.*, p.first_name as patient_first_name, p.last_name as patient_last_name "
                + "FROM appointments a " + "JOIN patients p ON a.patient_id = p.user_id "
                + "WHERE a.doctor_id = ? AND a.status != 'CONVERTED' " + "ORDER BY a.appointment_time DESC";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, doctorId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    appointments.add(extractAppointmentFromResultSet(rs));
                }
            }
        }

        return appointments;
    }

    public List<Appointment> searchAppointments(int doctorId, String searchTerm, LocalDate date, String status)
            throws SQLException {
        List<Appointment> appointments = new ArrayList<>();

        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT a.*, p.first_name as patient_first_name, p.last_name as patient_last_name "
                        + "FROM appointments a " + "JOIN patients p ON a.patient_id = p.user_id "
                        + "WHERE a.doctor_id = ? AND a.status != 'CONVERTED' ");

        // Add filters if provided
        if (searchTerm != null && !searchTerm.isEmpty()) {
            sqlBuilder.append("AND (p.first_name LIKE ? OR p.last_name LIKE ?) ");
        }

        if (date != null) {
            sqlBuilder.append("AND DATE(a.appointment_time) = ? ");
        }

        if (status != null && !status.isEmpty() && !"All".equals(status)) {
            sqlBuilder.append("AND a.status = ? ");
        }

        sqlBuilder.append("ORDER BY a.appointment_time DESC");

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
                    appointments.add(extractAppointmentFromResultSet(rs));
                }
            }
        }

        return appointments;
    }

    public Appointment getAppointmentById(int appointmentId) throws SQLException {
        String sql = "SELECT a.*, p.first_name as patient_first_name, p.last_name as patient_last_name "
                + "FROM appointments a " + "JOIN patients p ON a.patient_id = p.user_id " + "WHERE a.id = ?";

        try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, appointmentId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractAppointmentFromResultSet(rs);
                }
            }
        }

        return null;
    }

    private Appointment extractAppointmentFromResultSet(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setId(rs.getInt("id"));
        appointment.setDoctorId(rs.getInt("doctor_id"));
        appointment.setPatientId(rs.getInt("patient_id"));
        appointment.setAppointmentTime(rs.getTimestamp("appointment_time").toLocalDateTime());
        appointment.setStatus(rs.getString("status"));
        appointment.setReason(rs.getString("reason"));
        appointment.setNotes(rs.getString("notes"));

        appointment.setPatientFirstName(rs.getString("patient_first_name"));
        appointment.setPatientLastName(rs.getString("patient_last_name"));

        return appointment;
    }
}