package com.carrental.model;

import java.sql.Timestamp;

public class Car {
    /** Số lượng tối đa mỗi loại xe có thể cho thuê đồng thời. */
    public static final int MAX_UNITS = 5;

    private int id;
    private String name;
    private String brand;
    private String type;
    private int seats;
    private long pricePerDay;
    private String description;
    private String image;
    private String status;
    private Timestamp createdAt;
    /** Số xe còn trống (tính động, không lưu DB). */
    private int availableCount = MAX_UNITS;

    public Car() {}

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public long getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(long pricePerDay) { this.pricePerDay = pricePerDay; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public int getAvailableCount() { return availableCount; }
    public void setAvailableCount(int availableCount) { this.availableCount = availableCount; }

    public boolean isAvailable() {
        return "available".equalsIgnoreCase(this.status) && availableCount > 0;
    }

    public boolean isSoldOut() {
        return availableCount <= 0;
    }
}
