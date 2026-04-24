package com.walkingbuddy.notification_service.dto;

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
        MATCH_FOUND,          // A compatible trip was found
        MATCH_ACCEPTED,       // The buddy accepted the match
        MATCH_REJECTED,       // The buddy rejected the match
        TRIP_STARTING_SOON,   // Reminder: your trip starts in 30 minutes
        TRIP_COMPLETED        // The trip was marked complete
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