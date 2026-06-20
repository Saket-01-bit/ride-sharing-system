package com.rideshare.models;

import java.util.ArrayList;
import java.util.List;

public class Driver extends User {
    private boolean available;
    private final Vehicle vehicle;
    private final List<Double> ratings = new ArrayList<>();
    private int cancellationCount = 0;

    public Driver(String id, String name, int location, Vehicle vehicle) {
        super(id, name, location);
        this.vehicle = vehicle;
        this.available = true;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void addRating(double rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        ratings.add(rating);
    }

    public double getRating() {
        if (ratings.isEmpty()) {
            return 5.0; // default rating for new drivers
        }
        double sum = 0;
        for (double r : ratings) sum += r;
        return Math.round((sum / ratings.size()) * 100) / 100.0;
    }

    public void incrementCancellation() {
        cancellationCount++;
    }

    public int getCancellationCount() {
        return cancellationCount;
    }

    @Override
    public String toString() {
        return String.format("Driver[%s] %s | Vehicle: %s | Rating: %.2f | Available: %s | Location: %d",
                id, name, vehicle, getRating(), available, location);
    }
}
