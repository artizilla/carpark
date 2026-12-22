package com.tds.carpark.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.HashSet;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import com.tds.carpark.exception.CarParkFullException;
import com.tds.carpark.domain.Occupancy;
import com.tds.carpark.domain.ParkedVehicle;
import com.tds.carpark.exception.VehicleAlreadyParkedException;
import com.tds.carpark.exception.VehicleNotFoundException;
import com.tds.carpark.domain.VehicleType;
import org.junit.jupiter.api.Test;

class CarParkTest {

    private static final Instant TIME_IN = Instant.parse("2026-01-01T10:00:00Z");

    @Test
    void allocatesSpacesInAscendingOrder() {
        final var carPark = new CarPark(3);

        final var first = carPark.park("AA11AAA", VehicleType.SMALL, TIME_IN);
        final var second = carPark.park("BB22BBB", VehicleType.MEDIUM, TIME_IN);

        assertThat(first.spaceNumber()).isEqualTo(1);
        assertThat(second.spaceNumber()).isEqualTo(2);
    }

    @Test
    void reusesTheLowestFreedSpaceFirst() {
        final var carPark = new CarPark(3);
        carPark.park("AA11AAA", VehicleType.SMALL, TIME_IN);
        carPark.park("BB22BBB", VehicleType.SMALL, TIME_IN);
        carPark.park("CC33CCC", VehicleType.SMALL, TIME_IN);
        carPark.release("BB22BBB");
        carPark.release("AA11AAA");

        final var actual = carPark.park("DD44DDD", VehicleType.LARGE, TIME_IN);

        assertThat(actual.spaceNumber()).isEqualTo(1);
    }

    @Test
    void reportsOccupancy() {
        final var carPark = new CarPark(3);
        carPark.park("AA11AAA", VehicleType.SMALL, TIME_IN);

        final var actual = carPark.occupancy();

        assertThat(actual).isEqualTo(new Occupancy(2, 1));
    }

    @Test
    void releaseReturnsTheParkedVehicleAndFreesItsSpace() {
        final var carPark = new CarPark(1);
        final var parked = carPark.park("AA11AAA", VehicleType.MEDIUM, TIME_IN);

        final var actual = carPark.release("AA11AAA");

        assertThat(actual).isEqualTo(parked);
        assertThat(carPark.occupancy()).isEqualTo(new Occupancy(1, 0));
    }

    @Test
    void rejectsParkingWhenFull() {
        final var carPark = new CarPark(1);
        carPark.park("AA11AAA", VehicleType.SMALL, TIME_IN);

        assertThatThrownBy(() -> carPark.park("BB22BBB", VehicleType.SMALL, TIME_IN))
            .isInstanceOf(CarParkFullException.class);
    }

    @Test
    void rejectsAVehicleThatIsAlreadyParkedWithoutTakingAnotherSpace() {
        final var carPark = new CarPark(2);
        carPark.park("AA11AAA", VehicleType.SMALL, TIME_IN);

        assertThatThrownBy(() -> carPark.park("AA11AAA", VehicleType.SMALL, TIME_IN))
            .isInstanceOf(VehicleAlreadyParkedException.class);
        assertThat(carPark.occupancy()).isEqualTo(new Occupancy(1, 1));
    }

    @Test
    void rejectsReleasingAnUnknownVehicle() {
        final var carPark = new CarPark(1);

        assertThatThrownBy(() -> carPark.release("ZZ99ZZZ"))
            .isInstanceOf(VehicleNotFoundException.class);
    }

    @Test
    void rejectsACapacityBelowOne() {
        assertThatThrownBy(() -> new CarPark(0))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void neverAllocatesTheSameSpaceTwiceUnderConcurrentParking() throws Exception {
        final var capacity = 200;
        final var carPark = new CarPark(capacity);
        final var parkingTasks = IntStream.rangeClosed(1, capacity)
            .mapToObj(vehicleNumber -> parkingTask(carPark, vehicleNumber))
            .toList();

        try (var executor = Executors.newFixedThreadPool(16)) {
            final var futures = executor.invokeAll(parkingTasks);
            final var spaceNumbers = new HashSet<Integer>();
            for (final var future : futures) {
                spaceNumbers.add(future.get().spaceNumber());
            }

            assertThat(spaceNumbers).hasSize(capacity);
        }
        assertThat(carPark.occupancy()).isEqualTo(new Occupancy(0, capacity));
    }

    private Callable<ParkedVehicle> parkingTask(final CarPark carPark, final int vehicleNumber) {
        return () -> carPark.park("REG" + vehicleNumber, VehicleType.SMALL, TIME_IN);
    }
}
