package com.pharmacy.service.patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import com.pharmacy.model.patient.PatientDashboardSummary;
import com.pharmacy.util.DbConnection;

public class PatientDashboardService {

  public PatientDashboardSummary getDashboardSummary(int patientId) throws SQLException {
    PatientDashboardSummary summary = new PatientDashboardSummary();

    try (Connection conn = DbConnection.getConnection()) {
      // Get today's appointments count
      String appointmentsSql = "SELECT COUNT(*) FROM appointments WHERE patient_id = ? AND DATE(appointment_time) = ? AND status = 'SCHEDULED'";
      try (PreparedStatement pstmt = conn.prepareStatement(appointmentsSql)) {
        pstmt.setInt(1, patientId);
        pstmt.setString(2, LocalDate.now().toString());
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
          summary.setTodayAppointments(rs.getInt(1));
        }
      }

      // Get pending prescriptions count
      String prescriptionsSql = "SELECT COUNT(*) FROM prescriptions WHERE patient_id = ? AND status = 'ACTIVE'";
      try (PreparedStatement pstmt = conn.prepareStatement(prescriptionsSql)) {
        pstmt.setInt(1, patientId);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
          summary.setPendingPrescriptions(rs.getInt(1));
        }
      }

      // Get all available doctors count (not just active ones for this patient)
      String doctorsSql = "SELECT COUNT(*) FROM doctors";
      try (PreparedStatement pstmt = conn.prepareStatement(doctorsSql)) {
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
          summary.setActiveDoctors(rs.getInt(1)); // Using the same field but now showing total doctors
        }
      }

      // Get unread messages count
      String messagesSql = "SELECT get_unread_message_count(?)";
      try (PreparedStatement pstmt = conn.prepareStatement(messagesSql)) {
        pstmt.setInt(1, patientId);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
          summary.setUnreadMessages(rs.getInt(1));
        }
      }
    }

    return summary;
  }
}