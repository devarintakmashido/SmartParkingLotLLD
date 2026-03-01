package com.smartparking.model;

import java.util.List;

public enum VehicleType {
    MOTORCYCLE(1),
    CAR(2),
    BUS(3);

    private final int sizeRank;

    VehicleType(int sizeRank) {
        this.sizeRank = sizeRank;
    }

    public boolean canFitIn(VehicleType spotType) {
        return sizeRank <= spotType.sizeRank;
    }

    public List<VehicleType> preferredSpotOrder() {
        return switch (this) {
            case MOTORCYCLE -> List.of(MOTORCYCLE, CAR, BUS);
            case CAR -> List.of(CAR, BUS);
            case BUS -> List.of(BUS);
        };
    }
}
