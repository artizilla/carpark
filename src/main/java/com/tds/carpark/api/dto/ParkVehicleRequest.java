package com.tds.carpark.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ParkVehicleRequest(
    @NotBlank @Size(max = 20) String vehicleReg,
    @NotNull Integer vehicleType) {
}
