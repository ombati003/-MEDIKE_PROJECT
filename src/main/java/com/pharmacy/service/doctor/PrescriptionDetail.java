package com.pharmacy.service.doctor;

public class PrescriptionDetail {
    private int id;
    private int prescriptionId;
    private int medicineId;
    private String dosage;
    private String duration;
    private String instructions;
    
    // Additional fields for display
    private String medicineName;
    private String medicineDescription;
    private double medicinePrice;
    
    public PrescriptionDetail() {
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getPrescriptionId() {
        return prescriptionId;
    }
    
    public void setPrescriptionId(int prescriptionId) {
        this.prescriptionId = prescriptionId;
    }
    
    public int getMedicineId() {
        return medicineId;
    }
    
    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }
    
    public String getDosage() {
        return dosage;
    }
    
    public void setDosage(String dosage) {
        this.dosage = dosage;
    }
    
    public String getDuration() {
        return duration;
    }
    
    public void setDuration(String duration) {
        this.duration = duration;
    }
    
    public String getInstructions() {
        return instructions;
    }
    
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
    
    public String getMedicineName() {
        return medicineName;
    }
    
    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }
    
    public String getMedicineDescription() {
        return medicineDescription;
    }
    
    public void setMedicineDescription(String medicineDescription) {
        this.medicineDescription = medicineDescription;
    }
    
    public double getMedicinePrice() {
        return medicinePrice;
    }
    
    public void setMedicinePrice(double medicinePrice) {
        this.medicinePrice = medicinePrice;
    }
}