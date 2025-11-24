package com.example.Employee.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * EVENT: Employee Updated
 *
 * Published when an employee is updated.
 */
public class EmployeeUpdatedEvent extends EmployeeEvent {
    private EmployeeResponseDTO oldData;
    private EmployeeResponseDTO newData;

    public EmployeeUpdatedEvent() {
        super();
    }

    public EmployeeUpdatedEvent(EmployeeResponseDTO oldData, EmployeeResponseDTO newData) {
        super(
                UUID.randomUUID().toString(),
                "EMPLOYEE_UPDATED",
                LocalDateTime.now(),
                newData.getId(),
                "system"
        );
        this.oldData = oldData;
        this.newData = newData;
    }

    public EmployeeResponseDTO getOldData() { return oldData; }
    public void setOldData(EmployeeResponseDTO oldData) { this.oldData = oldData; }

    public EmployeeResponseDTO getNewData() { return newData; }
    public void setNewData(EmployeeResponseDTO newData) { this.newData = newData; }
}

