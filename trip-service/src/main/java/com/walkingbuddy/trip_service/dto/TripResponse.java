package com.walkingbuddy.trip_service.dto;


import com.walkingbuddy.trip_service.entity.Trip;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TripResponse {

    private Long id;
    private Long userId;

    private String sourceName;
    private Double sourceLatitude;
    private Double sourceLongitude;

    private String destinationName;
    private Double destinationLatitude;
    private Double destinationLongitude;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private Trip.TripStatus status;

    private Long matchedUserId;
    private Long matchId;

    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TripResponse from(Trip trip) {
        return TripResponse.builder()
                .id(trip.getId())
                .userId(trip.getUserId())
                .sourceName(trip.getSourceName())
                .sourceLatitude(trip.getSourceLatitude())
                .sourceLongitude(trip.getSourceLongitude())
                .destinationName(trip.getDestinationName())
                .destinationLatitude(trip.getDestinationLatitude())
                .destinationLongitude(trip.getDestinationLongitude())
                .startTime(trip.getStartTime())
                .endTime(trip.getEndTime())
                .status(trip.getStatus())
                .matchedUserId(trip.getMatchedUserId())
                .matchId(trip.getMatchId())
                .notes(trip.getNotes())
                .createdAt(trip.getCreatedAt())
                .updatedAt(trip.getUpdatedAt())
                .build();
    }
}