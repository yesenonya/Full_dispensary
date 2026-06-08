package com.dispensary.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A medicine held in the dispensary stock. */
public class Medicine {

    private int id;
    private String name;
    private String manufacturer;
    private String batchNo;
    private BigDecimal price;
    private int quantity;
    private LocalDate expiryDate;
    private LocalDateTime createdAt;

    public Medicine() {
    }

    public Medicine(int id, String name, String manufacturer, String batchNo,
                    BigDecimal price, int quantity, LocalDate expiryDate) {
        this.id = id;
        this.name = name;
        this.manufacturer = manufacturer;
        this.batchNo = batchNo;
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    /** @return true if the medicine has an expiry date that is in the past. */
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Medicine #%d %s | price %s | qty %d | exp %s%s",
                id, name, price, quantity,
                expiryDate == null ? "n/a" : expiryDate,
                isExpired() ? " [EXPIRED]" : "");
    }
}
