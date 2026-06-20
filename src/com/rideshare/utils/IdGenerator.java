package com.rideshare.utils;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {

    private static final AtomicInteger riderCounter = new AtomicInteger(1);
    private static final AtomicInteger driverCounter = new AtomicInteger(1);
    private static final AtomicInteger rideCounter = new AtomicInteger(1);
    private static final AtomicInteger vehicleCounter = new AtomicInteger(1);

    public static String nextRiderId() {
        return "R" + riderCounter.getAndIncrement();
    }

    public static String nextDriverId() {
        return "D" + driverCounter.getAndIncrement();
    }

    public static String nextRideId() {
        return "RIDE" + rideCounter.getAndIncrement();
    }

    public static String nextVehicleId() {
        return "V" + vehicleCounter.getAndIncrement();
    }
}
