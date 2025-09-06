package com.pharmacy.dao;

import com.pharmacy.model.Medicine;
import java.util.List;

public interface MedicineDAO {
    List<Medicine> getAllMedicines();
    Medicine getMedicineById(int id);
    boolean addMedicine(Medicine medicine);
    boolean updateMedicine(Medicine medicine);
    boolean deleteMedicine(int id);
}