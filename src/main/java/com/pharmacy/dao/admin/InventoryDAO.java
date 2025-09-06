package com.pharmacy.dao.admin;

import com.pharmacy.model.admin.MedicineInventory;
import com.pharmacy.util.DbConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

  private Connection connection;

  public InventoryDAO() {
    try {
      this.connection = DbConnection.getConnection();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  public List<MedicineInventory> getAllMedicines() {
    List<MedicineInventory> inventoryList = new ArrayList<>();
    String query = "SELECT * FROM medicines ORDER BY expiry_date ASC";

    try (PreparedStatement stmt = connection.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

      while (rs.next()) {
        int medicineId = rs.getInt("medicine_id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        double price = rs.getDouble("price");
        int quantityAvailable = rs.getInt("quantity_available");

        // Handle null date safely
        LocalDate expiryDate = null;
        Date sqlDate = rs.getDate("expiry_date");
        if (sqlDate != null) {
          expiryDate = sqlDate.toLocalDate();
        }

        String manufacturer = rs.getString("manufacturer");

        MedicineInventory medicine = new MedicineInventory(medicineId, name, description, price, quantityAvailable,
            expiryDate, manufacturer);

        inventoryList.add(medicine);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }

    return inventoryList;
  }

  public List<MedicineInventory> getLowStockMedicines() {
    List<MedicineInventory> lowStockList = new ArrayList<>();
    String query = "SELECT * FROM medicines WHERE quantity_available < 20 ORDER BY quantity_available ASC";

    try (PreparedStatement stmt = connection.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

      while (rs.next()) {
        int medicineId = rs.getInt("medicine_id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        double price = rs.getDouble("price");
        int quantityAvailable = rs.getInt("quantity_available");

        // Handle null date safely
        LocalDate expiryDate = null;
        Date sqlDate = rs.getDate("expiry_date");
        if (sqlDate != null) {
          expiryDate = sqlDate.toLocalDate();
        }

        String manufacturer = rs.getString("manufacturer");

        MedicineInventory medicine = new MedicineInventory(medicineId, name, description, price, quantityAvailable,
            expiryDate, manufacturer);

        lowStockList.add(medicine);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }

    return lowStockList;
  }

  public List<MedicineInventory> getNearExpiryMedicines() {
    List<MedicineInventory> expiryList = new ArrayList<>();
    // Get medicines that expire within the next 90 days
    String query = "SELECT * FROM medicines WHERE expiry_date IS NOT NULL AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL 90 DAY) ORDER BY expiry_date ASC";

    try (PreparedStatement stmt = connection.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

      while (rs.next()) {
        int medicineId = rs.getInt("medicine_id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        double price = rs.getDouble("price");
        int quantityAvailable = rs.getInt("quantity_available");

        // Handle null date safely (though the query should filter these out)
        LocalDate expiryDate = null;
        Date sqlDate = rs.getDate("expiry_date");
        if (sqlDate != null) {
          expiryDate = sqlDate.toLocalDate();
        }

        String manufacturer = rs.getString("manufacturer");

        MedicineInventory medicine = new MedicineInventory(medicineId, name, description, price, quantityAvailable,
            expiryDate, manufacturer);

        expiryList.add(medicine);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }

    return expiryList;
  }

  public boolean updateStock(int medicineId, int newQuantity) {
    String query = "UPDATE medicines SET quantity_available = ? WHERE medicine_id = ?";

    try (PreparedStatement stmt = connection.prepareStatement(query)) {
      stmt.setInt(1, newQuantity);
      stmt.setInt(2, medicineId);

      int rowsAffected = stmt.executeUpdate();
      return rowsAffected > 0;
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }

  public boolean addNewMedicine(String name, String description, double price, int quantity, LocalDate expiryDate,
      String manufacturer) {
    String query = "INSERT INTO medicines (name, description, price, quantity_available, expiry_date, manufacturer) "
        + "VALUES (?, ?, ?, ?, ?, ?)";

    try (PreparedStatement stmt = connection.prepareStatement(query)) {
      stmt.setString(1, name);
      stmt.setString(2, description);
      stmt.setDouble(3, price);
      stmt.setInt(4, quantity);

      // Handle null dates safely
      if (expiryDate != null) {
        stmt.setDate(5, Date.valueOf(expiryDate));
      } else {
        stmt.setNull(5, Types.DATE);
      }

      stmt.setString(6, manufacturer);

      int rowsAffected = stmt.executeUpdate();
      return rowsAffected > 0;
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }

  public boolean deleteMedicine(int medicineId) {
    String query = "DELETE FROM medicines WHERE medicine_id = ?";

    try (PreparedStatement stmt = connection.prepareStatement(query)) {
      stmt.setInt(1, medicineId);

      int rowsAffected = stmt.executeUpdate();
      return rowsAffected > 0;
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }

  public int getTotalMedicines() {
    String query = "SELECT COUNT(*) FROM medicines";
    try (PreparedStatement stmt = connection.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

      if (rs.next()) {
        return rs.getInt(1);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return 0;
  }

  public int getLowStockCount() {
    String query = "SELECT COUNT(*) FROM medicines WHERE quantity_available < 20";
    try (PreparedStatement stmt = connection.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

      if (rs.next()) {
        return rs.getInt(1);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return 0;
  }

  public int getNearExpiryCount() {
    String query = "SELECT COUNT(*) FROM medicines WHERE expiry_date IS NOT NULL AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL 90 DAY)";
    try (PreparedStatement stmt = connection.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

      if (rs.next()) {
        return rs.getInt(1);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return 0;
  }

  public void close() {
    try {
      if (connection != null && !connection.isClosed()) {
        connection.close();
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }
}