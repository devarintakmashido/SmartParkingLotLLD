package com.smartparking.model;

import java.util.concurrent.locks.ReentrantLock;

public class ParkingSpot {

    private final String id;
    private final int floorNumber;
    private final VehicleType supportedType;
    private Vehicle currentVehicle;
    private final ReentrantLock lock = new ReentrantLock();

    public ParkingSpot(String id, int floorNumber, VehicleType supportedType) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Spot id cannot be blank.");
        }
        if (floorNumber <= 0) {
            throw new IllegalArgumentException("Floor number must be positive.");
        }
        if (supportedType == null) {
            throw new IllegalArgumentException("Supported vehicle type is required.");
        }
        this.id = id;
        this.floorNumber = floorNumber;
        this.supportedType = supportedType;
    }

    public boolean park(Vehicle vehicle) {
        lock.lock();
        try {
            if (currentVehicle == null && vehicle.getType().canFitIn(supportedType)) {
                currentVehicle = vehicle;
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    public void unpark() {
        lock.lock();
        try {
            currentVehicle = null;
        } finally {
            lock.unlock();
        }
    }

    public boolean isAvailable() {
        return currentVehicle == null;
    }

    public String getId() {
        return id;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public VehicleType getSupportedType() {
        return supportedType;
    }
}
