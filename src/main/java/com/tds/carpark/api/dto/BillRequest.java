package com.tds.carpark.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BillRequest(@NotBlank @Size(max = 20) String vehicleReg) {
}
