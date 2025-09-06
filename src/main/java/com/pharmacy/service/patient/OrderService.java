package com.pharmacy.service.patient;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.pharmacy.model.Medicine;
import com.pharmacy.model.Order;
import com.pharmacy.model.OrderItem;
import com.pharmacy.util.DbConnection;

public class OrderService {

  public List<Order> getOrdersForPatient(int patientId) throws SQLException {
    List<Order> orders = new ArrayList<>();

    String sql = "SELECT o.* FROM orders o " + "WHERE o.patient_id = ? " + "ORDER BY o.order_date DESC";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, patientId);

      try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
          orders.add(extractOrderFromResultSet(rs));
        }
      }
    }

    return orders;
  }

  public List<Order> searchOrdersByStatus(int patientId, String status) throws SQLException {
    List<Order> orders = new ArrayList<>();

    StringBuilder sqlBuilder = new StringBuilder("SELECT o.* FROM orders o " + "WHERE o.patient_id = ? ");

    if (status != null && !status.isEmpty()) {
      sqlBuilder.append("AND o.status = ? ");
    }

    sqlBuilder.append("ORDER BY o.order_date DESC");

    try (Connection conn = DbConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {

      int paramIndex = 1;
      pstmt.setInt(paramIndex++, patientId);

      if (status != null && !status.isEmpty()) {
        pstmt.setString(paramIndex++, status);
      }

      try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
          orders.add(extractOrderFromResultSet(rs));
        }
      }
    }

    return orders;
  }

  public Order getOrderById(int orderId) throws SQLException {
    String sql = "SELECT o.* FROM orders o WHERE o.order_id = ?";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, orderId);

      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          Order order = extractOrderFromResultSet(rs);

          // Load order items
          List<OrderItem> items = getOrderItemsWithDetails(orderId);
          order.setOrderItems(items);

          return order;
        }
      }
    }

    return null;
  }

  public List<OrderItem> getOrderItemsWithDetails(int orderId) throws SQLException {
    List<OrderItem> items = new ArrayList<>();

    String sql = "SELECT od.*, m.* FROM order_details od " + "JOIN medicines m ON od.medicine_id = m.medicine_id "
        + "WHERE od.order_id = ?";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, orderId);

      try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
          OrderItem item = new OrderItem();
          item.setId(rs.getInt("id"));
          item.setOrderId(rs.getInt("order_id"));
          item.setMedicineId(rs.getInt("medicine_id"));
          item.setQuantity(rs.getInt("quantity"));
          item.setPricePerUnit(rs.getBigDecimal("price_per_unit"));

          // Set the medicine
          Medicine medicine = new Medicine();
          medicine.setMedicineId(rs.getInt("medicine_id"));
          medicine.setName(rs.getString("name"));
          medicine.setDescription(rs.getString("description"));
          medicine.setPrice(rs.getDouble("price"));
          medicine.setQuantityAvailable(rs.getInt("quantity_available"));

          java.sql.Date expiryDateSql = rs.getDate("expiry_date");
          if (expiryDateSql != null) {
            medicine.setExpiryDate(expiryDateSql.toLocalDate());
          }

          medicine.setManufacturer(rs.getString("manufacturer"));

          item.setMedicine(medicine);
          items.add(item);
        }
      }
    }

    return items;
  }

  private int getPatientIdFromUserId(int userId) throws SQLException {
    String sql = "SELECT id FROM patients WHERE user_id = ?";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, userId);

      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          return rs.getInt("id");
        }
      }
    }

    throw new SQLException("No patient record found for user ID: " + userId);
  }

  public int createOrder(Order order) throws SQLException {
    // If we're receiving a user ID rather than a patient ID, convert it
    if (order.getPatientId() > 0) {
      try {
        // Check if the ID exists in the patients table
        String checkSql = "SELECT 1 FROM patients WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(checkSql)) {

          pstmt.setInt(1, order.getPatientId());

          try (ResultSet rs = pstmt.executeQuery()) {
            if (!rs.next()) {
              // If not found, it might be a user ID, so look up the patient ID
              int patientId = getPatientIdFromUserId(order.getPatientId());
              order.setPatientId(patientId);
            }
          }
        }
      } catch (SQLException e) {
        // If we get an error looking up the patient ID, log and rethrow
        System.err.println("Error converting user ID to patient ID: " + e.getMessage());
        throw e;
      }
    }

    String sql = "INSERT INTO orders (patient_id, prescription_id, order_date, total_amount, status, delivery_address) "
        + "VALUES (?, ?, NOW(), ?, ?, ?)";

    try (Connection conn = DbConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

      pstmt.setInt(1, order.getPatientId());

      if (order.getPrescriptionId() != null) {
        pstmt.setInt(2, order.getPrescriptionId());
      } else {
        pstmt.setNull(2, java.sql.Types.INTEGER);
      }

      pstmt.setBigDecimal(3, order.getTotalAmount());
      pstmt.setString(4, order.getStatus());
      pstmt.setString(5, order.getDeliveryAddress());

      int affectedRows = pstmt.executeUpdate();

      if (affectedRows == 0) {
        throw new SQLException("Creating order failed, no rows affected.");
      }

      try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
        if (generatedKeys.next()) {
          int orderId = generatedKeys.getInt(1);
          order.setOrderId(orderId);

          // Create payment entry
          createPayment(orderId, order.getTotalAmount());

          return orderId;
        } else {
          throw new SQLException("Creating order failed, no ID obtained.");
        }
      }
    }
  }

  public void addOrderItem(OrderItem item) throws SQLException {
    String sql = "INSERT INTO order_details (order_id, medicine_id, quantity, price_per_unit) " + "VALUES (?, ?, ?, ?)";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, item.getOrderId());
      pstmt.setInt(2, item.getMedicineId());
      pstmt.setInt(3, item.getQuantity());
      pstmt.setBigDecimal(4, item.getPricePerUnit());

      pstmt.executeUpdate();
    }
  }

  private void createPayment(int orderId, BigDecimal amount) throws SQLException {
    String sql = "INSERT INTO payments (order_id, amount, payment_date, payment_method, status, transaction_id) "
        + "VALUES (?, ?, NOW(), 'CREDIT_CARD', 'COMPLETED', ?)";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, orderId);
      pstmt.setBigDecimal(2, amount);
      // Generate a fake transaction ID
      String transactionId = "TX" + System.currentTimeMillis();
      pstmt.setString(3, transactionId);

      pstmt.executeUpdate();

      // Update order status to PROCESSING since payment is completed
      updateOrderStatus(orderId, "PROCESSING");
    }
  }

  public void updateOrderStatus(int orderId, String status) throws SQLException {
    String sql = "UPDATE orders SET status = ? WHERE order_id = ?";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setString(1, status);
      pstmt.setInt(2, orderId);

      pstmt.executeUpdate();
    }
  }

  /**
   * Sends a notification to the admin user about a delivery confirmation
   * 
   * @param adminId  The admin user ID
   * @param senderId The user ID of the sender (patient)
   * @param message  The notification message
   * @throws SQLException If database error occurs
   */
  public void sendNotificationToAdmin(int adminId, int senderId, String message) throws SQLException {
    String sql = "INSERT INTO chat_logs (sender_id, receiver_id, message, timestamp, is_read) "
        + "VALUES (?, ?, ?, NOW(), 0)";

    try (Connection conn = DbConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setInt(1, senderId);
      pstmt.setInt(2, adminId);
      pstmt.setString(3, message);

      pstmt.executeUpdate();
    }
  }

  private Order extractOrderFromResultSet(ResultSet rs) throws SQLException {
    Order order = new Order();
    order.setOrderId(rs.getInt("order_id"));
    order.setPatientId(rs.getInt("patient_id"));

    Integer prescriptionId = rs.getInt("prescription_id");
    if (!rs.wasNull()) {
      order.setPrescriptionId(prescriptionId);
    }

    Timestamp orderDateTimestamp = rs.getTimestamp("order_date");
    if (orderDateTimestamp != null) {
      order.setOrderDate(orderDateTimestamp.toLocalDateTime());
    }

    order.setTotalAmount(rs.getBigDecimal("total_amount"));
    order.setStatus(rs.getString("status"));
    order.setDeliveryAddress(rs.getString("delivery_address"));

    return order;
  }
}