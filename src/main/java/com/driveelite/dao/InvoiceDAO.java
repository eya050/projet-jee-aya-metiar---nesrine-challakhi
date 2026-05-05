package com.driveelite.dao;

import com.driveelite.config.DBConnection;
import com.driveelite.models.Invoice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Invoice operations.
 * Invoices are fetched from the database (never recalculated).
 */
public class InvoiceDAO {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceDAO.class);

    /**
     * Saves a new invoice and returns the generated ID.
     * @return the auto-generated invoice ID, or -1 on failure.
     */
    public int save(Invoice invoice) {
        String sql = "INSERT INTO invoices "
                   + "(booking_id, first_name, last_name, email, phone, "
                   + " vehicle_name, category, start_date, end_date, total, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, invoice.getBookingId());
            ps.setString(2, invoice.getFirstName());
            ps.setString(3, invoice.getLastName());
            ps.setString(4, invoice.getEmail());
            ps.setString(5, invoice.getPhone());
            ps.setString(6, invoice.getVehicleName());
            ps.setString(7, invoice.getCategory());
            ps.setString(8, invoice.getStartDate());
            ps.setString(9, invoice.getEndDate());
            ps.setDouble(10, invoice.getTotal());
            ps.setString(11, invoice.getStatus() != null ? invoice.getStatus() : "VALID");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving invoice for booking ID: {}", invoice.getBookingId(), e);
        }
        return -1;
    }

    /** Finds an invoice by the associated booking ID. */
    public Invoice findByBookingId(int bookingId) {
        String sql = "SELECT * FROM invoices WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding invoice by booking ID: {}", bookingId, e);
        }
        return null;
    }

    /** Finds an invoice by its own ID. */
    public Invoice findById(int id) {
        String sql = "SELECT * FROM invoices WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding invoice by ID: {}", id, e);
        }
        return null;
    }

    /**
     * Returns all invoices for a given user.
     * Uses a JOIN with bookings to find the user's invoices.
     */
    public List<Invoice> findByUserId(int userId) {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT i.* FROM invoices i "
                   + "INNER JOIN bookings b ON i.booking_id = b.id "
                   + "WHERE b.user_id = ? ORDER BY i.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding invoices for user ID: {}", userId, e);
        }
        return invoices;
    }

    /**
     * Updates the status of an invoice by booking ID.
     * Used when a booking is cancelled to mark the invoice as CANCELLED.
     */
    public boolean updateStatusByBookingId(int bookingId, String status) {
        String sql = "UPDATE invoices SET status = ? WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating invoice status for booking ID: {}", bookingId, e);
        }
        return false;
    }

    /** Maps a ResultSet row to an Invoice object. */
    private Invoice mapRow(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice();
        inv.setId(rs.getInt("id"));
        inv.setBookingId(rs.getInt("booking_id"));
        inv.setFirstName(rs.getString("first_name"));
        inv.setLastName(rs.getString("last_name"));
        inv.setEmail(rs.getString("email"));
        inv.setPhone(rs.getString("phone"));
        inv.setVehicleName(rs.getString("vehicle_name"));
        inv.setCategory(rs.getString("category"));
        inv.setStartDate(rs.getString("start_date"));
        inv.setEndDate(rs.getString("end_date"));
        inv.setTotal(rs.getDouble("total"));
        inv.setStatus(rs.getString("status"));
        return inv;
    }
}
