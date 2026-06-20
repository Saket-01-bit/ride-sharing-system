package com.rideshare.models;

import com.rideshare.enums.VehicleType;

public class Vehicle {
    private final String vehicleId;
    private final VehicleType type;
    private final String plateNumber;

    public Vehicle(String vehicleId, VehicleType type, String plateNumber) {
        this.vehicleId = vehicleId;
        this.type = type;
        this.plateNumber = plateNumber;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public VehicleType getType() {
        return type;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    @Override
    public String toString() {
        return type + " (" + plateNumber + ")";
    }
}
