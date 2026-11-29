package com.velora.exception;

public class BikeDeletionConflictException extends RuntimeException {

    public BikeDeletionConflictException(Long bikeId) {
        super("Bike " + bikeId + " has bookings and cannot be deleted; set it to MAINTENANCE instead");
    }
}
