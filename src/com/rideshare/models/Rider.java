package com.rideshare.models;

import java.util.ArrayList;
import java.util.List;

public class Rider extends User {
    private final List<Ride> rideHistory = new ArrayList<>();
    private int cancellationCount = 0;

    public Rider(String id, String name, int location) {
        super(id, name, location);
    }

    public List<Ride> getRideHistory() {
        return rideHistory;
    }

    public void addRideToHistory(Ride ride) {
        rideHistory.add(ride);
    }

    public void incrementCancellation() {
        cancellationCount++;
    }

    public int getCancellationCount() {
        return cancellationCount;
    }

    @Override
    public String toString() {
        return String.format("Rider[%s] %s | Location: %d | Rides taken: %d",
                id, name, location, rideHistory.size());
    }
}
