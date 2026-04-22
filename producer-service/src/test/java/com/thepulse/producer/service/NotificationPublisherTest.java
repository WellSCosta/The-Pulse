package com.thepulse.producer.service;

import com.thepulse.common.dto.NotificationEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationPublisherTest {

    @Mock
    private StreamBridge streamBridge;

    @InjectMocks
    private NotificationPublisher notificationPublisher;

    @Test
    @SuppressWarnings("unchecked")
    void shouldPublishEventWithCorrelationIdHeader() {
        NotificationEvent event = new NotificationEvent(
                "id-123",
                "correlation-456",
                "SMS",
                "+1234567890",
                "Hello",
                Instant.now(),
                Map.of()
        );

        notificationPublisher.publish(event);

        ArgumentCaptor<Message<NotificationEvent>> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(streamBridge).send(eq("notification-events"), messageCaptor.capture());

        Message<NotificationEvent> capturedMessage = messageCaptor.getValue();
        assertThat(capturedMessage.getPayload()).isEqualTo(event);
        assertThat(capturedMessage.getHeaders()).containsEntry("correlationId", "correlation-456");
    }
}
