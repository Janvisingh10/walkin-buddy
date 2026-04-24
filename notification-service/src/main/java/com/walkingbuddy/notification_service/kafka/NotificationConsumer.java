package com.walkingbuddy.notification_service.kafka;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.walkingbuddy.notification_service.dto.NotificationEvent;
import com.walkingbuddy.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "walking-buddy-notifications",
            groupId = "notification-group"
    )
    public void consumeNotification(
            @Payload String messageJson,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received message from topic: {}, partition: {}, offset: {}",
                topic, partition, offset);
        log.debug("Message payload: {}", messageJson);

        try {
            NotificationEvent event = objectMapper.readValue(
                    messageJson, NotificationEvent.class
            );

            log.info("Processing {} event for userId: {}",
                    event.getEventType(), event.getUserId());

            notificationService.processNotificationEvent(event);

            log.info("Successfully processed notification event: {} for userId: {}",
                    event.getEventType(), event.getUserId());

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("Failed to deserialize Kafka message. " +
                    "Skipping malformed message. Error: {}", e.getMessage());

        } catch (Exception e) {
            log.error("Failed to process notification event: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process notification", e);
        }
    }

    @KafkaListener(
            topics = "walking-buddy-trip-updates",
            groupId = "notification-group"
    )
    public void consumeTripUpdate(
            @Payload String messageJson,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received trip update event from topic: {}, offset: {}", topic, offset);

        try {
            NotificationEvent event = objectMapper.readValue(
                    messageJson, NotificationEvent.class
            );

            notificationService.processNotificationEvent(event);

        } catch (Exception e) {
            log.error("Failed to process trip update event: {}", e.getMessage());
            throw new RuntimeException("Failed to process trip update", e);
        }
    }
}