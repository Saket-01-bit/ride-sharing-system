package com.rideshare.main;

import com.rideshare.enums.VehicleType;
import com.rideshare.exceptions.InvalidRideException;
import com.rideshare.exceptions.InvalidRideStateException;
import com.rideshare.exceptions.NoDriverAvailableException;
import com.rideshare.exceptions.UserNotFoundException;
import com.rideshare.models.Driver;
import com.rideshare.models.Ride;
import com.rideshare.models.Rider;
import com.rideshare.services.DriverService;
import com.rideshare.services.MatchingService;
import com.rideshare.services.RideService;
import com.rideshare.services.RiderService;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final RiderService riderService = new RiderService();
    private static final DriverService driverService = new DriverService();
    private static final MatchingService matchingService = new MatchingService(driverService);
    private static final RideService rideService = new RideService(driverService, matchingService);

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("   RIDE-SHARING SYSTEM (Console-Based Demo)");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        registerRider();
                        break;
                    case "2":
                        registerDriver();
                        break;
                    case "3":
                        requestRide();
                        break;
                    case "4":
                        startRide();
                        break;
                    case "5":
                        endRide();
                        break;
                    case "6":
                        viewRideHistory();
                        break;
                    case "7":
                        cancelRide();
                        break;
                    case "8":
                        rateDriver();
                        break;
                    case "9":
                        viewAllDrivers();
                        break;
                    case "10":
                        viewAllRides();
                        break;
                    case "0":
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("-------------------------------------------------");
        System.out.println("1. Register Rider");
        System.out.println("2. Register Driver");
        System.out.println("3. Request Ride");
        System.out.println("4. Start Ride");
        System.out.println("5. End Ride");
        System.out.println("6. View Ride History");
        System.out.println("7. Cancel Ride");
        System.out.println("8. Rate Driver");
        System.out.println("9. View All Drivers");
        System.out.println("10. View All Rides");
        System.out.println("0. Exit");
        System.out.println("-------------------------------------------------");
        System.out.print("Choose an option: ");
    }

    private static void registerRider() {
        System.out.print("Enter rider name: ");
        String name = scanner.nextLine().trim();
        int location = readInt("Enter rider location (0-100): ");
        Rider rider = riderService.registerRider(name, location);
        System.out.println("Rider registered successfully: " + rider);
    }

    private static void registerDriver() {
        System.out.print("Enter driver name: ");
        String name = scanner.nextLine().trim();
        int location = readInt("Enter driver location (0-100): ");
        VehicleType vehicleType = readVehicleType();
        System.out.print("Enter plate number: ");
        String plate = scanner.nextLine().trim();
        Driver driver = driverService.registerDriver(name, location, vehicleType, plate);
        System.out.println("Driver registered successfully: " + driver);
    }

    private static void requestRide() throws UserNotFoundException, NoDriverAvailableException {
        System.out.print("Enter rider ID: ");
        String riderId = scanner.nextLine().trim();
        Rider rider = riderService.getRider(riderId);

        int destination = readInt("Enter destination location (0-100): ");
        VehicleType vehicleType = readVehicleType();

        Ride ride = rideService.requestRide(rider, destination, vehicleType);
        System.out.println("Ride matched successfully!");
        System.out.println(ride);
        System.out.println("Assigned driver: " + ride.getDriver().getName()
                + " | ETA: " + ride.getEtaMinutes() + " mins"
                + " | Fare: " + ride.getFare());
    }

    private static void startRide() throws InvalidRideException, InvalidRideStateException {
        System.out.print("Enter ride ID: ");
        String rideId = scanner.nextLine().trim();
        Ride ride = rideService.startRide(rideId);
        System.out.println("Ride started: " + ride);
    }

    private static void endRide() throws InvalidRideException, InvalidRideStateException {
        System.out.print("Enter ride ID: ");
        String rideId = scanner.nextLine().trim();
        Ride ride = rideService.endRide(rideId);
        System.out.println("Ride completed: " + ride);
        System.out.println("Final fare charged: " + ride.getFare());
    }

    private static void cancelRide() throws InvalidRideException, InvalidRideStateException {
        System.out.print("Enter ride ID: ");
        String rideId = scanner.nextLine().trim();
        System.out.print("Who is cancelling? (rider/driver): ");
        String who = scanner.nextLine().trim().toLowerCase();
        boolean byDriver = who.equals("driver");
        Ride ride = rideService.cancelRide(rideId, byDriver);
        System.out.println("Ride cancelled: " + ride);
        if (ride.getFare() > 0) {
            System.out.println("Cancellation penalty applied: " + ride.getFare());
        }
    }

    private static void rateDriver() throws InvalidRideException, InvalidRideStateException {
        System.out.print("Enter ride ID: ");
        String rideId = scanner.nextLine().trim();
        double rating = readDouble("Enter rating for driver (1-5): ");
        rideService.rateDriver(rideId, rating);
        System.out.println("Thanks for rating your driver!");
    }

    private static void viewRideHistory() throws UserNotFoundException {
        System.out.print("Enter rider ID: ");
        String riderId = scanner.nextLine().trim();
        Rider rider = riderService.getRider(riderId);
        if (rider.getRideHistory().isEmpty()) {
            System.out.println("No completed rides yet for this rider.");
            return;
        }
        System.out.println("Ride history for " + rider.getName() + ":");
        for (Ride ride : rider.getRideHistory()) {
            System.out.println("  " + ride);
        }
    }

    private static void viewAllDrivers() {
        if (driverService.getAllDrivers().isEmpty()) {
            System.out.println("No drivers registered yet.");
            return;
        }
        for (Driver driver : driverService.getAllDrivers()) {
            System.out.println("  " + driver);
        }
    }

    private static void viewAllRides() {
        if (rideService.getAllRides().isEmpty()) {
            System.out.println("No rides yet.");
            return;
        }
        for (Ride ride : rideService.getAllRides().values()) {
            System.out.println("  " + ride);
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static VehicleType readVehicleType() {
        while (true) {
            System.out.print("Enter vehicle type (MINI/SEDAN/SUV): ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return VehicleType.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid vehicle type. Choose MINI, SEDAN, or SUV.");
            }
        }
    }
}
