package com.smartparking.console;

import com.smartparking.service.ParkingLotConcurrencyRunner;
import com.smartparking.service.ParkingLot;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        ParkingLot parkingLot = new ParkingLot();
        ParkingLotConcurrencyRunner concurrencyRunner = new ParkingLotConcurrencyRunner();
        Scanner scanner = new Scanner(System.in);
        ParkingConsoleActions actions = new ParkingConsoleActions(parkingLot, concurrencyRunner, scanner);

        System.out.println("=== Smart Parking Lot Console ===");
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt(scanner, "Choose an option: ");

            try {
                if (choice == 0) {
                    running = false;
                } else {
                    actions.execute(choice);
                }
            } catch (RuntimeException | InterruptedException e) {
                System.out.println("Operation failed: " + e.getMessage());
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    running = false;
                }
            }

            System.out.println();
        }

        System.out.println("Exiting Smart Parking Lot Console.");
    }

    private void printMenu() {
        System.out.println("1. Add Parking Spot");
        System.out.println("2. Park Vehicle");
        System.out.println("3. Unpark Vehicle");
        System.out.println("4. Show Availability");
        System.out.println("5. Run Concurrent Check-In/Check-Out Demo");
        System.out.println("0. Exit");
    }

    private int readInt(Scanner scanner, String prompt) {
        while (true) {
            String raw = readString(scanner, prompt);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readString(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
