package com.driveelite.models;

import java.util.List;

public class CarFilter {
    private String category;
    private List<String> subCategories;
    private List<String> transmissions;
    private List<String> fuelTypes;
    private boolean unlimitedMileage;
    private boolean hasBabySeat;
    private boolean hasChildSeat;
    private boolean hasGps;
    private Integer minSeats;
    private Double minPrice;
    private Double maxPrice;

    public CarFilter() {}

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<String> getSubCategories() { return subCategories; }
    public void setSubCategories(List<String> subCategories) { this.subCategories = subCategories; }

    public List<String> getTransmissions() { return transmissions; }
    public void setTransmissions(List<String> transmissions) { this.transmissions = transmissions; }

    public List<String> getFuelTypes() { return fuelTypes; }
    public void setFuelTypes(List<String> fuelTypes) { this.fuelTypes = fuelTypes; }

    public boolean isUnlimitedMileage() { return unlimitedMileage; }
    public void setUnlimitedMileage(boolean unlimitedMileage) { this.unlimitedMileage = unlimitedMileage; }

    public boolean isHasBabySeat() { return hasBabySeat; }
    public void setHasBabySeat(boolean hasBabySeat) { this.hasBabySeat = hasBabySeat; }

    public boolean isHasChildSeat() { return hasChildSeat; }
    public void setHasChildSeat(boolean hasChildSeat) { this.hasChildSeat = hasChildSeat; }

    public boolean isHasGps() { return hasGps; }
    public void setHasGps(boolean hasGps) { this.hasGps = hasGps; }

    public Integer getMinSeats() { return minSeats; }
    public void setMinSeats(Integer minSeats) { this.minSeats = minSeats; }

    public Double getMinPrice() { return minPrice; }
    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }

    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }
}
