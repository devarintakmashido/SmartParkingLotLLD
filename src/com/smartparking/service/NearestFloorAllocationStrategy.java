package com.smartparking.service;

import com.smartparking.model.ParkingFloor;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.Vehicle;

import java.util.Collection;
import java.util.Optional;

public class NearestFloorAllocationStrategy {

    public Optional<ParkingSpot> allocate(Vehicle vehicle, Collection<ParkingFloor> floors) {
        for (ParkingFloor floor : floors) {
            Optional<ParkingSpot> spot = floor.allocateSpot(vehicle);
            if (spot.isPresent()) {
                return spot;
            }
        }
        return Optional.empty();
    }
}
