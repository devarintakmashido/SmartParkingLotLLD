package com.smartparking.strategy;

public class BusFeeStrategy implements FeeStrategy {

    private static final double HOURLY_RATE = 30.0;

    @Override
    public double calculate(long durationMinutes) {
        long billableHours = Math.max(1, (durationMinutes + 59) / 60);
        return billableHours * HOURLY_RATE;
    }
}
