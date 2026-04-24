package com.walkingbuddy.matching_service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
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
    private String status;
    private Long matchedUserId;
    private Long matchId;
    private String notes;
    private LocalDateTime createdAt;
}
