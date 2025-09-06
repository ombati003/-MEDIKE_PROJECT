package com.pharmacy.model.admin;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class MedicineInventory {
  private int medicineId;
  private String name;
  private String description;
  private double price;
  private int quantityAvailable;
  private LocalDate expiryDate;
  private String manufacturer;
  private String stockStatus;
  private long daysUntilExpiry;
  private boolean isLowStock;
  private boolean isNearExpiry;

  public MedicineInventory(int medicineId, String name, String description, double price, int quantityAvailable,
      LocalDate expiryDate, String manufacturer) {
    this.medicineId = medicineId;
    this.name = name;
    this.description = description;
    this.price = price;
    this.quantityAvailable = quantityAvailable;
    this.expiryDate = expiryDate;
    this.manufacturer = manufacturer;
    this.updateStatus();
  }

  // Method to update stock status and days until expiry
  public void updateStatus() {
    // Calculate days until expiry - protect against null expiry date
    if (expiryDate != null) {
      this.daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    } else {
      // If expiry date is null, assume it's far in the future
      this.daysUntilExpiry = 9999;
    }

    // Set low stock flag (if quantity is less than 20)
    this.isLowStock = quantityAvailable < 20;

    // Set near expiry flag (if less than 90 days until expiry)
    this.isNearExpiry = daysUntilExpiry < 90 && daysUntilExpiry >= 0;

    // Determine stock status
    if (expiryDate == null) {
      this.stockStatus = isLowStock ? "LOW STOCK" : "NORMAL";
    } else if (daysUntilExpiry < 0) {
      this.stockStatus = "EXPIRED";
    } else if (isNearExpiry && isLowStock) {
      this.stockStatus = "CRITICAL";
    } else if (isNearExpiry) {
      this.stockStatus = "NEAR EXPIRY";
    } else if (isLowStock) {
      this.stockStatus = "LOW STOCK";
    } else {
      this.stockStatus = "NORMAL";
    }
  }

  // Getters and setters
  public int getMedicineId() {
    return medicineId;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public double getPrice() {
    return price;
  }

  public int getQuantityAvailable() {
    return quantityAvailable;
  }

  public void setQuantityAvailable(int quantityAvailable) {
    this.quantityAvailable = quantityAvailable;
    this.updateStatus();
  }

  public LocalDate getExpiryDate() {
    return expiryDate;
  }

  public String getManufacturer() {
    return manufacturer;
  }

  public String getStockStatus() {
    return stockStatus;
  }

  public long getDaysUntilExpiry() {
    return daysUntilExpiry;
  }

  public boolean isLowStock() {
    return isLowStock;
  }

  public boolean isNearExpiry() {
    return isNearExpiry;
  }
}