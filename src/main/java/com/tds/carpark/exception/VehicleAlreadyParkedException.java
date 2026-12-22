package com.tds.carpark.exception;

public class VehicleAlreadyParkedException extends RuntimeException {

    public VehicleAlreadyParkedException(final String vehicleReg) {
        super("Vehicle " + vehicleReg + " is already parked");
    }
}
