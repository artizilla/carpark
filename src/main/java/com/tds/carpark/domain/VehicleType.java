package com.tds.carpark.domain;

import com.tds.carpark.exception.InvalidVehicleTypeException;

import java.math.BigDecimal;
import java.util.Arrays;

public enum VehicleType {

    SMALL(1, "0.10"),
    MEDIUM(2, "0.20"),
    LARGE(3, "0.40");

    private final int code;
    private final BigDecimal ratePerMinute;

    VehicleType(final int code, final String ratePerMinute) {
        this.code = code;
        this.ratePerMinute = new BigDecimal(ratePerMinute);
    }

    public static VehicleType fromCode(final int code) {
        return Arrays.stream(values())
            .filter(vehicleType -> vehicleType.code == code)
            .findFirst()
            .orElseThrow(() -> new InvalidVehicleTypeException(code));
    }

    public BigDecimal ratePerMinute() {
        return ratePerMinute;
    }
}
