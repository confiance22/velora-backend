package com.velora.exception;

public class BikeUnavailableException extends RuntimeException {

    public BikeUnavailableException(Long bikeId) {
        super("Bike " + bikeId + " is currently under maintenance and cannot be booked");
    }
}
