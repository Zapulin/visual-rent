package edu.uoc.epcsd.notification.application.rest.dto;

import java.time.Instant;

public class NotificationDto {
    private Long dtoId;
    private String dtoMessage;
    private String dtoType;
    private boolean dtoRead;
    private Instant dtoCreatedAt;

    public NotificationDto() {}

    public NotificationDto(Long id, String message, String type, boolean read, Instant createdAt) {
        this.dtoId = id;
        this.dtoMessage = message;
        this.dtoType = type;
        this.dtoRead = read;
        this.dtoCreatedAt = createdAt;
    }

    public Long getId() { return dtoId; }
    public void setId(Long id) { this.dtoId = id; }
    public String getMessage() { return dtoMessage; }
    public void setMessage(String message) { this.dtoMessage = message; }
    public String getType() { return dtoType; }
    public void setType(String type) { this.dtoType = type; }
    public boolean isRead() { return dtoRead; }
    public void setRead(boolean read) { this.dtoRead = read; }
    public Instant getCreatedAt() { return dtoCreatedAt; }
    public void setCreatedAt(Instant createdAt) { this.dtoCreatedAt = createdAt; }
}
