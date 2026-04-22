package com.thepulse.producer.service;

import com.thepulse.common.dto.NotificationEvent;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

@Service
public class NotificationPublisher {

    private final StreamBridge streamBridge;

    public NotificationPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void publish(NotificationEvent event) {
        // Publish to the binding named "notification-events" with correlationId header
        Message<NotificationEvent> message = MessageBuilder.withPayload(event)
                .setHeader("correlationId", event.correlationId())
                .build();
        streamBridge.send("notification-events", message);
    }
}
