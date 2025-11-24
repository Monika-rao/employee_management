package com.example.Employee.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * EVENT: Employee Deleted
 *
 * Published when an employee is deleted.
 */
public class EmployeeDeletedEvent extends EmployeeEvent {
    private String reason;

    public EmployeeDeletedEvent() {
        super();
    }

    public EmployeeDeletedEvent(Long employeeId, String reason) {
        super(
                UUID.randomUUID().toString(),
                "EMPLOYEE_DELETED",
                LocalDateTime.now(),
                employeeId,
                "system"
        );
        this.reason = reason;
    }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}