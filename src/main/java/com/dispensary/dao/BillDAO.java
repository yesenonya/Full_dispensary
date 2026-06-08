package com.dispensary.dao;

import com.dispensary.database.DBConnection;
import com.dispensary.model.Bill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Data access for {@link Bill} records and their line items. */
public class BillDAO {

    private final MedicineDAO medicineDAO = new MedicineDAO();

    /**
     * Persists a bill together with its line items in a single transaction and
     * decrements medicine stock accordingly. The whole operation is atomic: if
     * any medicine has insufficient stock, nothing is committed.
     *
     * @return the saved bill with generated ids populated
     * @throws SQLException if stock is insufficient or a DB error occurs
     */
    public Bill saveBill(Bill bill) throws SQLException {
        if (bill.getItems().isEmpty()) {
            throw new SQLException("Cannot save a bill with no items.");
        }
        bill.recalculateTotal();

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int billId = insertBill(conn, bill);
            bill.setId(billId);

            for (Bill.Item item : bill.getItems()) {
                boolean ok = medicineDAO.decrementStock(conn, item.getMedicineId(), item.getQuantity());
                if (!ok) {
                    conn.rollback();
                    throw new SQLException("Insufficient stock for medicine id " + item.getMedicineId());
                }
                insertItem(conn, billId, item);
            }

            conn.commit();
            return bill;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    private int insertBill(Connection conn, Bill bill) throws SQLException {
        String sql = "INSERT INTO bills (patient_id, total_amount) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bill.getPatientId());
            ps.setBigDecimal(2, bill.getTotalAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to obtain generated bill id.");
    }

    private void insertItem(Connection conn, int billId, Bill.Item item) throws SQLException {
        String sql = "INSERT INTO bill_items (bill_id, medicine_id, quantity, unit_price, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, billId);
            ps.setInt(2, item.getMedicineId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());
            ps.setBigDecimal(5, item.getSubtotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getInt(1));
                    item.setBillId(billId);
                }
            }
        }
    }

    public Optional<Bill> findById(int id) throws SQLException {
        String sql = "SELECT b.*, p.name AS patient_name FROM bills b "
                + "JOIN patients p ON p.id = b.patient_id WHERE b.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Bill bill = mapBill(rs);
                    loadItems(conn, bill);
                    return Optional.of(bill);
                }
            }
        }
        return Optional.empty();
    }

    public List<Bill> findAll() throws SQLException {
        String sql = "SELECT b.*, p.name AS patient_name FROM bills b "
                + "JOIN patients p ON p.id = b.patient_id ORDER BY b.id DESC";
        List<Bill> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapBill(rs));
            }
        }
        return list;
    }

    private void loadItems(Connection conn, Bill bill) throws SQLException {
        String sql = "SELECT bi.*, m.name AS medicine_name FROM bill_items bi "
                + "JOIN medicines m ON m.id = bi.medicine_id WHERE bi.bill_id = ? ORDER BY bi.id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bill.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Bill.Item item = new Bill.Item();
                    item.setId(rs.getInt("id"));
                    item.setBillId(rs.getInt("bill_id"));
                    item.setMedicineId(rs.getInt("medicine_id"));
                    item.setMedicineName(rs.getString("medicine_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setSubtotal(rs.getBigDecimal("subtotal"));
                    bill.addItem(item);
                }
            }
        }
    }

    private Bill mapBill(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setId(rs.getInt("id"));
        bill.setPatientId(rs.getInt("patient_id"));
        bill.setTotalAmount(rs.getBigDecimal("total_amount"));
        bill.setPatientName(rs.getString("patient_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            bill.setCreatedAt(ts.toLocalDateTime());
        }
        return bill;
    }
}
