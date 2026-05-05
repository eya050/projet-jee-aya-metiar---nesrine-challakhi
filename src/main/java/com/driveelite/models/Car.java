package com.driveelite.models;

/**
 * Model class representing a vehicle.
 * Categories: Car, Truck, Motorcycle, Minibus
 */
public class Car {

    private int id;
    private String brand;
    private String model;
    private String category;
    private double pricePerDay;
    private String image;
    private String transmission;
    private String fuelType;
    private int seats;
    private boolean unlimitedMileage;
    private boolean hasBabySeat;
    private boolean hasChildSeat;
    private boolean hasGps;
    private String subCategory;
    private int quantity;
    private int availableStock; // Calculated dynamically (quantity - active bookings)

    /* ---- Constructors ---- */

    public Car() {}

    /* ---- Getters & Setters ---- */

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) { this.transmission = transmission; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public boolean isUnlimitedMileage() { return unlimitedMileage; }
    public void setUnlimitedMileage(boolean unlimitedMileage) { this.unlimitedMileage = unlimitedMileage; }

    public boolean isHasBabySeat() { return hasBabySeat; }
    public void setHasBabySeat(boolean hasBabySeat) { this.hasBabySeat = hasBabySeat; }

    public boolean isHasChildSeat() { return hasChildSeat; }
    public void setHasChildSeat(boolean hasChildSeat) { this.hasChildSeat = hasChildSeat; }

    public boolean isHasGps() { return hasGps; }
    public void setHasGps(boolean hasGps) { this.hasGps = hasGps; }

    public String getSubCategory() { return subCategory; }
    public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getAvailableStock() { return availableStock; }
    public void setAvailableStock(int availableStock) { this.availableStock = availableStock; }

    /** Returns "Brand Model" format. */
    public String getFullName() {
        return brand + " " + model;
    }
}
