package com.smartparking.model;

import java.util.*;

public class ParkingFloor {

    private final int floorNumber;
    private final Map<VehicleType, Deque<ParkingSpot>> availableSpots = new EnumMap<>(VehicleType.class);
    private final Map<VehicleType, Integer> totalSpots = new EnumMap<>(VehicleType.class);

    public ParkingFloor(int floorNumber) {
        this.floorNumber = floorNumber;
        for (VehicleType type : VehicleType.values()) {
            availableSpots.put(type, new ArrayDeque<>());
            totalSpots.put(type, 0);
        }
    }

    public void addSpot(ParkingSpot spot) {
        availableSpots.get(spot.getSupportedType()).offerLast(spot);
        totalSpots.compute(spot.getSupportedType(), (type, count) -> count + 1);
    }

    public Optional<ParkingSpot> allocateSpot(Vehicle vehicle) {
        for (VehicleType spotType : vehicle.getType().preferredSpotOrder()) {
            ParkingSpot spot = availableSpots.get(spotType).pollFirst();
            if (spot != null) {
                return Optional.of(spot);
            }
        }
        return Optional.empty();
    }

    public void releaseSpot(ParkingSpot spot) {
        availableSpots.get(spot.getSupportedType()).offerLast(spot);
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public Map<VehicleType, Integer> getFreeCountByType() {
        Map<VehicleType, Integer> snapshot = new EnumMap<>(VehicleType.class);
        for (VehicleType type : VehicleType.values()) {
            snapshot.put(type, availableSpots.get(type).size());
        }
        return Collections.unmodifiableMap(snapshot);
    }

    public Map<VehicleType, Integer> getOccupiedCountByType() {
        Map<VehicleType, Integer> snapshot = new EnumMap<>(VehicleType.class);
        for (VehicleType type : VehicleType.values()) {
            int free = availableSpots.get(type).size();
            int total = totalSpots.get(type);
            snapshot.put(type, total - free);
        }
        return Collections.unmodifiableMap(snapshot);
    }
}
