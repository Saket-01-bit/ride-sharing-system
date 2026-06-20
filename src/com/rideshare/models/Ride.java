package com.rideshare.models;

import com.rideshare.enums.RideStatus;
import com.rideshare.enums.VehicleType;

public class Ride {
    private final String rideId;
    private final Rider rider;
    private Driver driver;
    private final int source;
    private final int destination;
    private final VehicleType requestedVehicleType;
    private double fare;
    private double distance;
    private double etaMinutes;
    private RideStatus status;
    private Double driverRatingGiven;

    public Ride(String rideId, Rider rider, int source, int destination, VehicleType requestedVehicleType) {
        this.rideId = rideId;
        this.rider = rider;
        this.source = source;
        this.destination = destination;
        this.requestedVehicleType = requestedVehicleType;
        this.distance = Math.abs(destination - source);
        this.status = RideStatus.REQUESTED;
    }

    public String getRideId() {
        return rideId;
    }

    public Rider getRider() {
        return rider;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public int getSource() {
        return source;
    }

    public int getDestination() {
        return destination;
    }

    public VehicleType getRequestedVehicleType() {
        return requestedVehicleType;
    }

    public double getFare() {
        return fare;
    }

    public void setFare(double fare) {
        this.fare = fare;
    }

    public double getDistance() {
        return distance;
    }

    public double getEtaMinutes() {
        return etaMinutes;
    }

    public void setEtaMinutes(double etaMinutes) {
        this.etaMinutes = etaMinutes;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }

    public void setDriverRatingGiven(Double rating) {
        this.driverRatingGiven = rating;
    }

    public Double getDriverRatingGiven() {
        return driverRatingGiven;
    }

    @Override
    public String toString() {
        return String.format(
                "Ride[%s] %s -> %s | Rider: %s | Driver: %s | Distance: %.1f | Fare: %.2f | Status: %s",
                rideId, source, destination, rider.getName(),
                driver == null ? "N/A" : driver.getName(),
                distance, fare, status);
    }
}
