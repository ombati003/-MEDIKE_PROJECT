package com.pharmacy.model.doctor;

public class DoctorDashboardSummary {
    private int todayAppointments;
    private int pendingPrescriptions;
    private int myPatients;
    private int unreadMessages;

    public DoctorDashboardSummary() {
        this.todayAppointments = 0;
        this.pendingPrescriptions = 0;
        this.myPatients = 0;
        this.unreadMessages = 0;
    }

    public int getTodayAppointments() {
        return todayAppointments;
    }

    public void setTodayAppointments(int todayAppointments) {
        this.todayAppointments = todayAppointments;
    }

    public int getPendingPrescriptions() {
        return pendingPrescriptions;
    }

    public void setPendingPrescriptions(int pendingPrescriptions) {
        this.pendingPrescriptions = pendingPrescriptions;
    }

    public int getMyPatients() {
        return myPatients;
    }

    public void setMyPatients(int myPatients) {
        this.myPatients = myPatients;
    }

    public int getUnreadMessages() {
        return unreadMessages;
    }

    public void setUnreadMessages(int unreadMessages) {
        this.unreadMessages = unreadMessages;
    }
}