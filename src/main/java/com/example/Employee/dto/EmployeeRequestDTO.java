package com.example.Employee.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * REQUEST DTO - What the client SENDS to us
 *
 * Why use DTOs instead of Entity directly?
 * 1. Security: Hide internal fields (like id, timestamps)
 * 2. Validation: Validate input before it reaches the database
 * 3. Flexibility: API contract stays stable even if Entity changes
 * 4. Clarity: Clear separation between API and database models
 */
@Data
public class EmployeeRequestDTO {

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be 2-50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be 2-50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @Size(max = 50, message = "Department name too long")
    private String department;

    @Min(value = 0, message = "Salary cannot be negative")
    private Double salary;
}

