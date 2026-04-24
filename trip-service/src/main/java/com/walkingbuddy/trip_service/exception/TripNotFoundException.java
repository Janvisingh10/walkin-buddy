package com.walkingbuddy.trip_service.exception;


public class TripNotFoundException extends RuntimeException {
    public TripNotFoundException(Long tripId) {
        super("Trip not found with id: " + tripId);
    }
}