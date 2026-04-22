CREATE TABLE notifications (
    id VARCHAR(255) PRIMARY KEY,
    correlation_id VARCHAR(255),
    type VARCHAR(255) NOT NULL,
    recipient VARCHAR(255) NOT NULL,
    message TEXT,
    event_timestamp TIMESTAMP WITH TIME ZONE,
    metadata JSONB
);
