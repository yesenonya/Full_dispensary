package com.dispensary.dao;

import com.dispensary.database.DBConnection;
import com.dispensary.model.Medicine;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Data access for {@link Medicine} records. */
public class MedicineDAO implements GenericDAO<Medicine> {

    @Override
    public Medicine create(Medicine m) throws SQLException {
        String sql = "INSERT INTO medicines (name, manufacturer, batch_no, price, quantity, expiry_date) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getManufacturer());
            ps.setString(3, m.getBatchNo());
            ps.setBigDecimal(4, m.getPrice());
            ps.setInt(5, m.getQuantity());
            ps.setDate(6, m.getExpiryDate() == null ? null : Date.valueOf(m.getExpiryDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getInt(1));
                }
            }
        }
        return m;
    }

    @Override
    public Optional<Medicine> findById(int id) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Medicine> findAll() throws SQLException {
        String sql = "SELECT * FROM medicines ORDER BY id";
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public boolean update(Medicine m) throws SQLException {
        String sql = "UPDATE medicines SET name = ?, manufacturer = ?, batch_no = ?, price = ?, "
                + "quantity = ?, expiry_date = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getManufacturer());
            ps.setString(3, m.getBatchNo());
            ps.setBigDecimal(4, m.getPrice());
            ps.setInt(5, m.getQuantity());
            ps.setDate(6, m.getExpiryDate() == null ? null : Date.valueOf(m.getExpiryDate()));
            ps.setInt(7, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM medicines WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Medicines that are already expired (for stock-expiry alerts). */
    public List<Medicine> findExpired() throws SQLException {
        String sql = "SELECT * FROM medicines WHERE expiry_date IS NOT NULL AND expiry_date < CURRENT_DATE ORDER BY expiry_date";
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    /** Medicines at or below the given stock threshold (for low-stock alerts). */
    public List<Medicine> findLowStock(int threshold) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE quantity <= ? ORDER BY quantity";
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    /**
     * Atomically decrements stock for a medicine, failing if insufficient.
     * Uses the supplied connection so it can take part in a billing transaction.
     *
     * @return true if stock was decremented, false if there was not enough stock
     */
    public boolean decrementStock(Connection conn, int medicineId, int amount) throws SQLException {
        String sql = "UPDATE medicines SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, amount);
            ps.setInt(2, medicineId);
            ps.setInt(3, amount);
            return ps.executeUpdate() > 0;
        }
    }

    private Medicine map(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();
        m.setId(rs.getInt("id"));
        m.setName(rs.getString("name"));
        m.setManufacturer(rs.getString("manufacturer"));
        m.setBatchNo(rs.getString("batch_no"));
        m.setPrice(rs.getBigDecimal("price"));
        m.setQuantity(rs.getInt("quantity"));
        Date exp = rs.getDate("expiry_date");
        if (exp != null) {
            m.setExpiryDate(exp.toLocalDate());
        }
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            m.setCreatedAt(ts.toLocalDateTime());
        }
        return m;
    }
}
