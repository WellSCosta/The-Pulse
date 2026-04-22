package com.thepulse.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Map;

public record NotificationEvent(
        @JsonProperty("id") String id,
        @JsonProperty("correlationId") String correlationId,
        @JsonProperty("type") String type,
        @JsonProperty("recipient") String recipient,
        @JsonProperty("message") String message,
        @JsonProperty("timestamp") Instant timestamp,
        @JsonProperty("metadata") Map<String, String> metadata
) {
}
