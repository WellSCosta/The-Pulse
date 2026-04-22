package com.thepulse.producer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thepulse.common.dto.NotificationEvent;
import com.thepulse.producer.service.NotificationPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificationPublisher notificationPublisher;

    @Test
    void shouldAcceptNotificationRequestAndPublishEvent() throws Exception {
        NotificationController.NotificationRequest request = new NotificationController.NotificationRequest(
                "correlation-123",
                "EMAIL",
                "test@example.com",
                "Test message",
                Map.of("key", "value")
        );

        mockMvc.perform(post("/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());

        ArgumentCaptor<NotificationEvent> eventCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(notificationPublisher).publish(eventCaptor.capture());

        NotificationEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.correlationId()).isEqualTo("correlation-123");
        assertThat(capturedEvent.type()).isEqualTo("EMAIL");
        assertThat(capturedEvent.recipient()).isEqualTo("test@example.com");
        assertThat(capturedEvent.message()).isEqualTo("Test message");
        assertThat(capturedEvent.metadata()).containsEntry("key", "value");
        assertThat(capturedEvent.id()).isNotNull();
        assertThat(capturedEvent.timestamp()).isNotNull();
    }

    @Test
    void shouldReturnBadRequestWhenFieldsAreBlank() throws Exception {
        NotificationController.NotificationRequest invalidRequest = new NotificationController.NotificationRequest(
                "correlation-123",
                "", // empty type
                null, // null recipient
                "   ", // blank message
                Map.of()
        );

        mockMvc.perform(post("/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.status").value(400))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.error").value("Bad Request"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.details").isArray());
    }
}
