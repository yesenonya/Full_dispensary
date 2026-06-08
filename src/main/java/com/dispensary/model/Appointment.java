package com.dispensary.model;

import java.time.LocalDateTime;

/** An appointment linking a {@link Patient} with a {@link Doctor}. */
public class Appointment {

    private int id;
    private int patientId;
    private int doctorId;
    private LocalDateTime appointmentDate;
    private String reason;
    private String status;
    private LocalDateTime createdAt;

    // Optional display labels populated by joins (not persisted directly).
    private String patientName;
    private String doctorName;

    public Appointment() {
    }

    public Appointment(int id, int patientId, int doctorId, LocalDateTime appointmentDate,
                       String reason, String status) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.reason = reason;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public LocalDateTime getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDateTime appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    @Override
    public String toString() {
        return String.format("Appointment #%d | %s with %s | %s | %s | %s",
                id,
                patientName == null ? "patient " + patientId : patientName,
                doctorName == null ? "doctor " + doctorId : doctorName,
                appointmentDate,
                status,
                reason == null ? "" : reason);
    }
}
