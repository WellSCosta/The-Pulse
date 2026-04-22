package com.thepulse.consumer.domain;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    private String id;

    @Column(name = "correlation_id")
    private String correlationId;

    private String type;
    private String recipient;
    private String message;

    @Column(name = "event_timestamp")
    private Instant eventTimestamp;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> metadata;

    // Constructors, Getters, and Setters

    protected Notification() {}

    public Notification(String id, String correlationId, String type, String recipient, String message, Instant eventTimestamp, Map<String, String> metadata) {
        this.id = id;
        this.correlationId = correlationId;
        this.type = type;
        this.recipient = recipient;
        this.message = message;
        this.eventTimestamp = eventTimestamp;
        this.metadata = metadata;
    }

    public String getId() { return id; }
    public String getCorrelationId() { return correlationId; }
    public String getType() { return type; }
    public String getRecipient() { return recipient; }
    public String getMessage() { return message; }
    public Instant getEventTimestamp() { return eventTimestamp; }
    public Map<String, String> getMetadata() { return metadata; }

    public void setId(String id) { this.id = id; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public void setType(String type) { this.type = type; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public void setMessage(String message) { this.message = message; }
    public void setEventTimestamp(Instant eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }
}
