package com.pharmacy.service.doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import com.pharmacy.model.doctor.DoctorDashboardSummary;
import com.pharmacy.util.DbConnection;

public class DoctorDashboardService {

    public DoctorDashboardSummary getDashboardSummary(int doctorId) throws SQLException {
        DoctorDashboardSummary summary = new DoctorDashboardSummary();

        try (Connection conn = DbConnection.getConnection()) {
            // Get today's appointments count
            String appointmentsSql = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND DATE(appointment_time) = ? AND status = 'SCHEDULED'";
            try (PreparedStatement pstmt = conn.prepareStatement(appointmentsSql)) {
                pstmt.setInt(1, doctorId);
                pstmt.setString(2, LocalDate.now().toString());
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        summary.setTodayAppointments(rs.getInt(1));
                    }
                }
            }

            // Prescriptions
            String doctorIdSql = "SELECT id FROM doctors WHERE user_id = ?";
            int doctorTableId = 0;
            try (PreparedStatement pstmt = conn.prepareStatement(doctorIdSql)) {
                pstmt.setInt(1, doctorId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        doctorTableId = rs.getInt(1);
                    }
                }
            }

            if (doctorTableId > 0) {
                String prescriptionsSql = "SELECT COUNT(*) FROM prescriptions WHERE doctor_id = ? AND status = 'ACTIVE'";
                try (PreparedStatement pstmt = conn.prepareStatement(prescriptionsSql)) {
                    pstmt.setInt(1, doctorTableId);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            summary.setPendingPrescriptions(rs.getInt(1));
                        }
                    }
                }
            }

            // Get my patients count
            String patientsSql = "SELECT COUNT(DISTINCT p.id) FROM patients p "
                    + "LEFT JOIN users u ON p.user_id = u.id " + "LEFT JOIN appointments a ON u.id = a.patient_id "
                    + "LEFT JOIN consultations c ON p.id = c.patient_id " + "WHERE a.doctor_id = ? OR c.doctor_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(patientsSql)) {
                pstmt.setInt(1, doctorId);
                pstmt.setInt(2, doctorId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        summary.setMyPatients(rs.getInt(1));
                    }
                }
            }

            // Get unread messages count
            String messagesSql = "SELECT get_unread_message_count(?)";
            try (PreparedStatement pstmt = conn.prepareStatement(messagesSql)) {
                pstmt.setInt(1, doctorId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        summary.setUnreadMessages(rs.getInt(1));
                    }
                }
            }
        }

        return summary;
    }
}