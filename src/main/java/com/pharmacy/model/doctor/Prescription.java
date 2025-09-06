package com.pharmacy.model.doctor;

import java.time.LocalDateTime;

public class Prescription {
    private int prescriptionId;
    private int patientId;
    private int doctorId;
    private LocalDateTime issueDate;
    private String notes;
    private String status;
    private int consultationId;

    // Additional fields for display
    private String patientFirstName;
    private String patientLastName;
    private String doctorFirstName;
    private String doctorLastName;
    
    // Composite name fields for convenience
    private String patientName;
    private String doctorName;

    public Prescription() {
    }

    public int getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(int prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDateTime issueDate) {
        this.issueDate = issueDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(int consultationId) {
        this.consultationId = consultationId;
    }

    public String getPatientFirstName() {
        return patientFirstName;
    }

    public void setPatientFirstName(String patientFirstName) {
        this.patientFirstName = patientFirstName;
        updatePatientName();
    }

    public String getPatientLastName() {
        return patientLastName;
    }

    public void setPatientLastName(String patientLastName) {
        this.patientLastName = patientLastName;
        updatePatientName();
    }

    public String getDoctorFirstName() {
        return doctorFirstName;
    }

    public void setDoctorFirstName(String doctorFirstName) {
        this.doctorFirstName = doctorFirstName;
        updateDoctorName();
    }

    public String getDoctorLastName() {
        return doctorLastName;
    }

    public void setDoctorLastName(String doctorLastName) {
        this.doctorLastName = doctorLastName;
        updateDoctorName();
    }
    
    // Methods requested by controllers
    public String getPatientName() {
        if (patientName == null) {
            updatePatientName();
        }
        return patientName;
    }
    
    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }
    
    public String getDoctorName() {
        if (doctorName == null) {
            updateDoctorName();
        }
        return doctorName;
    }
    
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }
    
    // Helper methods
    private void updatePatientName() {
        if (patientFirstName != null && patientLastName != null) {
            this.patientName = patientFirstName + " " + patientLastName;
        } else if (patientFirstName != null) {
            this.patientName = patientFirstName;
        } else if (patientLastName != null) {
            this.patientName = patientLastName;
        }
    }
    
    private void updateDoctorName() {
        if (doctorFirstName != null && doctorLastName != null) {
            this.doctorName = doctorFirstName + " " + doctorLastName;
        } else if (doctorFirstName != null) {
            this.doctorName = doctorFirstName;
        } else if (doctorLastName != null) {
            this.doctorName = doctorLastName;
        }
    }
}