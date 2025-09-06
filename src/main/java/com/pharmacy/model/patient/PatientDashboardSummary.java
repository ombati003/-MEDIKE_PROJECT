package com.pharmacy.model.patient;

public class PatientDashboardSummary {
  private int todayAppointments;
  private int pendingPrescriptions;
  private int activeDoctors;
  private int unreadMessages;

  public PatientDashboardSummary() {
  }

  public PatientDashboardSummary(int todayAppointments, int pendingPrescriptions, int activeDoctors,
      int unreadMessages) {
    this.todayAppointments = todayAppointments;
    this.pendingPrescriptions = pendingPrescriptions;
    this.activeDoctors = activeDoctors;
    this.unreadMessages = unreadMessages;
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

  public int getActiveDoctors() {
    return activeDoctors;
  }

  public void setActiveDoctors(int activeDoctors) {
    this.activeDoctors = activeDoctors;
  }

  public int getUnreadMessages() {
    return unreadMessages;
  }

  public void setUnreadMessages(int unreadMessages) {
    this.unreadMessages = unreadMessages;
  }
}