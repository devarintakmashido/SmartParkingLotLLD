package com.smartparking.service;

import com.smartparking.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ParkingLotConcurrencyRunner {

    public void runConcurrentCheckInOut(ParkingLot lot) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            final int idx = i;
            tasks.add(() -> {
                Vehicle vehicle = switch (idx % 3) {
                    case 0 -> new Motorcycle("M-" + idx);
                    case 1 -> new Car("C-" + idx);
                    default -> new Bus("B-" + idx);
                };

                try {
                    Ticket ticket = lot.parkVehicle(vehicle);
                    Thread.sleep(20);
                    lot.unparkVehicle(ticket.getTicketId());
                } catch (RuntimeException ignored) {
                    // No compatible spot available at this exact moment.
                }
                return null;
            });
        }

        try {
            pool.invokeAll(tasks);
        } finally {
            pool.shutdown();
            pool.awaitTermination(2, TimeUnit.SECONDS);
        }
    }
}
