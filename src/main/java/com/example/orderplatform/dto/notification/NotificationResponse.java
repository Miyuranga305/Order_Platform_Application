package com.example.orderplatform.dto.notification;

import java.time.Instant;

public class NotificationResponse {

    private Long id;
    private String eventType;
    private Long orderId;
    private String payload;
    private Instant createdAt;
    private String status;

    public NotificationResponse() {}

    // getters and setters

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getEventType() { return eventType; }

    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getOrderId() { return orderId; }

    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getPayload() { return payload; }

    public void setPayload(String payload) { this.payload = payload; }

    public Instant getCreatedAt() { return createdAt; }

    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
}
