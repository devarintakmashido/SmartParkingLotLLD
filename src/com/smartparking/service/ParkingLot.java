package com.smartparking.service;

import com.smartparking.factory.FeeStrategyFactory;
import com.smartparking.model.*;
import com.smartparking.strategy.FeeStrategy;

import java.util.*;

public class ParkingLot {

    private final NavigableMap<Integer, ParkingFloor> floors = new TreeMap<>();
    private final Map<String, ParkingFloor> floorBySpotId = new HashMap<>();
    private final Map<String, Ticket> activeTickets = new HashMap<>();
    private final Map<String, String> activeTicketByPlate = new HashMap<>();
    private final NearestFloorAllocationStrategy allocationStrategy = new NearestFloorAllocationStrategy();

    public synchronized void addSpot(ParkingSpot spot) {
        if (spot == null) {
            throw new ParkingLotException("Parking spot is required.");
        }
        if (floorBySpotId.containsKey(spot.getId())) {
            throw new ParkingLotException("Spot id already exists: " + spot.getId());
        }
        ParkingFloor floor = floors.computeIfAbsent(spot.getFloorNumber(), ParkingFloor::new);
        floor.addSpot(spot);
        floorBySpotId.put(spot.getId(), floor);
    }

    public synchronized Ticket parkVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new ParkingLotException("Vehicle is required for parking.");
        }
        if (floors.isEmpty()) {
            throw new ParkingLotException("No parking spots configured yet.");
        }
        if (activeTicketByPlate.containsKey(vehicle.getLicensePlate())) {
            throw new ParkingLotException("Vehicle is already parked. Active ticket: " + activeTicketByPlate.get(vehicle.getLicensePlate()));
        }

        ParkingSpot spot = allocationStrategy
                .allocate(vehicle, floors.values())
                .orElseThrow(() -> new ParkingLotException("Parking full for vehicle type: " + vehicle.getType()));

        if (!spot.park(vehicle)) {
            throw new ParkingLotException("Spot became unavailable while parking. Please retry.");
        }

        Ticket ticket = new Ticket(vehicle, spot);
        activeTickets.put(ticket.getTicketId(), ticket);
        activeTicketByPlate.put(vehicle.getLicensePlate(), ticket.getTicketId());
        return ticket;
    }

    public synchronized double unparkVehicle(String ticketId) {
        if (ticketId == null || ticketId.isBlank()) {
            throw new ParkingLotException("Ticket ID cannot be blank.");
        }

        Ticket ticket = activeTickets.remove(ticketId);
        if (ticket == null) {
            throw new ParkingLotException("Invalid ticket. Please check the ticket ID.");
        }

        ticket.close();

        FeeStrategy strategy = FeeStrategyFactory.getStrategy(ticket.getVehicle().getType());
        double fee = strategy.calculate(ticket.getDurationMinutes());

        ParkingSpot spot = ticket.getSpot();
        spot.unpark();
        activeTicketByPlate.remove(ticket.getVehicle().getLicensePlate());

        ParkingFloor floor = floorBySpotId.get(spot.getId());
        if (floor == null) {
            throw new ParkingLotException("Parking floor not found for spot " + spot.getId());
        }
        floor.releaseSpot(spot);

        return fee;
    }

    public synchronized Map<Integer, Map<VehicleType, Integer>> getFreeSpotsByFloor() {
        Map<Integer, Map<VehicleType, Integer>> snapshot = new LinkedHashMap<>();
        for (ParkingFloor floor : floors.values()) {
            snapshot.put(floor.getFloorNumber(), floor.getFreeCountByType());
        }
        return Collections.unmodifiableMap(snapshot);
    }

    public synchronized Map<Integer, Map<VehicleType, Integer>> getOccupiedSpotsByFloor() {
        Map<Integer, Map<VehicleType, Integer>> snapshot = new LinkedHashMap<>();
        for (ParkingFloor floor : floors.values()) {
            snapshot.put(floor.getFloorNumber(), floor.getOccupiedCountByType());
        }
        return Collections.unmodifiableMap(snapshot);
    }
}
