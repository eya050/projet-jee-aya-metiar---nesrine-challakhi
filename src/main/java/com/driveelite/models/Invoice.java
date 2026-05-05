package com.driveelite.models;

/**
 * Model class representing an invoice.
 * Invoices are generated automatically after a booking is saved.
 * Data is stored independently (not recalculated).
 */
public class Invoice {

    private int id;
    private int bookingId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String vehicleName;
    private String category;
    private String startDate;
    private String endDate;
    private double total;
    private String status;

    /* ---- Constructors ---- */

    public Invoice() {}

    /* ---- Getters & Setters ---- */

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getVehicleName() { return vehicleName; }
    public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /** Returns the full client name. */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** Dynamically calculates the number of days between start and end date */
    public long getRentalDays() {
        try {
            java.time.LocalDate start = java.time.LocalDate.parse(this.startDate);
            java.time.LocalDate end = java.time.LocalDate.parse(this.endDate);
            long days = java.time.temporal.ChronoUnit.DAYS.between(start, end);
            return days > 0 ? days : 1;
        } catch (Exception e) {
            return 1;
        }
    }

    /** Dynamically calculates the daily price rate based on total and days */
    public double getPricePerDay() {
        long days = getRentalDays();
        return total / days;
    }
}
