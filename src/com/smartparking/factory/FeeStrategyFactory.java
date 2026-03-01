package com.smartparking.factory;

import com.smartparking.model.VehicleType;
import com.smartparking.strategy.*;

public class FeeStrategyFactory {

    public static FeeStrategy getStrategy(VehicleType type) {
        return switch (type) {
            case CAR -> new CarFeeStrategy();
            case MOTORCYCLE -> new MotorcycleFeeStrategy();
            case BUS -> new BusFeeStrategy();
        };
    }
}
