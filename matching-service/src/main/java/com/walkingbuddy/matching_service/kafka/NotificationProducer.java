package com.walkingbuddy.matching_service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.walkingbuddy.matching_service.dto.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class NotificationProducer {

    private static final String NOTIFICATION_TOPIC = "walking-buddy-notifications";
    private static final String TRIP_UPDATE_TOPIC  = "walking-buddy-trip-updates";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper;

    public NotificationProducer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public void publishMatchFoundEvent(Long userId, Long matchedUserId,
                                       Long matchId, Long tripId, Long matchedTripId) {

        NotificationEvent event = NotificationEvent.builder()
                .eventType(NotificationEvent.EventType.MATCH_FOUND)
                .userId(userId)
                .matchedUserId(matchedUserId)
                .matchId(matchId)
                .tripId(tripId)
                .matchedTripId(matchedTripId)
                .message("Great news! A walking buddy has been found for your trip. " +
                        "Check your matches to connect!")
                .timestamp(LocalDateTime.now())
                .build();

        publishEvent(NOTIFICATION_TOPIC, String.valueOf(userId), event);
    }

    public void publishMatchResponseEvent(Long userId, Long matchedUserId,
                                          Long matchId, boolean accepted) {

        NotificationEvent.EventType type = accepted
                ? NotificationEvent.EventType.MATCH_ACCEPTED
                : NotificationEvent.EventType.MATCH_REJECTED;

        String message = accepted
                ? "Your walking buddy confirmed the match! You're set to walk together."
                : "Your match request was declined. You can search for another buddy.";

        NotificationEvent event = NotificationEvent.builder()
                .eventType(type)
                .userId(userId)
                .matchedUserId(matchedUserId)
                .matchId(matchId)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

        publishEvent(NOTIFICATION_TOPIC, String.valueOf(userId), event);
    }

    public void publishTripUpdateEvent(Long userId, Long tripId,
                                       NotificationEvent.EventType eventType,
                                       String message) {

        NotificationEvent event = NotificationEvent.builder()
                .eventType(eventType)
                .userId(userId)
                .tripId(tripId)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

        publishEvent(TRIP_UPDATE_TOPIC, String.valueOf(userId), event);
    }

    private void publishEvent(String topic, String key, NotificationEvent event) {
        try {
            String messageJson = objectMapper.writeValueAsString(event);

            log.info("Publishing {} event to topic: {} for userId: {}",
                    event.getEventType(), topic, event.getUserId());

            CompletableFuture<SendResult<String, String>> future =
                    kafkaTemplate.send(topic, key, messageJson);

            future.whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("Failed to publish {} event for userId: {}. Error: {}",
                            event.getEventType(), event.getUserId(),
                            throwable.getMessage());
                } else {
                    log.info("Successfully published {} event. " +
                                    "Topic: {}, Partition: {}, Offset: {}",
                            event.getEventType(),
                            result.getRecordMetadata().topic(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });

        } catch (JsonProcessingException e) {
            log.error("Failed to serialize NotificationEvent to JSON: {}", e.getMessage());
        }
    }
}
