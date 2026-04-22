package com.thepulse.consumer.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thepulse.common.dto.NotificationEvent;
import com.thepulse.consumer.domain.Notification;
import com.thepulse.consumer.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import java.time.Instant;
import java.util.Map;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private NotificationEventListener notificationEventListener;

    @Test
    void shouldProcessAndSaveValidNotification() throws Exception {
        NotificationEvent event = new NotificationEvent(
                "event-id", "corr-id", "PUSH", "device-token", "Msg", Instant.now(), Map.of()
        );
        byte[] payload = "{}".getBytes(); // Mocked raw payload
        Message<byte[]> message = MessageBuilder.withPayload(payload).build();

        when(objectMapper.readValue(payload, NotificationEvent.class)).thenReturn(event);

        Consumer<Message<byte[]>> consumer = notificationEventListener.processNotification();
        consumer.accept(message);

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(notificationCaptor.capture());

        Notification savedNotification = notificationCaptor.getValue();
        assertThat(savedNotification.getId()).isEqualTo("event-id");
        assertThat(savedNotification.getCorrelationId()).isEqualTo("corr-id");
        assertThat(savedNotification.getType()).isEqualTo("PUSH");
        assertThat(savedNotification.getRecipient()).isEqualTo("device-token");
        assertThat(savedNotification.getMessage()).isEqualTo("Msg");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenRecipientIsBlank() throws Exception {
        NotificationEvent event = new NotificationEvent(
                "event-id", "corr-id", "PUSH", "", "Msg", Instant.now(), Map.of()
        );
        byte[] payload = "{}".getBytes();
        Message<byte[]> message = MessageBuilder.withPayload(payload).build();

        when(objectMapper.readValue(payload, NotificationEvent.class)).thenReturn(event);

        Consumer<Message<byte[]>> consumer = notificationEventListener.processNotification();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> consumer.accept(message));
        assertThat(exception.getMessage()).isEqualTo("Recipient cannot be null or empty");

        verify(notificationRepository, never()).save(any(Notification.class));
    }
    
    @Test
    void shouldThrowRuntimeExceptionWhenDeserializationFails() throws Exception {
        byte[] payload = "invalid json".getBytes();
        Message<byte[]> message = MessageBuilder.withPayload(payload).build();

        when(objectMapper.readValue(payload, NotificationEvent.class)).thenThrow(new RuntimeException("JSON parse error"));

        Consumer<Message<byte[]>> consumer = notificationEventListener.processNotification();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> consumer.accept(message));
        assertThat(exception.getMessage()).isEqualTo("Failed to process message");

        verify(notificationRepository, never()).save(any());
    }
}
