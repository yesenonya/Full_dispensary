package com.dispensary.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A bill issued to a patient, made up of one or more {@link Item}s. */
public class Bill {

    private int id;
    private int patientId;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private LocalDateTime createdAt;
    private String patientName; // populated via join for display
    private final List<Item> items = new ArrayList<>();

    public Bill() {
    }

    public Bill(int patientId) {
        this.patientId = patientId;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    /** Recomputes {@link #totalAmount} from the current line items. */
    public BigDecimal recalculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : items) {
            total = total.add(item.getSubtotal());
        }
        this.totalAmount = total;
        return total;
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

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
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

    public List<Item> getItems() {
        return items;
    }

    @Override
    public String toString() {
        return String.format("Bill #%d | %s | total %s | %s",
                id,
                patientName == null ? "patient " + patientId : patientName,
                totalAmount,
                createdAt == null ? "" : createdAt);
    }

    /** A single line on a bill: a medicine, a quantity and the computed subtotal. */
    public static class Item {
        private int id;
        private int billId;
        private int medicineId;
        private String medicineName; // for display
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;

        public Item() {
        }

        public Item(int medicineId, String medicineName, int quantity, BigDecimal unitPrice) {
            this.medicineId = medicineId;
            this.medicineName = medicineName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getBillId() {
            return billId;
        }

        public void setBillId(int billId) {
            this.billId = billId;
        }

        public int getMedicineId() {
            return medicineId;
        }

        public void setMedicineId(int medicineId) {
            this.medicineId = medicineId;
        }

        public String getMedicineName() {
            return medicineName;
        }

        public void setMedicineName(String medicineName) {
            this.medicineName = medicineName;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(BigDecimal subtotal) {
            this.subtotal = subtotal;
        }

        @Override
        public String toString() {
            return String.format("  %-25s x%-4d @ %-8s = %s",
                    medicineName == null ? "medicine " + medicineId : medicineName,
                    quantity, unitPrice, subtotal);
        }
    }
}
