package com.pharmacy.service.patient;

import java.time.LocalDateTime;

public class Appointment {
  private int id;
  private int doctorId;
  private int patientId;
  private LocalDateTime appointmentTime;
  private String status;
  private String reason;
  private String notes;
  private LocalDateTime createdAt;

  // Additional fields for display
  private String doctorFirstName;
  private String doctorLastName;
  private String patientFirstName;
  private String patientLastName;

  public Appointment() {
  }

  // Getters and setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getDoctorId() {
    return doctorId;
  }

  public void setDoctorId(int doctorId) {
    this.doctorId = doctorId;
  }

  public int getPatientId() {
    return patientId;
  }

  public void setPatientId(int patientId) {
    this.patientId = patientId;
  }

  public LocalDateTime getAppointmentTime() {
    return appointmentTime;
  }

  public void setAppointmentTime(LocalDateTime appointmentTime) {
    this.appointmentTime = appointmentTime;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String reason) {
    this.reason = reason;
  }

  public String getNotes() {
    return notes;
  }

  public void setNotes(String notes) {
    this.notes = notes;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public String getDoctorFirstName() {
    return doctorFirstName;
  }

  public void setDoctorFirstName(String doctorFirstName) {
    this.doctorFirstName = doctorFirstName;
  }

  public String getDoctorLastName() {
    return doctorLastName;
  }

  public void setDoctorLastName(String doctorLastName) {
    this.doctorLastName = doctorLastName;
  }

  public String getPatientFirstName() {
    return patientFirstName;
  }

  public void setPatientFirstName(String patientFirstName) {
    this.patientFirstName = patientFirstName;
  }

  public String getPatientLastName() {
    return patientLastName;
  }

  public void setPatientLastName(String patientLastName) {
    this.patientLastName = patientLastName;
  }
}