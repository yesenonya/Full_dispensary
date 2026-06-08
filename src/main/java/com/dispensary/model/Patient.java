package com.dispensary.model;

import java.time.LocalDateTime;

/** A patient registered at the dispensary. */
public class Patient extends Person {

    private int age;
    private String gender;
    private String address;
    private String medicalHistory;
    private LocalDateTime createdAt;

    public Patient() {
    }

    public Patient(int id, String name, int age, String gender, String phone,
                   String address, String medicalHistory) {
        super(id, name, phone);
        this.age = age;
        this.gender = gender;
        this.address = address;
        this.medicalHistory = medicalHistory;
    }

    @Override
    public String describe() {
        return String.format("Patient #%d %s (%d, %s)", getId(), getName(), age, gender);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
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
                + (phoneOrDash())
                + (address == null || address.isBlank() ? "" : " | " + address);
    }

    private String phoneOrDash() {
        return getPhone() == null || getPhone().isBlank() ? "" : " | " + getPhone();
    }
}
