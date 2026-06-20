package com.rideshare.strategies;

import com.rideshare.enums.VehicleType;

public class NormalFare implements FareStrategy {

    private static final double BASE_FARE = 40.0;
    private static final double RATE_PER_KM = 12.0;

    @Override
    public double calculateFare(double distance, VehicleType vehicleType) {
        double vehicleMultiplier = getVehicleMultiplier(vehicleType);
        double fare = BASE_FARE + (distance * RATE_PER_KM * vehicleMultiplier);
        return Math.round(fare * 100) / 100.0;
    }

    private double getVehicleMultiplier(VehicleType vehicleType) {
        switch (vehicleType) {
            case MINI:
                return 1.0;
            case SEDAN:
                return 1.3;
            case SUV:
                return 1.6;
            default:
                return 1.0;
        }
    }

    @Override
    public String getStrategyName() {
        return "NORMAL";
    }
}
