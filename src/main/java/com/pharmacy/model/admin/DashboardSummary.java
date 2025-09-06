package com.pharmacy.model.admin;

public class DashboardSummary {
    private int totalDoctors;
    private int totalPatients;
    private int totalMedicines;
    private int totalOrders;
    private int totalChats;

    public DashboardSummary(int totalDoctors, int totalPatients, int totalMedicines, int totalOrders, int totalChats) {
        this.totalDoctors = totalDoctors;
        this.totalPatients = totalPatients;
        this.totalMedicines = totalMedicines;
        this.totalOrders = totalOrders;
        this.totalChats = totalChats;
    }

    // Getters and setters
    public int getTotalDoctors() { return totalDoctors; }
    public void setTotalDoctors(int totalDoctors) { this.totalDoctors = totalDoctors; }
    public int getTotalPatients() { return totalPatients; }
    public void setTotalPatients(int totalPatients) { this.totalPatients = totalPatients; }
    public int getTotalMedicines() { return totalMedicines; }
    public void setTotalMedicines(int totalMedicines) { this.totalMedicines = totalMedicines; }
    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }
    public int getTotalChats() { return totalChats; }
    public void setTotalChats(int totalChats) { this.totalChats = totalChats; }
}