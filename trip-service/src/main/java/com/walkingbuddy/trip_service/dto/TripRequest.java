package com.walkingbuddy.trip_service.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TripRequest {

    @NotBlank(message = "Source name is required")
    private String sourceName;

    @NotNull(message = "Source latitude is required")
    private Double sourceLatitude;

    @NotNull(message = "Source longitude is required")
    private Double sourceLongitude;

    @NotBlank(message = "Destination name is required")
    private String destinationName;

    @NotNull(message = "Destination latitude is required")
    private Double destinationLatitude;

    @NotNull(message = "Destination longitude is required")
    private Double destinationLongitude;

    @NotNull(message = "Start time is required")
   // @Future(message = "Start time must be in the future")  // right now its not working for matching service
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String notes;
}