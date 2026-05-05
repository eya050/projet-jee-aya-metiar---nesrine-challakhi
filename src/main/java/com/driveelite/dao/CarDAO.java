package com.driveelite.dao;

import com.driveelite.config.DBConnection;
import com.driveelite.models.Car;
import com.driveelite.models.CarFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Car/Vehicle operations.
 * Supports CRUD and category filtering.
 */
public class CarDAO {

    private static final Logger logger = LoggerFactory.getLogger(CarDAO.class);

    /** Returns all vehicles in the database. */
    public List<Car> findAll() {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT c.*, (SELECT COUNT(*) FROM bookings b WHERE b.car_id = c.id AND b.status IN ('PENDING', 'CONFIRMED')) as active_bookings FROM cars c ORDER BY c.category, c.brand";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                cars.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error fetching all cars", e);
        }
        return cars;
    }

    /** Returns all vehicles matching the given category. */
    public List<Car> findByCategory(String category) {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT c.*, (SELECT COUNT(*) FROM bookings b WHERE b.car_id = c.id AND b.status IN ('PENDING', 'CONFIRMED')) as active_bookings FROM cars c WHERE c.category = ? ORDER BY c.brand";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cars.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching cars by category: {}", category, e);
        }
        return cars;
    }

    /** Filters vehicles dynamically based on CarFilter properties */
    public List<Car> filterCars(CarFilter filter) {
        List<Car> cars = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT c.*, (SELECT COUNT(*) FROM bookings b WHERE b.car_id = c.id AND b.status IN ('PENDING', 'CONFIRMED')) as active_bookings FROM cars c WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (filter.getCategory() != null && !filter.getCategory().isEmpty()) {
            sql.append(" AND category = ?");
            params.add(filter.getCategory());
        }
        if (filter.getSubCategories() != null && !filter.getSubCategories().isEmpty()) {
            sql.append(" AND sub_category IN (");
            for (int i = 0; i < filter.getSubCategories().size(); i++) {
                sql.append("?");
                if (i < filter.getSubCategories().size() - 1) sql.append(",");
                params.add(filter.getSubCategories().get(i));
            }
            sql.append(")");
        }
        if (filter.getTransmissions() != null && !filter.getTransmissions().isEmpty()) {
            sql.append(" AND transmission IN (");
            for (int i = 0; i < filter.getTransmissions().size(); i++) {
                sql.append("?");
                if (i < filter.getTransmissions().size() - 1) sql.append(",");
                params.add(filter.getTransmissions().get(i));
            }
            sql.append(")");
        }
        if (filter.getFuelTypes() != null && !filter.getFuelTypes().isEmpty()) {
            sql.append(" AND fuel_type IN (");
            for (int i = 0; i < filter.getFuelTypes().size(); i++) {
                sql.append("?");
                if (i < filter.getFuelTypes().size() - 1) sql.append(",");
                params.add(filter.getFuelTypes().get(i));
            }
            sql.append(")");
        }
        if (filter.isUnlimitedMileage()) {
            sql.append(" AND unlimited_mileage = 1");
        }
        if (filter.isHasBabySeat()) {
            sql.append(" AND has_baby_seat = 1");
        }
        if (filter.isHasChildSeat()) {
            sql.append(" AND has_child_seat = 1");
        }
        if (filter.isHasGps()) {
            sql.append(" AND has_gps = 1");
        }
        if (filter.getMinSeats() != null) {
            sql.append(" AND seats >= ?");
            params.add(filter.getMinSeats());
        }
        if (filter.getMinPrice() != null) {
            sql.append(" AND price_per_day >= ?");
            params.add(filter.getMinPrice());
        }
        if (filter.getMaxPrice() != null) {
            sql.append(" AND price_per_day <= ?");
            params.add(filter.getMaxPrice());
        }

        sql.append(" ORDER BY brand");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cars.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error filtering cars", e);
        }
        return cars;
    }

    /** Finds a single vehicle by its ID. */
    public Car findById(int id) {
        String sql = "SELECT c.*, (SELECT COUNT(*) FROM bookings b WHERE b.car_id = c.id AND b.status IN ('PENDING', 'CONFIRMED')) as active_bookings FROM cars c WHERE c.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding car by ID: {}", id, e);
        }
        return null;
    }

    /** Inserts a new vehicle. Returns true on success. */
    public boolean save(Car car) {
        String sql = "INSERT INTO cars (brand, model, category, sub_category, price_per_day, image, transmission, fuel_type, seats, unlimited_mileage, has_baby_seat, has_child_seat, has_gps, quantity) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, car.getBrand());
            ps.setString(2, car.getModel());
            ps.setString(3, car.getCategory());
            ps.setString(4, car.getSubCategory());
            ps.setDouble(5, car.getPricePerDay());
            ps.setString(6, car.getImage());
            ps.setString(7, car.getTransmission());
            ps.setString(8, car.getFuelType());
            ps.setInt(9, car.getSeats());
            ps.setBoolean(10, car.isUnlimitedMileage());
            ps.setBoolean(11, car.isHasBabySeat());
            ps.setBoolean(12, car.isHasChildSeat());
            ps.setBoolean(13, car.isHasGps());
            ps.setInt(14, car.getQuantity());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error saving car: {} {}", car.getBrand(), car.getModel(), e);
        }
        return false;
    }

    /** Updates an existing vehicle. Returns true on success. */
    public boolean update(Car car) {
        String sql = "UPDATE cars SET brand = ?, model = ?, category = ?, sub_category = ?, price_per_day = ?, image = ?, "
                   + "transmission = ?, fuel_type = ?, seats = ?, unlimited_mileage = ?, has_baby_seat = ?, has_child_seat = ?, has_gps = ?, quantity = ? "
                   + "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, car.getBrand());
            ps.setString(2, car.getModel());
            ps.setString(3, car.getCategory());
            ps.setString(4, car.getSubCategory());
            ps.setDouble(5, car.getPricePerDay());
            ps.setString(6, car.getImage());
            ps.setString(7, car.getTransmission());
            ps.setString(8, car.getFuelType());
            ps.setInt(9, car.getSeats());
            ps.setBoolean(10, car.isUnlimitedMileage());
            ps.setBoolean(11, car.isHasBabySeat());
            ps.setBoolean(12, car.isHasChildSeat());
            ps.setBoolean(13, car.isHasGps());
            ps.setInt(14, car.getQuantity());
            ps.setInt(15, car.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating car ID: {}", car.getId(), e);
        }
        return false;
    }

    /** Deletes a vehicle by ID. Returns true on success. */
    public boolean delete(int id) {
        String sql = "DELETE FROM cars WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting car ID: {}", id, e);
        }
        return false;
    }

    /** Maps a ResultSet row to a Car object. */
    private Car mapRow(ResultSet rs) throws SQLException {
        Car car = new Car();
        car.setId(rs.getInt("id"));
        car.setBrand(rs.getString("brand"));
        car.setModel(rs.getString("model"));
        car.setCategory(rs.getString("category"));
        car.setPricePerDay(rs.getDouble("price_per_day"));
        car.setImage(rs.getString("image"));
        car.setSubCategory(rs.getString("sub_category"));
        car.setTransmission(rs.getString("transmission"));
        car.setFuelType(rs.getString("fuel_type"));
        car.setSeats(rs.getInt("seats"));
        car.setUnlimitedMileage(rs.getBoolean("unlimited_mileage"));
        car.setHasBabySeat(rs.getBoolean("has_baby_seat"));
        car.setHasChildSeat(rs.getBoolean("has_child_seat"));
        car.setHasGps(rs.getBoolean("has_gps"));
        car.setQuantity(rs.getInt("quantity"));

        int activeBookings = 0;
        try {
            activeBookings = rs.getInt("active_bookings");
        } catch (SQLException e) {
            // Ignore if active_bookings column is not present
        }
        car.setAvailableStock(car.getQuantity() - activeBookings);

        return car;
    }
}
