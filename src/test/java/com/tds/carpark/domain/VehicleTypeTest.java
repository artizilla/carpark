package com.tds.carpark.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tds.carpark.exception.InvalidVehicleTypeException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class VehicleTypeTest {

    @ParameterizedTest
    @CsvSource({"1, SMALL", "2, MEDIUM", "3, LARGE"})
    void resolvesKnownCodes(final int code, final VehicleType expected) {
        final var actual = VehicleType.fromCode(code);

        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 4})
    void rejectsUnknownCodes(final int code) {
        assertThatThrownBy(() -> VehicleType.fromCode(code))
            .isInstanceOf(InvalidVehicleTypeException.class)
            .hasMessageContaining(String.valueOf(code));
    }
}
