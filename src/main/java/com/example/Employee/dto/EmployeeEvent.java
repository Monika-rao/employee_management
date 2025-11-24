package com.example.Employee.dto;

import java.time.LocalDateTime;

/**
 * BASE EVENT CLASS
 *
 * All Kafka events will extend this class.
 * Contains common fields for all events.
 */
public class EmployeeEvent {
    private String eventId;           // Unique event identifier
    private String eventType;         // CREATED, UPDATED, DELETED
    private LocalDateTime timestamp;  // When the event occurred
    private Long employeeId;          // Which employee
    private String performedBy;       // Who performed the action (optional)

    // Constructors
    public EmployeeEvent() {}

    public EmployeeEvent(String eventId, String eventType, LocalDateTime timestamp,
                         Long employeeId, String performedBy) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.timestamp = timestamp;
        this.employeeId = employeeId;
        this.performedBy = performedBy;
    }

    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
}

