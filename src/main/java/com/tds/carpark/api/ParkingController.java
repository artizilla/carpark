package com.tds.carpark.api;

import com.tds.carpark.api.dto.*;
import com.tds.carpark.service.ParkingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(final ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @GetMapping
    public ParkingStatusResponse status() {
        final var occupancy = parkingService.occupancy();
        return new ParkingStatusResponse(occupancy.availableSpaces(), occupancy.occupiedSpaces());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParkVehicleResponse park(@Valid @RequestBody final ParkVehicleRequest request) {
        final var parkedVehicle = parkingService.park(request.vehicleReg(), request.vehicleType());
        return new ParkVehicleResponse(parkedVehicle.vehicleReg(), parkedVehicle.spaceNumber(),
            parkedVehicle.timeIn());
    }

    @PostMapping("/bill")
    public BillResponse bill(@Valid @RequestBody final BillRequest request) {
        final var bill = parkingService.bill(request.vehicleReg());
        return new BillResponse(bill.billId(), bill.vehicleReg(), bill.vehicleCharge(), bill.timeIn(),
            bill.timeOut());
    }
}
