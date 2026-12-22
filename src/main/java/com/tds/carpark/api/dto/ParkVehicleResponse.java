package com.tds.carpark.api.dto;

import java.time.Instant;

public record ParkVehicleResponse(String vehicleReg, int spaceNumber, Instant timeIn) {
}
