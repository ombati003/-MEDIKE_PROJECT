package com.pharmacy.service.doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pharmacy.model.Medicine;
import com.pharmacy.util.DbConnection;

public class MedicineService {
    
    public List<Medicine> getAllMedicines() throws SQLException {
        List<Medicine> medicines = new ArrayList<>();
        String sql = "SELECT * FROM medicines ORDER BY name";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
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
                medicines.add(medicine);
            }
        }
        
        return medicines;
    }
    
    public Medicine getMedicineById(int medicineId) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE medicine_id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, medicineId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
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
                    return medicine;
                }
            }
        }
        
        return null;
    }
}