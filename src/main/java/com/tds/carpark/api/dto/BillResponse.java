package com.tds.carpark.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record BillResponse(String billId, String vehicleReg, BigDecimal vehicleCharge, Instant timeIn,
                           Instant timeOut) {
}
