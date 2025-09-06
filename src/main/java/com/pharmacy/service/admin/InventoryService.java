package com.pharmacy.service.admin;

import com.pharmacy.dao.admin.InventoryDAO;
import com.pharmacy.model.admin.MedicineInventory;

import java.time.LocalDate;
import java.util.List;

public class InventoryService {
    
    private final InventoryDAO inventoryDAO;
    
    public InventoryService() {
        this.inventoryDAO = new InventoryDAO();
    }
    
    public List<MedicineInventory> getAllMedicines() {
        return inventoryDAO.getAllMedicines();
    }
    
    public List<MedicineInventory> getLowStockMedicines() {
        return inventoryDAO.getLowStockMedicines();
    }
    
    public List<MedicineInventory> getNearExpiryMedicines() {
        return inventoryDAO.getNearExpiryMedicines();
    }
    
    public boolean updateStock(int medicineId, int newQuantity) {
        return inventoryDAO.updateStock(medicineId, newQuantity);
    }
    
    public boolean addNewMedicine(String name, String description, double price, 
                                 int quantity, LocalDate expiryDate, String manufacturer) {
        return inventoryDAO.addNewMedicine(name, description, price, quantity, expiryDate, manufacturer);
    }
    
    public boolean deleteMedicine(int medicineId) {
        return inventoryDAO.deleteMedicine(medicineId);
    }
    
    public int getTotalMedicines() {
        return inventoryDAO.getTotalMedicines();
    }
    
    public int getLowStockCount() {
        return inventoryDAO.getLowStockCount();
    }
    
    public int getNearExpiryCount() {
        return inventoryDAO.getNearExpiryCount();
    }
    
    public void close() {
        inventoryDAO.close();
    }
}