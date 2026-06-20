package com.rideshare.utils;

public class EtaCalculator {

    // Assume average speed of 30 km/h (or distance units per hour) for simulation
    private static final double AVERAGE_SPEED = 30.0;

    public static double calculateEtaMinutes(double distance) {
        if (distance <= 0) return 1.0;
        double hours = distance / AVERAGE_SPEED;
        double minutes = hours * 60;
        return Math.max(1.0, Math.round(minutes * 100) / 100.0);
    }
}
