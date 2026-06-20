package com.rideshare.services;

import com.rideshare.exceptions.UserNotFoundException;
import com.rideshare.models.Rider;
import com.rideshare.utils.IdGenerator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RiderService {

    private final Map<String, Rider> riders = new LinkedHashMap<>();

    public Rider registerRider(String name, int location) {
        String riderId = IdGenerator.nextRiderId();
        Rider rider = new Rider(riderId, name, location);
        riders.put(riderId, rider);
        return rider;
    }

    public Rider getRider(String riderId) throws UserNotFoundException {
        Rider rider = riders.get(riderId);
        if (rider == null) {
            throw new UserNotFoundException("Rider not found with ID: " + riderId);
        }
        return rider;
    }

    public List<Rider> getAllRiders() {
        return new ArrayList<>(riders.values());
    }

    public int totalRiderCount() {
        return riders.size();
    }
}
