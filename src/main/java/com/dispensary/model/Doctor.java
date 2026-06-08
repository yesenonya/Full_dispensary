package com.dispensary.model;

import java.time.LocalDateTime;

/** A doctor who sees patients at the dispensary. */
public class Doctor extends Person {

    private String specialization;
    private String email;
    private LocalDateTime createdAt;

    public Doctor() {
    }

    public Doctor(int id, String name, String specialization, String phone, String email) {
        super(id, name, phone);
        this.specialization = specialization;
        this.email = email;
    }

    @Override
    public String describe() {
        String spec = specialization == null || specialization.isBlank() ? "General" : specialization;
        return String.format("Doctor #%d %s (%s)", getId(), getName(), spec);
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return describe()
                + (getPhone() == null || getPhone().isBlank() ? "" : " | " + getPhone())
                + (email == null || email.isBlank() ? "" : " | " + email);
    }
}
