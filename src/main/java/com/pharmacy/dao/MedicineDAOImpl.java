package com.pharmacy.dao;

import com.pharmacy.model.Medicine;
import com.pharmacy.util.DbConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAOImpl implements MedicineDAO {
    @Override
    public List<Medicine> getAllMedicines() {
        List<Medicine> medicines = new ArrayList<>();
        String query = "SELECT * FROM medicines";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Medicine medicine = new Medicine(
                    rs.getInt("medicine_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getInt("quantity_available"),
                    rs.getDate("expiry_date").toLocalDate(),
                    rs.getString("manufacturer")
                );
                medicines.add(medicine);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return medicines;
    }

    @Override
    public Medicine getMedicineById(int id) {
        String query = "SELECT * FROM medicines WHERE medicine_id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Medicine(
                        rs.getInt("medicine_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("quantity_available"),
                        rs.getDate("expiry_date").toLocalDate(),
                        rs.getString("manufacturer")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean addMedicine(Medicine medicine) {
        String query = "INSERT INTO medicines (name, description, price, quantity_available, expiry_date, manufacturer) " +
                      "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, medicine.getName());
            pstmt.setString(2, medicine.getDescription());
            pstmt.setDouble(3, medicine.getPrice());
            pstmt.setInt(4, medicine.getQuantityAvailable());
            pstmt.setDate(5, Date.valueOf(medicine.getExpiryDate()));
            pstmt.setString(6, medicine.getManufacturer());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateMedicine(Medicine medicine) {
        String query = "UPDATE medicines SET name = ?, description = ?, price = ?, " +
                      "quantity_available = ?, expiry_date = ?, manufacturer = ? " +
                      "WHERE medicine_id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, medicine.getName());
            pstmt.setString(2, medicine.getDescription());
            pstmt.setDouble(3, medicine.getPrice());
            pstmt.setInt(4, medicine.getQuantityAvailable());
            pstmt.setDate(5, Date.valueOf(medicine.getExpiryDate()));
            pstmt.setString(6, medicine.getManufacturer());
            pstmt.setInt(7, medicine.getMedicineId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteMedicine(int id) {
        String query = "DELETE FROM medicines WHERE medicine_id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
