package com.tds.carpark.exception;

public class InvalidVehicleTypeException extends RuntimeException {

    public InvalidVehicleTypeException(final int code) {
        super("vehicleType must be 1 (small), 2 (medium) or 3 (large) but was " + code);
    }
}
