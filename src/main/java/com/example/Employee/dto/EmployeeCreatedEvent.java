package com.example.Employee.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * EVENT: Employee Created
 *
 * Published when a new employee is created.
 */
public class EmployeeCreatedEvent extends EmployeeEvent {
    private EmployeeResponseDTO employee;

    public EmployeeCreatedEvent() {
        super();
    }

    public EmployeeCreatedEvent(EmployeeResponseDTO employee) {
        super(
                UUID.randomUUID().toString(),
                "EMPLOYEE_CREATED",
                LocalDateTime.now(),
                employee.getId(),
                "system"
        );
        this.employee = employee;
    }

    public EmployeeResponseDTO getEmployee() { return employee; }
    public void setEmployee(EmployeeResponseDTO employee) { this.employee = employee; }
}

