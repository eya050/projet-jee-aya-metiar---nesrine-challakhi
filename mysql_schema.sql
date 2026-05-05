
CREATE DATABASE IF NOT EXISTS driveelite;
USE driveelite;

CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    first_name  VARCHAR(255) NOT NULL,
    last_name   VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(50)  NOT NULL DEFAULT 'CLIENT'
);


CREATE TABLE IF NOT EXISTS cars (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    brand             VARCHAR(255) NOT NULL,
    model             VARCHAR(255) NOT NULL,
    category          VARCHAR(255) NOT NULL,
    price_per_day     DOUBLE       NOT NULL,
    image             VARCHAR(255),
    sub_category      VARCHAR(255),
    transmission      VARCHAR(50),
    fuel_type         VARCHAR(50),
    seats             INT          DEFAULT 5,
    unlimited_mileage TINYINT(1)   DEFAULT 0,
    has_baby_seat     TINYINT(1)   DEFAULT 0,
    has_child_seat    TINYINT(1)   DEFAULT 0,
    has_gps           TINYINT(1)   DEFAULT 0,
    quantity          INT          DEFAULT 1
);

CREATE TABLE IF NOT EXISTS bookings (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT          NOT NULL,
    car_id         INT          NOT NULL,
    first_name     VARCHAR(255) NOT NULL,
    last_name      VARCHAR(255) NOT NULL,
    email          VARCHAR(255) NOT NULL,
    phone          VARCHAR(50)  NOT NULL,
    start_date     VARCHAR(50)  NOT NULL,
    end_date       VARCHAR(50)  NOT NULL,
    total_price    DOUBLE       NOT NULL,
    status         VARCHAR(50)  NOT NULL DEFAULT 'PENDING',
    payment_status VARCHAR(50)  NOT NULL DEFAULT 'UNPAID',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (car_id)  REFERENCES cars(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS invoices (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    booking_id   INT          NOT NULL,
    first_name   VARCHAR(255) NOT NULL,
    last_name    VARCHAR(255) NOT NULL,
    email        VARCHAR(255) NOT NULL,
    phone        VARCHAR(50)  NOT NULL,
    vehicle_name VARCHAR(255) NOT NULL,
    category     VARCHAR(255) NOT NULL,
    start_date   VARCHAR(50)  NOT NULL,
    end_date     VARCHAR(50)  NOT NULL,
    total        DOUBLE       NOT NULL,
    status       VARCHAR(50)  NOT NULL DEFAULT 'VALID',
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

INSERT INTO users (first_name, last_name, email, password, role) 
VALUES ('System', 'Admin', 'admin@driveelite.com', '$2a$10$wE/.73jZ9Gj/hP2L71Y/sOYuXf1zHl5N2h7Z/VqXm5ZqV3Yh/jN5G', 'ADMIN')
ON DUPLICATE KEY UPDATE role='ADMIN';

INSERT INTO users (first_name, last_name, email, password, role) 
VALUES ('System', 'Employer', 'employer@driveelite.com', '$2a$10$wE/.73jZ9Gj/hP2L71Y/sOYuXf1zHl5N2h7Z/VqXm5ZqV3Yh/jN5G', 'EMPLOYER')
ON DUPLICATE KEY UPDATE role='EMPLOYER';
