package com.tds.carpark.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;

import com.tds.carpark.domain.VehicleType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChargeCalculatorTest {

    private static final Instant TIME_IN = Instant.parse("2026-01-01T10:00:00Z");

    private final ChargeCalculator chargeCalculator = new ChargeCalculator();

    @ParameterizedTest(name = "{0} parked for {1}s is charged {2}")
    @CsvSource({
        "SMALL,  0,    0.00",
        "SMALL,  1,    0.10",
        "SMALL,  60,   0.10",
        "SMALL,  61,   0.20",
        "SMALL,  240,  0.40",
        "SMALL,  241,  1.50",
        "SMALL,  300,  1.50",
        "SMALL,  540,  1.90",
        "SMALL,  600,  3.00",
        "MEDIUM, 60,   0.20",
        "MEDIUM, 300,  2.00",
        "MEDIUM, 720,  4.40",
        "LARGE,  60,   0.40",
        "LARGE,  300,  3.00",
        "LARGE,  3600, 36.00"
    })
    void chargesEachStartedMinuteAndOnePoundPerCompletedFiveMinutes(
            final VehicleType vehicleType, final long parkedSeconds, final BigDecimal expectedCharge) {
        final var timeOut = TIME_IN.plusSeconds(parkedSeconds);

        final var actual = chargeCalculator.calculate(vehicleType, TIME_IN, timeOut);

        assertThat(actual).isEqualTo(expectedCharge);
    }

    @Test
    void chargesNothingWhenTimeOutIsBeforeTimeIn() {
        final var timeOut = TIME_IN.minusSeconds(30);

        final var actual = chargeCalculator.calculate(VehicleType.LARGE, TIME_IN, timeOut);

        assertThat(actual).isEqualTo(new BigDecimal("0.00"));
    }
}
