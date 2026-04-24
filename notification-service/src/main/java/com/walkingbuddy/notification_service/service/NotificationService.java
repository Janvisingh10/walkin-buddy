package com.walkingbuddy.notification_service.service;

import com.walkingbuddy.notification_service.dto.NotificationEvent;
import com.walkingbuddy.notification_service.dto.NotificationResponse;
import com.walkingbuddy.notification_service.entity.Notification;
import com.walkingbuddy.notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public void processNotificationEvent(NotificationEvent event) {

        Notification notificationForUser = Notification.builder()
                .userId(event.getUserId())
                .eventType(event.getEventType().name())
                .message(event.getMessage())
                .matchId(event.getMatchId())
                .tripId(event.getTripId())
                .relatedUserId(event.getMatchedUserId())
                .isRead(false)
                .build();

        notificationRepository.save(notificationForUser);
        log.info("Saved notification for userId: {} — type: {}",
                event.getUserId(), event.getEventType());

        if (event.getMatchedUserId() != null &&
                (event.getEventType() == NotificationEvent.EventType.MATCH_FOUND ||
                        event.getEventType() == NotificationEvent.EventType.MATCH_ACCEPTED ||
                        event.getEventType() == NotificationEvent.EventType.MATCH_REJECTED)) {

            String mirrorMessage = buildMirrorMessage(event);

            Notification notificationForMatchedUser = Notification.builder()
                    .userId(event.getMatchedUserId())
                    .eventType(event.getEventType().name())
                    .message(mirrorMessage)
                    .matchId(event.getMatchId())
                    .tripId(event.getMatchedTripId())
                    .relatedUserId(event.getUserId())
                    .isRead(false)
                    .build();

            notificationRepository.save(notificationForMatchedUser);
            log.info("Saved mirror notification for matchedUserId: {}",
                    event.getMatchedUserId());
        }
    }

    private String buildMirrorMessage(NotificationEvent event) {
        return switch (event.getEventType()) {
            case MATCH_FOUND ->
                    "Someone is planning to walk to the same destination at a similar time! " +
                            "Check your matches.";
            case MATCH_ACCEPTED ->
                    "Your walking buddy accepted the match! You're all set to walk together.";
            case MATCH_REJECTED ->
                    "Your match was declined. Keep looking — more buddies may be available!";
            default -> event.getMessage();
        };
    }


    public List<NotificationResponse> getNotificationsForUser(Long userId) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationResponse::from)
                .collect(Collectors.toList());
    }

    public List<NotificationResponse> getUnreadNotifications(Long userId) {
        return notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationResponse::from)
                .collect(Collectors.toList());
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        int updated = notificationRepository.markAllAsRead(userId);
        log.info("Marked {} notifications as read for userId: {}", updated, userId);
    }

    @Transactional
    public NotificationResponse markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new RuntimeException(
                        "Notification not found: " + notificationId));

        if (!notification.getUserId().equals(userId)) {
            throw new IllegalStateException("This notification does not belong to you");
        }

        notification.setIsRead(true);
        notification.setReadAt(LocalDateTime.now());

        return NotificationResponse.from(notificationRepository.save(notification));
    }
}
