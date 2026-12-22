package com.tds.carpark.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;

import com.tds.carpark.domain.VehicleType;
import org.springframework.stereotype.Component;

@Component
public class ChargeCalculator {

    private static final int SURCHARGE_INTERVAL_MINUTES = 5;
    private static final BigDecimal SURCHARGE_PER_INTERVAL = BigDecimal.ONE;
    private static final int PENCE_SCALE = 2;

    public BigDecimal calculate(final VehicleType vehicleType, final Instant timeIn, final Instant timeOut) {
        final var chargeableMinutes = chargeableMinutes(timeIn, timeOut);
        final var minuteCharge = vehicleType.ratePerMinute()
            .multiply(BigDecimal.valueOf(chargeableMinutes));
        final var completedIntervals = chargeableMinutes / SURCHARGE_INTERVAL_MINUTES;
        final var surcharge = SURCHARGE_PER_INTERVAL.multiply(BigDecimal.valueOf(completedIntervals));
        return minuteCharge.add(surcharge).setScale(PENCE_SCALE, RoundingMode.HALF_UP);
    }

    private long chargeableMinutes(final Instant timeIn, final Instant timeOut) {
        final var parked = Duration.between(timeIn, timeOut);
        if (parked.isNegative()) {
            return 0;
        }
        final var completedMinutes = parked.toMinutes();
        final var hasPartialMinute = !parked.minusMinutes(completedMinutes).isZero();
        return hasPartialMinute ? completedMinutes + 1 : completedMinutes;
    }
}
