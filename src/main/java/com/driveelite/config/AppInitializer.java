package com.driveelite.config;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application initializer that creates database tables
 * and seeds sample data on startup (MySQL version).
 */
@WebListener
public class AppInitializer implements ServletContextListener {

    private static final Logger logger = LoggerFactory.getLogger(AppInitializer.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            /* ---- Create Tables ---- */

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS users (" +
                "    id          INT AUTO_INCREMENT PRIMARY KEY," +
                "    first_name  VARCHAR(255)    NOT NULL," +
                "    last_name   VARCHAR(255)    NOT NULL," +
                "    email       VARCHAR(255)    NOT NULL UNIQUE," +
                "    password    VARCHAR(255)    NOT NULL," +
                "    role        VARCHAR(50)     NOT NULL DEFAULT 'CLIENT'" +
                ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS cars (" +
                "    id            INT AUTO_INCREMENT PRIMARY KEY," +
                "    brand         VARCHAR(255)    NOT NULL," +
                "    model         VARCHAR(255)    NOT NULL," +
                "    category      VARCHAR(255)    NOT NULL," +
                "    sub_category  VARCHAR(50)     DEFAULT 'Medium Car'," +
                "    transmission  VARCHAR(50)     DEFAULT 'Manuelle'," +
                "    fuel_type     VARCHAR(50)     DEFAULT 'Essence ou diesel'," +
                "    seats         INT             DEFAULT 5," +
                "    unlimited_mileage TINYINT(1)  DEFAULT 1," +
                "    has_baby_seat TINYINT(1)      DEFAULT 0," +
                "    has_child_seat TINYINT(1)     DEFAULT 0," +
                "    has_gps       TINYINT(1)      DEFAULT 0," +
                "    price_per_day DOUBLE          NOT NULL," +
                "    image         VARCHAR(255)," +
                "    quantity      INT             DEFAULT 1" +
                ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS bookings (" +
                "    id              INT AUTO_INCREMENT PRIMARY KEY," +
                "    user_id         INT NOT NULL," +
                "    car_id          INT NOT NULL," +
                "    first_name      VARCHAR(255)    NOT NULL," +
                "    last_name       VARCHAR(255)    NOT NULL," +
                "    email           VARCHAR(255)    NOT NULL," +
                "    phone           VARCHAR(50)     NOT NULL," +
                "    start_date      VARCHAR(50)     NOT NULL," +
                "    end_date        VARCHAR(50)     NOT NULL," +
                "    total_price     DOUBLE          NOT NULL," +
                "    status          VARCHAR(50)     NOT NULL DEFAULT 'PENDING'," +
                "    payment_status  VARCHAR(50)     NOT NULL DEFAULT 'UNPAID'," +
                "    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "    FOREIGN KEY (car_id)  REFERENCES cars(id) ON DELETE CASCADE" +
                ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS invoices (" +
                "    id           INT AUTO_INCREMENT PRIMARY KEY," +
                "    booking_id   INT NOT NULL," +
                "    first_name   VARCHAR(255)    NOT NULL," +
                "    last_name    VARCHAR(255)    NOT NULL," +
                "    email        VARCHAR(255)    NOT NULL," +
                "    phone        VARCHAR(50)     NOT NULL," +
                "    vehicle_name VARCHAR(255)    NOT NULL," +
                "    category     VARCHAR(255)    NOT NULL," +
                "    start_date   VARCHAR(50)     NOT NULL," +
                "    end_date     VARCHAR(50)     NOT NULL," +
                "    total        DOUBLE          NOT NULL," +
                "    status       VARCHAR(50)     NOT NULL DEFAULT 'VALID'," +
                "    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE" +
                ")"
            );

            /* ---- Seed Sample Data ---- */
            seedData(conn);

            logger.info("[DriveElite] MySQL Database initialized successfully.");

        } catch (SQLException e) {
            logger.error("CRITICAL: Database initialization failed!", e);
            // Don't throw RuntimeException, let the app start even if DB fails initially
        }
    }

    /**
     * Seeds admin user and sample vehicles if the database is empty.
     */
    private void seedData(Connection conn) throws SQLException {
        // Check if data already exists
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM cars")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return; // Already seeded
            }
        }

        // --- Admin user ---
        String userSql = "INSERT IGNORE INTO users (first_name, last_name, email, password, role) "
                       + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(userSql)) {
            ps.setString(1, "Admin");
            ps.setString(2, "DriveElite");
            ps.setString(3, "admin@driveelite.com");
            ps.setString(4, BCrypt.hashpw("admin123", BCrypt.gensalt()));
            ps.setString(5, "ADMIN");
            ps.executeUpdate();
        }

        // --- Employer user ---
        try (PreparedStatement ps = conn.prepareStatement(userSql)) {
            ps.setString(1, "Employer");
            ps.setString(2, "DriveElite");
            ps.setString(3, "employer@driveelite.com");
            ps.setString(4, BCrypt.hashpw("employer123", BCrypt.gensalt()));
            ps.setString(5, "EMPLOYER");
            ps.executeUpdate();
        }

        // --- Sample vehicles ---
        String carSql = "INSERT INTO cars (brand, model, category, sub_category, transmission, fuel_type, seats, unlimited_mileage, has_baby_seat, has_child_seat, has_gps, price_per_day, image, quantity) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] vehicles = {
            // CARS
            {"Peugeot",    "208",            "Car", "Small Car",  "Manuelle",    "Essence", 5, true, true, false, false, 90.0,  "image/208.jpg", 3},
            {"Peugeot",    "308",            "Car", "Medium Car", "Automatique", "Diesel",  5, true, false, true, true,  140.0, "image/Peugeot 308.jpg", 2},
            {"Audi",       "A4",             "Car", "Medium Car", "Automatique", "Hybride", 5, true, false, false, true, 350.0, "image/Audi A4.jpg", 1},
            {"Audi",       "A6",             "Car", "Large Car",  "Automatique", "Hybride rechargeable", 5, true, true, true, true, 450.0, "image/Audi A6.jpg", 1},
            {"BMW",        "Series 3",       "Car", "Medium Car", "Automatique", "Essence", 5, true, false, false, true, 350.0, "image/BMW Series 3.jpg", 2},
            {"BMW",        "Series 5",       "Car", "Large Car",  "Automatique", "Diesel",  5, true, true, true, true, 450.0, "image/BMW Series 5.jpg", 1},
            {"Renault",    "Clio 4",         "Car", "Small Car",  "Manuelle",    "Essence", 5, true, false, true, false, 80.0,  "image/clio4.jpg", 4},
            {"Renault",    "Clio 5",         "Car", "Small Car",  "Manuelle",    "Hybride", 5, true, true, false, true,  120.0, "image/clio5.png", 3},
            {"Renault",    "Megane",         "Car", "Medium Car", "Manuelle",    "Diesel",  5, true, false, false, true, 130.0, "image/Renault Megane.jpg", 2},
            {"Dacia",      "Logan",          "Car", "Small Car",  "Manuelle",    "Diesel",  5, false, false, false, false, 90.0, "image/dacia.jpg", 5},
            {"Volkswagen", "Golf 8",         "Car", "Medium Car", "Automatique", "Essence", 5, true, false, true, true,  180.0, "image/golf8.jpg", 2},
            {"Hyundai",    "i20",            "Car", "Small Car",  "Automatique", "Essence", 5, true, false, false, false, 110.0, "image/hyndaiu20.jpg", 3},
            {"Hyundai",    "i10",            "Car", "Small Car",  "Manuelle",    "Essence", 4, true, false, false, false, 90.0,  "image/hyndaii10.jpg", 4},
            {"Kia",        "Picanto",        "Car", "Small Car",  "Manuelle",    "Essence", 4, true, false, false, false, 90.0,  "image/kia picanto.jpg", 4},
            {"Mercedes",   "C-Class",        "Car", "Medium Car", "Automatique", "Diesel",  5, true, false, false, true, 360.0, "image/Mercedes C-Class.jpg", 1},
            {"Mercedes",   "E-Class",        "Car", "Large Car",  "Automatique", "Hybride rechargeable", 5, true, true, false, true, 460.0, "image/Mercedes E-Class.jpg", 1},
            {"Seat",       "Leon",           "Car", "Medium Car", "Automatique", "Essence", 5, true, false, true, true,  140.0, "image/Seat Leon.jpg", 2},
            {"Toyota",     "Corolla",        "Car", "Medium Car", "Automatique", "Hybride", 5, true, false, false, true, 150.0, "image/Toyota Corolla.jpg", 3},
            {"Toyota",     "Yaris",          "Car", "Small Car",  "Automatique", "Hybride", 5, true, false, false, false, 130.0, "image/Toyota Yaris.jpg", 3},
            {"Fiat",       "Panda",          "Car", "Small Car",  "Manuelle",    "Essence", 4, false, false, false, false, 80.0, "image/panda.jpg", 5},

            // TRUCKS & SUVS -> category = Truck
            {"Ford",       "F-150",          "Truck", "SUV",      "Automatique", "Essence", 5, true, false, false, true, 350.0, "image/Ford F-150.jpg", 2},
            {"Chevrolet",  "Silverado",      "Truck", "SUV",      "Automatique", "Essence", 5, false, false, false, true, 400.0, "image/Chevrolet Silverado.jpg", 1},
            {"Dodge",      "Ram 1500",       "Truck", "SUV",      "Automatique", "Essence", 5, true, false, false, true, 380.0, "image/Dodge Ram 1500.jpg", 1},
            {"GMC",        "Sierra",         "Truck", "SUV",      "Automatique", "Essence", 5, true, false, false, true, 410.0, "image/GMC Sierra.jpg", 1},
            {"Isuzu",      "D-Max",          "Truck", "SUV",      "Manuelle",    "Diesel",  5, true, false, false, true, 260.0, "image/Isuzu D-Max.jpg", 2},
            {"Mitsubishi", "L200",           "Truck", "SUV",      "Manuelle",    "Diesel",  5, true, false, false, true, 240.0, "image/Mitsubishi L200.jpg", 2},
            {"Nissan",     "Navara",         "Truck", "SUV",      "Manuelle",    "Diesel",  5, true, false, false, false, 220.0, "image/Nissan Navara.jpg", 2},
            {"Land Rover", "Range Rover Evoque", "Truck", "SUV",  "Automatique", "Hybride", 5, true, true, true, true,   400.0, "image/Range Rover Evoque.jpg", 1},
            {"Hyundai",    "Tucson",         "Truck", "SUV",      "Automatique", "Diesel",  5, true, true, false, true,  250.0, "image/Hyundai Tucson.jpg", 2},
            {"Kia",        "Sportage",       "Truck", "SUV",      "Automatique", "Diesel",  5, true, true, false, true,  240.0, "image/Kia Sportage.jpg", 2},
            
            // MINIBUSES
            {"Fiat",       "Ducato",         "Minibus", "Minibus", "Manuelle",   "Diesel", 9, true, false, false, true,   230.0, "image/Fiat Ducato.jpg", 2},
            {"Ford",       "Transit",        "Minibus", "Minibus", "Manuelle",   "Diesel", 9, true, false, false, true,   260.0, "image/Ford Transit.jpg", 2},
            {"Mercedes",   "Sprinter",       "Minibus", "Minibus", "Manuelle",   "Diesel", 9, true, true, true, true,     400.0, "image/Mercedes Sprinter.jpg", 1},
            {"Peugeot",    "Boxer",          "Minibus", "Minibus", "Manuelle",   "Diesel", 9, true, false, false, true,   240.0, "image/Peugeot Boxer.jpg", 2},
            {"Renault",    "Master",         "Minibus", "Minibus", "Manuelle",   "Diesel", 9, true, false, false, true,   250.0, "image/Renault Master.jpg", 2},
            {"Volkswagen", "Crafter",        "Minibus", "Minibus", "Manuelle",   "Diesel", 9, true, true, false, true,    280.0, "image/Volkswagen Crafter.jpg", 2},

            // MOTORCYCLES
            {"BMW",        "R 1250 GS",      "Motorcycle", "Motorcycle", "Manuelle", "Essence", 2, true, false, false, false, 250.0, "image/BMW R 1250 GS.jpg", 1},
            {"Ducati",     "Monster",        "Motorcycle", "Motorcycle", "Manuelle", "Essence", 2, true, false, false, false, 200.0, "image/Ducati Monster.jpg", 1},
            {"Honda",      "CB650R",         "Motorcycle", "Motorcycle", "Manuelle", "Essence", 2, true, false, false, false, 140.0, "image/Honda CB650R.jpg", 2},
            {"Kawasaki",   "Z900",           "Motorcycle", "Motorcycle", "Manuelle", "Essence", 2, true, false, false, false, 180.0, "image/Kawasaki Z900.jpg", 2},
            {"Suzuki",     "SV650",          "Motorcycle", "Motorcycle", "Manuelle", "Essence", 2, true, false, false, false, 130.0, "image/Suzuki SV650.jpg", 2},
            {"Yamaha",     "MT-07",          "Motorcycle", "Motorcycle", "Manuelle", "Essence", 2, true, false, false, false, 120.0, "image/Yamaha MT-07.jpg", 3},
        };

        try (PreparedStatement ps = conn.prepareStatement(carSql)) {
            for (Object[] v : vehicles) {
                ps.setString(1, (String) v[0]);
                ps.setString(2, (String) v[1]);
                ps.setString(3, (String) v[2]);
                ps.setString(4, (String) v[3]);
                ps.setString(5, (String) v[4]);
                ps.setString(6, (String) v[5]);
                ps.setInt(7, (Integer) v[6]);
                ps.setBoolean(8, (Boolean) v[7]);
                ps.setBoolean(9, (Boolean) v[8]);
                ps.setBoolean(10, (Boolean) v[9]);
                ps.setBoolean(11, (Boolean) v[10]);
                ps.setDouble(12, (Double) v[11]);
                ps.setString(13, (String) v[12]);
                ps.setInt(14, (Integer) v[13]);
                ps.executeUpdate();
            }
        }

        logger.info("[DriveElite] Sample data seeded (1 admin + 1 employer + {} vehicles).", vehicles.length);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("[DriveElite] Application shutting down.");
    }
}
