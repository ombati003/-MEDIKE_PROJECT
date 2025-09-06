package com.pharmacy.service.patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

import com.pharmacy.util.DbConnection;

public class PaymentService {

  public String getReceiptPath(int orderId) throws SQLException {
    String sql = "SELECT transaction_id FROM payments WHERE order_id = ? AND status = 'COMPLETED'";

    try (Connection conn = DbConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, orderId);

      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          // In a real application, this would be a path to a stored receipt
          // For now, we'll generate a path based on the order ID
          return System.getProperty("user.home") + "/Order_" + orderId + "_Receipt.pdf";
        }
      }
    }

    return null;
  }

  public boolean createPayment(int orderId, BigDecimal amount) throws SQLException {
    String sql = "INSERT INTO payments (order_id, amount, payment_date, payment_method, status, transaction_id) " +
        "VALUES (?, ?, NOW(), 'CREDIT_CARD', 'COMPLETED', ?)";

    try (Connection conn = DbConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, orderId);
      pstmt.setBigDecimal(2, amount);
      // Generate a fake transaction ID and use it directly
      pstmt.setString(3, "TX" + System.currentTimeMillis());

      int result = pstmt.executeUpdate();
      return result > 0;
    }
  }

  public String getPaymentStatus(int orderId) throws SQLException {
    String sql = "SELECT status FROM payments WHERE order_id = ?";

    try (Connection conn = DbConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, orderId);

      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          return rs.getString("status");
        }
      }
    }

    return "NOT_FOUND";
  }
}