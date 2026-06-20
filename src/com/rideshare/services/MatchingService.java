package com.rideshare.services;

import com.rideshare.enums.VehicleType;
import com.rideshare.exceptions.NoDriverAvailableException;
import com.rideshare.models.Driver;

import java.util.List;

public class MatchingService {

    private final DriverService driverService;

    public MatchingService(DriverService driverService) {
        this.driverService = driverService;
    }

    /**
     * Finds the nearest available driver matching the requested vehicle type.
     * Falls back to any available driver if no exact vehicle type match exists.
     */
    public Driver findNearestAvailableDriver(int riderLocation, VehicleType preferredType)
            throws NoDriverAvailableException {

        List<Driver> available = driverService.getAvailableDrivers();
        if (available.isEmpty()) {
            throw new NoDriverAvailableException("No drivers are currently available.");
        }

        Driver bestMatch = null;
        int bestDistance = Integer.MAX_VALUE;

        // First pass: try to match exact vehicle type
        for (Driver driver : available) {
            if (driver.getVehicle().getType() == preferredType) {
                int distance = Math.abs(driver.getLocation() - riderLocation);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestMatch = driver;
                }
            }
        }

        if (bestMatch != null) {
            return bestMatch;
        }

        // Second pass: no exact match, pick nearest available driver of any type
        for (Driver driver : available) {
            int distance = Math.abs(driver.getLocation() - riderLocation);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestMatch = driver;
            }
        }

        if (bestMatch == null) {
            throw new NoDriverAvailableException("No drivers are currently available.");
        }

        return bestMatch;
    }
}
