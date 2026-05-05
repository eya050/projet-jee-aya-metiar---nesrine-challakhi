package com.driveelite.models;

/**
 * Model class representing a vehicle booking/reservation.
 * Statuses: PENDING, CONFIRMED, CANCELLED
 */
public class Booking {

    private int id;
    private int userId;
    private int carId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String startDate;
    private String endDate;
    private double totalPrice;
    private String status;
    private String paymentStatus;

    /* ---- Constructors ---- */

    public Booking() {}

    /* ---- Getters & Setters ---- */

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getCarId() { return carId; }
    public void setCarId(int carId) { this.carId = carId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    /** Returns the full client name. */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
