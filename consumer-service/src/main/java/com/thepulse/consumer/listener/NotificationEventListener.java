package com.thepulse.consumer.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thepulse.common.dto.NotificationEvent;
import com.thepulse.consumer.domain.Notification;
import com.thepulse.consumer.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    public NotificationEventListener(NotificationRepository notificationRepository, ObjectMapper objectMapper) {
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
    }

    @Bean
    public Consumer<Message<byte[]>> processNotification() {
        return message -> {
            try {
                NotificationEvent event = objectMapper.readValue(message.getPayload(), NotificationEvent.class);
                log.info("Received notification event: {}", event.id());

                // Simulate DLQ scenario for validation failure
                if (event.recipient() == null || event.recipient().isBlank()) {
                    throw new IllegalArgumentException("Recipient cannot be null or empty");
                }

                Notification notification = new Notification(
                        event.id(),
                        event.correlationId(),
                        event.type(),
                        event.recipient(),
                        event.message(),
                        event.timestamp(),
                        event.metadata()
                );

                notificationRepository.save(notification);
                log.info("Successfully saved notification: {}", event.id());
            } catch (IllegalArgumentException e) {
                // Re-throw to trigger DLQ
                throw e;
            } catch (Exception e) {
                log.error("Failed to parse message: {}", new String(message.getPayload()), e);
                // Re-throw to trigger DLQ
                throw new RuntimeException("Failed to process message", e);
            }
        };
    }
}
