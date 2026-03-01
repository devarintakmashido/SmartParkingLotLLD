package com.smartparking.console;

import com.smartparking.model.*;
import com.smartparking.service.ParkingLot;
import com.smartparking.service.ParkingLotConcurrencyRunner;

import java.util.Map;
import java.util.Scanner;

public class ParkingConsoleActions {

    private final ParkingLot parkingLot;
    private final ParkingLotConcurrencyRunner concurrencyRunner;
    private final Scanner scanner;

    public ParkingConsoleActions(ParkingLot parkingLot, ParkingLotConcurrencyRunner concurrencyRunner, Scanner scanner) {
        this.parkingLot = parkingLot;
        this.concurrencyRunner = concurrencyRunner;
        this.scanner = scanner;
    }

    public void execute(int choice) throws InterruptedException {
        switch (choice) {
            case 1 -> addParkingSpot();
            case 2 -> parkVehicle();
            case 3 -> unparkVehicle();
            case 4 -> showAvailability();
            case 5 -> runConcurrencyDemo();
            default -> System.out.println("Invalid option. Try again.");
        }
    }

    private void addParkingSpot() {
        String spotId = readRequiredString("Spot ID: ");
        int floor = readInt("Floor Number: ");
        VehicleType spotType = readVehicleType("Spot Type (MOTORCYCLE/CAR/BUS): ");

        parkingLot.addSpot(new ParkingSpot(spotId, floor, spotType));
        System.out.println("Added spot " + spotId + " on floor " + floor + " for " + spotType);
    }

    private void parkVehicle() {
        VehicleType type = readVehicleType("Vehicle Type (MOTORCYCLE/CAR/BUS): ");
        String plate = readRequiredString("License Plate: ");
        Vehicle vehicle = createVehicle(type, plate);

        Ticket ticket = parkingLot.parkVehicle(vehicle);
        System.out.println("Parked at spot: " + ticket.getSpot().getId());
        System.out.println("Ticket ID: " + ticket.getTicketId());
        System.out.println("Entry Time: " + ticket.getEntryTime());
    }

    private void unparkVehicle() {
        String ticketId = readRequiredString("Ticket ID: ");
        double fee = parkingLot.unparkVehicle(ticketId);
        System.out.println("Vehicle exited successfully.");
        System.out.printf("Total Fee: %.2f%n", fee);
    }

    private void showAvailability() {
        Map<Integer, Map<VehicleType, Integer>> free = parkingLot.getFreeSpotsByFloor();
        Map<Integer, Map<VehicleType, Integer>> occupied = parkingLot.getOccupiedSpotsByFloor();

        if (free.isEmpty()) {
            System.out.println("No spots configured yet.");
            return;
        }

        System.out.println("Availability by floor:");
        for (Map.Entry<Integer, Map<VehicleType, Integer>> entry : free.entrySet()) {
            int floor = entry.getKey();
            System.out.println("Floor " + floor + " -> Free: " + entry.getValue() + ", Occupied: " + occupied.get(floor));
        }
    }

    private void runConcurrencyDemo() throws InterruptedException {
        concurrencyRunner.runConcurrentCheckInOut(parkingLot);
        System.out.println("Concurrent demo executed.");
        showAvailability();
    }

    private Vehicle createVehicle(VehicleType type, String plate) {
        return switch (type) {
            case MOTORCYCLE -> new Motorcycle(plate);
            case CAR -> new Car(plate);
            case BUS -> new Bus(plate);
        };
    }

    private int readInt(String prompt) {
        while (true) {
            String raw = readRequiredString(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value <= 0) {
                    System.out.println("Please enter a value greater than 0.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private VehicleType readVehicleType(String prompt) {
        while (true) {
            String raw = readRequiredString(prompt).trim().toUpperCase();
            try {
                return VehicleType.valueOf(raw);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid type. Use MOTORCYCLE, CAR, or BUS.");
            }
        }
    }

    private String readRequiredString(String prompt) {
        while (true) {
            String value = readString(prompt);
            if (!value.isBlank()) {
                return value;
            }
            System.out.println("Input cannot be blank.");
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
