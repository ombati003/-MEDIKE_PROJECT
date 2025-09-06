package com.pharmacy.model;

import java.math.BigDecimal;

public class OrderItem {
    private int id;
    private int orderId;
    private int medicineId;
    private int quantity;
    private BigDecimal pricePerUnit;
    private Medicine medicine;

    public OrderItem() {
    }

    public OrderItem(int orderId, int medicineId, int quantity, BigDecimal pricePerUnit) {
        this.orderId = orderId;
        this.medicineId = medicineId;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    public void setPricePerUnit(BigDecimal pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }
}
