package com.rideshare.services;

import com.rideshare.enums.VehicleType;
import com.rideshare.exceptions.UserNotFoundException;
import com.rideshare.models.Driver;
import com.rideshare.models.Vehicle;
import com.rideshare.utils.IdGenerator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DriverService {

    private final Map<String, Driver> drivers = new LinkedHashMap<>();

    public Driver registerDriver(String name, int location, VehicleType vehicleType, String plateNumber) {
        String driverId = IdGenerator.nextDriverId();
        Vehicle vehicle = new Vehicle(IdGenerator.nextVehicleId(), vehicleType, plateNumber);
        Driver driver = new Driver(driverId, name, location, vehicle);
        drivers.put(driverId, driver);
        return driver;
    }

    public Driver getDriver(String driverId) throws UserNotFoundException {
        Driver driver = drivers.get(driverId);
        if (driver == null) {
            throw new UserNotFoundException("Driver not found with ID: " + driverId);
        }
        return driver;
    }

    public void updateAvailability(String driverId, boolean available) throws UserNotFoundException {
        getDriver(driverId).setAvailable(available);
    }

    public List<Driver> getAvailableDrivers() {
        List<Driver> available = new ArrayList<>();
        for (Driver d : drivers.values()) {
            if (d.isAvailable()) {
                available.add(d);
            }
        }
        return available;
    }

    public List<Driver> getAllDrivers() {
        return new ArrayList<>(drivers.values());
    }

    public int totalDriverCount() {
        return drivers.size();
    }

    public int availableDriverCount() {
        return getAvailableDrivers().size();
    }
}
