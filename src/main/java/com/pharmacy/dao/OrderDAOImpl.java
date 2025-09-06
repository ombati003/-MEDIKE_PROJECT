package com.pharmacy.dao;

import com.pharmacy.model.Order;
import com.pharmacy.model.OrderItem;
import com.pharmacy.model.Medicine;
import com.pharmacy.util.DbConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class OrderDAOImpl implements OrderDAO {
  private Connection conn;

  public OrderDAOImpl() throws SQLException {
      this.conn = DbConnection.getConnection();
  }

  @Override
  public List<Order> getAllOrders() {
      List<Order> orders = new ArrayList<>();
      String sql = "SELECT * FROM orders";
      
      try (PreparedStatement stmt = conn.prepareStatement(sql);
           ResultSet rs = stmt.executeQuery()) {
          
          while (rs.next()) {
              Order order = mapResultSetToOrder(rs);
              order.setOrderItems(getOrderItems(order.getOrderId()));
              orders.add(order);
          }
      } catch (SQLException e) {
          e.printStackTrace();
      }
      return orders;
  }

  @Override
  public Order getOrderById(int orderId) {
      String sql = "SELECT * FROM orders WHERE order_id = ?";
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setInt(1, orderId);
          ResultSet rs = stmt.executeQuery();
          
          if (rs.next()) {
              Order order = mapResultSetToOrder(rs);
              order.setOrderItems(getOrderItems(orderId));
              return order;
          }
      } catch (SQLException e) {
          e.printStackTrace();
      }
      return null;
  }

  @Override
  public int createOrder(Order order) {
      String sql = "INSERT INTO orders (patient_id, prescription_id, total_amount, status, delivery_address) VALUES (?, ?, ?, ?, ?)";
      try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
          stmt.setInt(1, order.getPatientId());
          if (order.getPrescriptionId() != null) {
              stmt.setInt(2, order.getPrescriptionId());
          } else {
              stmt.setNull(2, Types.INTEGER);
          }
          stmt.setBigDecimal(3, order.getTotalAmount());
          stmt.setString(4, order.getStatus());
          stmt.setString(5, order.getDeliveryAddress());
          
          stmt.executeUpdate();
          
          ResultSet rs = stmt.getGeneratedKeys();
          if (rs.next()) {
              return rs.getInt(1);
          }
      } catch (SQLException e) {
          e.printStackTrace();
      }
      return -1;
  }

  @Override
  public void updateOrder(Order order) {
      String sql = "UPDATE orders SET patient_id = ?, prescription_id = ?, total_amount = ?, status = ?, delivery_address = ? WHERE order_id = ?";
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setInt(1, order.getPatientId());
          if (order.getPrescriptionId() != null) {
              stmt.setInt(2, order.getPrescriptionId());
          } else {
              stmt.setNull(2, Types.INTEGER);
          }
          stmt.setBigDecimal(3, order.getTotalAmount());
          stmt.setString(4, order.getStatus());
          stmt.setString(5, order.getDeliveryAddress());
          stmt.setInt(6, order.getOrderId());
          
          stmt.executeUpdate();
      } catch (SQLException e) {
          e.printStackTrace();
      }
  }

  @Override
  public void deleteOrder(int orderId) {
      // First delete all order items
      String deleteItemsSql = "DELETE FROM order_details WHERE order_id = ?";
      String deleteOrderSql = "DELETE FROM orders WHERE order_id = ?";
      
      try {
          conn.setAutoCommit(false);
          
          try (PreparedStatement deleteItems = conn.prepareStatement(deleteItemsSql)) {
              deleteItems.setInt(1, orderId);
              deleteItems.executeUpdate();
          }
          
          try (PreparedStatement deleteOrder = conn.prepareStatement(deleteOrderSql)) {
              deleteOrder.setInt(1, orderId);
              deleteOrder.executeUpdate();
          }
          
          conn.commit();
      } catch (SQLException e) {
          try {
              conn.rollback();
          } catch (SQLException ex) {
              ex.printStackTrace();
          }
          e.printStackTrace();
      } finally {
          try {
              conn.setAutoCommit(true);
          } catch (SQLException e) {
              e.printStackTrace();
          }
      }
  }

  private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
      Order order = new Order();
      order.setOrderId(rs.getInt("order_id"));
      order.setPatientId(rs.getInt("patient_id"));
      order.setPrescriptionId(rs.getInt("prescription_id"));
      order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
      order.setTotalAmount(rs.getBigDecimal("total_amount"));
      order.setStatus(rs.getString("status"));
      order.setDeliveryAddress(rs.getString("delivery_address"));
      return order;
  }

  @Override
  public List<Order> getOrdersByPatientId(int patientId) {
      List<Order> orders = new ArrayList<>();
      String sql = "SELECT * FROM orders WHERE patient_id = ?";
      
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setInt(1, patientId);
          ResultSet rs = stmt.executeQuery();
          
          while (rs.next()) {
              Order order = mapResultSetToOrder(rs);
              order.setOrderItems(getOrderItems(order.getOrderId()));
              orders.add(order);
          }
      } catch (SQLException e) {
          e.printStackTrace();
      }
      return orders;
  }

  @Override
  public List<Order> getOrdersByStatus(String status) {
      List<Order> orders = new ArrayList<>();
      String sql = "SELECT * FROM orders WHERE status = ?";
      
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setString(1, status);
          ResultSet rs = stmt.executeQuery();
          
          while (rs.next()) {
              Order order = mapResultSetToOrder(rs);
              order.setOrderItems(getOrderItems(order.getOrderId()));
              orders.add(order);
          }
      } catch (SQLException e) {
          e.printStackTrace();
      }
      return orders;
  }

  @Override
  public void addOrderItem(int orderId, OrderItem item) {
      String sql = "INSERT INTO order_details (order_id, medicine_id, quantity, price_per_unit) VALUES (?, ?, ?, ?)";
      
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setInt(1, orderId);
          stmt.setInt(2, item.getMedicineId());
          stmt.setInt(3, item.getQuantity());
          stmt.setBigDecimal(4, item.getPricePerUnit());
          
          stmt.executeUpdate();
          
          // Update medicine quantity
          updateMedicineQuantity(item.getMedicineId(), -item.getQuantity());
      } catch (SQLException e) {
          e.printStackTrace();
      }
  }

  @Override
  public void updateOrderItem(OrderItem item) {
      String sql = "UPDATE order_details SET quantity = ?, price_per_unit = ? WHERE id = ?";
      
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setInt(1, item.getQuantity());
          stmt.setBigDecimal(2, item.getPricePerUnit());
          stmt.setInt(3, item.getId());
          
          stmt.executeUpdate();
      } catch (SQLException e) {
          e.printStackTrace();
      }
  }

  @Override
  public void deleteOrderItem(int itemId) {
      // First get the item details to update medicine quantity
      OrderItem item = getOrderItemById(itemId);
      if (item != null) {
          String sql = "DELETE FROM order_details WHERE id = ?";
          try (PreparedStatement stmt = conn.prepareStatement(sql)) {
              stmt.setInt(1, itemId);
              stmt.executeUpdate();
              
              // Return the quantity to medicine inventory
              updateMedicineQuantity(item.getMedicineId(), item.getQuantity());
          } catch (SQLException e) {
              e.printStackTrace();
          }
      }
  }

  @Override
  public List<OrderItem> getOrderItems(int orderId) {
      List<OrderItem> items = new ArrayList<>();
      String sql = "SELECT od.*, m.name as medicine_name, m.description, m.manufacturer " +
                  "FROM order_details od " +
                  "JOIN medicines m ON od.medicine_id = m.medicine_id " +
                  "WHERE od.order_id = ?";
      
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setInt(1, orderId);
          ResultSet rs = stmt.executeQuery();
          
          while (rs.next()) {
              OrderItem item = mapResultSetToOrderItem(rs);
              items.add(item);
          }
      } catch (SQLException e) {
          e.printStackTrace();
      }
      return items;
  }

  private OrderItem getOrderItemById(int itemId) {
      String sql = "SELECT od.*, m.name as medicine_name, m.description, m.manufacturer " +
                  "FROM order_details od " +
                  "JOIN medicines m ON od.medicine_id = m.medicine_id " +
                  "WHERE od.id = ?";
      
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setInt(1, itemId);
          ResultSet rs = stmt.executeQuery();
          
          if (rs.next()) {
              return mapResultSetToOrderItem(rs);
          }
      } catch (SQLException e) {
          e.printStackTrace();
      }
      return null;
  }

  private OrderItem mapResultSetToOrderItem(ResultSet rs) throws SQLException {
      OrderItem item = new OrderItem();
      item.setId(rs.getInt("id"));
      item.setOrderId(rs.getInt("order_id"));
      item.setMedicineId(rs.getInt("medicine_id"));
      item.setQuantity(rs.getInt("quantity"));
      item.setPricePerUnit(rs.getBigDecimal("price_per_unit"));
      
      // Map medicine details
      Medicine medicine = new Medicine();
      medicine.setMedicineId(rs.getInt("medicine_id"));
      medicine.setName(rs.getString("medicine_name"));
      medicine.setDescription(rs.getString("description"));
      medicine.setManufacturer(rs.getString("manufacturer"));
      item.setMedicine(medicine);
      
      return item;
  }

  private void updateMedicineQuantity(int medicineId, int quantityChange) {
      String sql = "UPDATE medicines SET quantity_available = quantity_available + ? WHERE medicine_id = ?";
      
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
          stmt.setInt(1, quantityChange);
          stmt.setInt(2, medicineId);
          stmt.executeUpdate();
      } catch (SQLException e) {
          e.printStackTrace();
      }
  }
}