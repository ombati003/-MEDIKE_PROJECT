package com.pharmacy.model;

import java.time.LocalDate;

public class Medicine {
    private int medicineId;
    private String name;
    private String description;
    private double price;
    private int quantityAvailable;
    private LocalDate expiryDate;
    private String manufacturer;

    // Constructors
    public Medicine() {}

    public Medicine(int medicineId, String name, String description, double price, 
                   int quantityAvailable, LocalDate expiryDate, String manufacturer) {
        this.medicineId = medicineId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantityAvailable = quantityAvailable;
        this.expiryDate = expiryDate;
        this.manufacturer = manufacturer;
    }

    // Getters and Setters
    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantityAvailable() { return quantityAvailable; }
    public void setQuantityAvailable(int quantityAvailable) { this.quantityAvailable = quantityAvailable; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
}
