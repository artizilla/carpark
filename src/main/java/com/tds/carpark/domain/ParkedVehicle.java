package com.tds.carpark.domain;

import java.time.Instant;

public record ParkedVehicle(
    String vehicleReg,
    VehicleType vehicleType,
    int spaceNumber,
    Instant timeIn
) {
}
