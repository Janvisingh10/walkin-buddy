package com.walkingbuddy.matching_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {

    public enum EventType {
        MATCH_FOUND,
        MATCH_ACCEPTED,
        MATCH_REJECTED,
        TRIP_STARTING_SOON,
        TRIP_COMPLETED
    }

    private EventType eventType;
    private Long userId;
    private Long matchedUserId;
    private Long matchId;
    private Long tripId;
    private Long matchedTripId;
    private String message;
    private LocalDateTime timestamp;
}
