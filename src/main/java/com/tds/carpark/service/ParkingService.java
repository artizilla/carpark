package com.tds.carpark.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import com.tds.carpark.domain.Bill;
import com.tds.carpark.domain.Occupancy;
import com.tds.carpark.domain.ParkedVehicle;
import com.tds.carpark.domain.VehicleType;
import org.springframework.stereotype.Service;

@Service
public class ParkingService {

    private final CarPark carPark;
    private final ChargeCalculator chargeCalculator;
    private final Clock clock;

    public ParkingService(final CarPark carPark, final ChargeCalculator chargeCalculator, final Clock clock) {
        this.carPark = carPark;
        this.chargeCalculator = chargeCalculator;
        this.clock = clock;
    }

    public Occupancy occupancy() {
        return carPark.occupancy();
    }

    public ParkedVehicle park(final String vehicleReg, final int vehicleTypeCode) {
        final var vehicleType = VehicleType.fromCode(vehicleTypeCode);
        final var normalisedReg = normalise(vehicleReg);
        return carPark.park(normalisedReg, vehicleType, Instant.now(clock));
    }

    public Bill bill(final String vehicleReg) {
        final var normalisedReg = normalise(vehicleReg);
        final var parkedVehicle = carPark.release(normalisedReg);
        final var timeOut = Instant.now(clock);
        final var charge = chargeCalculator.calculate(parkedVehicle.vehicleType(), parkedVehicle.timeIn(), timeOut);
        final var billId = UUID.randomUUID().toString();
        return new Bill(billId, parkedVehicle.vehicleReg(), charge, parkedVehicle.timeIn(), timeOut);
    }

    private String normalise(final String vehicleReg) {
        return vehicleReg.replaceAll("\\s+", "")
            .toUpperCase(Locale.ROOT);
    }
}
