package com.driveelite.dao;

import com.driveelite.config.DBConnection;
import com.driveelite.models.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Booking operations.
 * Handles reservation creation, retrieval, and status updates.
 */
public class BookingDAO {

    private static final Logger logger = LoggerFactory.getLogger(BookingDAO.class);

    /**
     * Saves a new booking and returns the generated ID.
     * @return the auto-generated booking ID, or -1 on failure.
     */
    public int save(Booking booking) {
        String sql = "INSERT INTO bookings "
                   + "(user_id, car_id, first_name, last_name, email, phone, "
                   + " start_date, end_date, total_price, status, payment_status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getCarId());
            ps.setString(3, booking.getFirstName());
            ps.setString(4, booking.getLastName());
            ps.setString(5, booking.getEmail());
            ps.setString(6, booking.getPhone());
            ps.setString(7, booking.getStartDate());
            ps.setString(8, booking.getEndDate());
            ps.setDouble(9, booking.getTotalPrice());
            ps.setString(10, booking.getStatus());
            ps.setString(11, booking.getPaymentStatus() != null ? booking.getPaymentStatus() : "UNPAID");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving booking for user ID: {}", booking.getUserId(), e);
        }
        return -1;
    }

    /** Returns all bookings for a given user, newest first. */
    public List<Booking> findByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding bookings for user ID: {}", userId, e);
        }
        return bookings;
    }

    /** Returns all bookings in the system, newest first. */
    public List<Booking> findAll() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                bookings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error fetching all bookings", e);
        }
        return bookings;
    }

    /** Finds a single booking by its ID. */
    public Booking findById(int id) {
        String sql = "SELECT * FROM bookings WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding booking by ID: {}", id, e);
        }
        return null;
    }

    /**
     * Updates the status of a booking.
     * @param id     the booking ID
     * @param status the new status (e.g. CANCELLED)
     * @return true if the update succeeded.
     */
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating booking status for ID: {}", id, e);
        }
        return false;
    }

    /**
     * Updates the payment status of a booking.
     * @param id     the booking ID
     * @param paymentStatus the new payment status (UNPAID, PAID)
     * @return true if the update succeeded.
     */
    public boolean updatePaymentStatus(int id, String paymentStatus) {
        String sql = "UPDATE bookings SET payment_status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentStatus);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating payment status for booking ID: {}", id, e);
        }
        return false;
    }

    /** Maps a ResultSet row to a Booking object. */
    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setUserId(rs.getInt("user_id"));
        b.setCarId(rs.getInt("car_id"));
        b.setFirstName(rs.getString("first_name"));
        b.setLastName(rs.getString("last_name"));
        b.setEmail(rs.getString("email"));
        b.setPhone(rs.getString("phone"));
        b.setStartDate(rs.getString("start_date"));
        b.setEndDate(rs.getString("end_date"));
        b.setTotalPrice(rs.getDouble("total_price"));
        b.setStatus(rs.getString("status"));
        b.setPaymentStatus(rs.getString("payment_status"));
        return b;
    }
}
