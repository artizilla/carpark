package com.tds.carpark.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.stream.IntStream;

import com.tds.carpark.exception.CarParkFullException;
import com.tds.carpark.domain.Occupancy;
import com.tds.carpark.domain.ParkedVehicle;
import com.tds.carpark.exception.VehicleAlreadyParkedException;
import com.tds.carpark.exception.VehicleNotFoundException;
import com.tds.carpark.domain.VehicleType;

public class CarPark {

    private final PriorityQueue<Integer> freeSpaces = new PriorityQueue<>();
    private final Map<String, ParkedVehicle> parkedVehicles = new HashMap<>();

    public CarPark(final int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1 but was " + capacity);
        }
        IntStream.rangeClosed(1, capacity)
            .forEach(freeSpaces::add);
    }

    public synchronized ParkedVehicle park(final String vehicleReg, final VehicleType vehicleType,
                                           final Instant timeIn) {
        if (parkedVehicles.containsKey(vehicleReg)) {
            throw new VehicleAlreadyParkedException(vehicleReg);
        }
        final var spaceNumber = freeSpaces.poll();
        if (spaceNumber == null) {
            throw new CarParkFullException();
        }
        final var parkedVehicle = new ParkedVehicle(vehicleReg, vehicleType, spaceNumber, timeIn);
        parkedVehicles.put(vehicleReg, parkedVehicle);
        return parkedVehicle;
    }

    public synchronized ParkedVehicle release(final String vehicleReg) {
        final var parkedVehicle = parkedVehicles.remove(vehicleReg);
        if (parkedVehicle == null) {
            throw new VehicleNotFoundException(vehicleReg);
        }
        freeSpaces.add(parkedVehicle.spaceNumber());
        return parkedVehicle;
    }

    public synchronized Occupancy occupancy() {
        return new Occupancy(freeSpaces.size(), parkedVehicles.size());
    }
}
