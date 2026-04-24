package com.walkingbuddy.notification_service.dto;

import com.walkingbuddy.notification_service.entity.Notification;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {

    private Long id;
    private Long userId;
    private String eventType;
    private String message;
    private Long matchId;
    private Long tripId;
    private Long relatedUserId;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;

    public static NotificationResponse from(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .eventType(notification.getEventType())
                .message(notification.getMessage())
                .matchId(notification.getMatchId())
                .tripId(notification.getTripId())
                .relatedUserId(notification.getRelatedUserId())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .build();
    }
}
