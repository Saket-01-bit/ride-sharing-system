package com.rideshare.services;

import com.rideshare.enums.RideStatus;
import com.rideshare.enums.VehicleType;
import com.rideshare.exceptions.InvalidRideException;
import com.rideshare.exceptions.InvalidRideStateException;
import com.rideshare.exceptions.NoDriverAvailableException;
import com.rideshare.models.Driver;
import com.rideshare.models.Ride;
import com.rideshare.models.Rider;
import com.rideshare.strategies.FareStrategy;
import com.rideshare.strategies.NormalFare;
import com.rideshare.strategies.SurgeFare;
import com.rideshare.utils.EtaCalculator;
import com.rideshare.utils.IdGenerator;

import java.util.LinkedHashMap;
import java.util.Map;

public class RideService {

    private static final double CANCELLATION_PENALTY = 25.0;
    // If demand (riders requesting) significantly exceeds available drivers -> surge
    private static final double SURGE_DEMAND_RATIO_THRESHOLD = 1.5;
    private static final double SURGE_MULTIPLIER = 1.75;

    private final Map<String, Ride> rides = new LinkedHashMap<>();
    private final DriverService driverService;
    private final MatchingService matchingService;

    // tracks how many ride requests are currently pending, to simulate demand pressure
    private int pendingRequestCount = 0;

    public RideService(DriverService driverService, MatchingService matchingService) {
        this.driverService = driverService;
        this.matchingService = matchingService;
    }

    /**
     * Requests a ride: finds a driver, computes fare using the appropriate
     * strategy (Normal vs Surge), and marks the driver as assigned (ACCEPTED).
     */
    public Ride requestRide(Rider rider, int destination, VehicleType vehicleType)
            throws NoDriverAvailableException {

        pendingRequestCount++;
        try {
            Driver driver = matchingService.findNearestAvailableDriver(rider.getLocation(), vehicleType);

            String rideId = IdGenerator.nextRideId();
            Ride ride = new Ride(rideId, rider, rider.getLocation(), destination, vehicleType);

            FareStrategy fareStrategy = resolveFareStrategy();
            double fare = fareStrategy.calculateFare(ride.getDistance(), vehicleType);
            ride.setFare(fare);
            ride.setEtaMinutes(EtaCalculator.calculateEtaMinutes(
                    Math.abs(driver.getLocation() - rider.getLocation())));

            driver.setAvailable(false);
            ride.setDriver(driver);
            ride.setStatus(RideStatus.ACCEPTED);

            rides.put(rideId, ride);
            return ride;
        } finally {
            pendingRequestCount--;
        }
    }

    /**
     * Decides whether surge pricing applies based on current demand vs supply.
     * Demand is approximated by pending requests + 1 (this request) vs available drivers.
     */
    private FareStrategy resolveFareStrategy() {
        int availableDrivers = driverService.availableDriverCount();
        int totalDrivers = driverService.totalDriverCount();
        int activeDemand = pendingRequestCount; // includes current request

        if (totalDrivers == 0) {
            return new NormalFare();
        }

        boolean lowSupply = availableDrivers == 0
                || (double) activeDemand / Math.max(1, availableDrivers) >= SURGE_DEMAND_RATIO_THRESHOLD;

        if (lowSupply && availableDrivers < totalDrivers) {
            return new SurgeFare(SURGE_MULTIPLIER);
        }
        return new NormalFare();
    }

    public Ride startRide(String rideId) throws InvalidRideException, InvalidRideStateException {
        Ride ride = getRideOrThrow(rideId);
        if (ride.getStatus() != RideStatus.ACCEPTED) {
            throw new InvalidRideStateException(
                    "Ride cannot be started. Current status: " + ride.getStatus());
        }
        ride.setStatus(RideStatus.ONGOING);
        return ride;
    }

    public Ride endRide(String rideId) throws InvalidRideException, InvalidRideStateException {
        Ride ride = getRideOrThrow(rideId);
        if (ride.getStatus() != RideStatus.ONGOING) {
            throw new InvalidRideStateException(
                    "Ride cannot be ended. Current status: " + ride.getStatus());
        }
        ride.setStatus(RideStatus.COMPLETED);
        ride.getDriver().setAvailable(true);
        ride.getRider().addRideToHistory(ride);
        return ride;
    }

    /**
     * Handles cancellation by either party. Applies a penalty if the ride
     * had already progressed past REQUESTED/ACCEPTED into ONGOING.
     */
    public Ride cancelRide(String rideId, boolean cancelledByDriver)
            throws InvalidRideException, InvalidRideStateException {

        Ride ride = getRideOrThrow(rideId);
        if (ride.getStatus() == RideStatus.COMPLETED || ride.getStatus() == RideStatus.CANCELLED) {
            throw new InvalidRideStateException(
                    "Ride cannot be cancelled. Current status: " + ride.getStatus());
        }

        boolean midRide = ride.getStatus() == RideStatus.ONGOING;

        ride.setStatus(RideStatus.CANCELLED);
        if (ride.getDriver() != null) {
            ride.getDriver().setAvailable(true);
        }

        if (midRide) {
            // Apply penalty fare for mid-ride cancellation
            ride.setFare(CANCELLATION_PENALTY);
            if (cancelledByDriver) {
                ride.getDriver().incrementCancellation();
            } else {
                ride.getRider().incrementCancellation();
            }
        } else if (!cancelledByDriver) {
            // Early rider cancellation: smaller penalty
            ride.setFare(0.0);
            ride.getRider().incrementCancellation();
        } else {
            ride.setFare(0.0);
            ride.getDriver().incrementCancellation();
        }

        return ride;
    }

    public void rateDriver(String rideId, double rating)
            throws InvalidRideException, InvalidRideStateException {
        Ride ride = getRideOrThrow(rideId);
        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new InvalidRideStateException("Can only rate a completed ride.");
        }
        ride.getDriver().addRating(rating);
        ride.setDriverRatingGiven(rating);
    }

    public Ride getRideOrThrow(String rideId) throws InvalidRideException {
        Ride ride = rides.get(rideId);
        if (ride == null) {
            throw new InvalidRideException("Invalid ride ID: " + rideId);
        }
        return ride;
    }

    public Map<String, Ride> getAllRides() {
        return rides;
    }
}
