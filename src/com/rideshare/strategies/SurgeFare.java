package com.rideshare.strategies;

import com.rideshare.enums.VehicleType;

public class SurgeFare implements FareStrategy {

    private final NormalFare normalFare = new NormalFare();
    private final double surgeMultiplier;

    public SurgeFare(double surgeMultiplier) {
        this.surgeMultiplier = surgeMultiplier;
    }

    @Override
    public double calculateFare(double distance, VehicleType vehicleType) {
        double base = normalFare.calculateFare(distance, vehicleType);
        return Math.round(base * surgeMultiplier * 100) / 100.0;
    }

    public double getSurgeMultiplier() {
        return surgeMultiplier;
    }

    @Override
    public String getStrategyName() {
        return "SURGE (x" + surgeMultiplier + ")";
    }
}
