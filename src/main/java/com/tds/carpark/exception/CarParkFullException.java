package com.tds.carpark.exception;

public class CarParkFullException extends RuntimeException {

    public CarParkFullException() {
        super("The car park is full");
    }
}
