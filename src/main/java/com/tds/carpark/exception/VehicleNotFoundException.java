package com.tds.carpark.exception;

public class VehicleNotFoundException extends RuntimeException {

    public VehicleNotFoundException(final String vehicleReg) {
        super("Vehicle " + vehicleReg + " is not parked here");
    }
}
