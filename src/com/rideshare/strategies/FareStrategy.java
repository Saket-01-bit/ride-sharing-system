package com.rideshare.strategies;

import com.rideshare.enums.VehicleType;

public interface FareStrategy {
    double calculateFare(double distance, VehicleType vehicleType);

    String getStrategyName();
}
