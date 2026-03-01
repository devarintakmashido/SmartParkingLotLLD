package com.smartparking.strategy;

public interface FeeStrategy {
    double calculate(long durationMinutes);
}