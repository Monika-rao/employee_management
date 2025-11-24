package com.example.Employee.dto;

import lombok.Data;

/**
 * PATCH DTO - For partial updates
 *
 * PATCH vs PUT:
 * - PUT: Replace ENTIRE resource (all fields required)
 * - PATCH: Update ONLY provided fields (partial update)
 *
 * All fields are nullable because client sends only what they want to change.
 */
@Data
public class EmployeePatchDTO {
    private String firstName;    // null = don't change
    private String lastName;     // null = don't change
    private String email;        // null = don't change
    private String department;   // null = don't change
    private Double salary;       // null = don't change
}

