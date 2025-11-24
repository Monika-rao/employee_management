package com.example.Employee.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * RESPONSE DTO - What we SEND back to the client
 *
 * This controls exactly what the client sees.
 * We might exclude sensitive data or add computed fields.
 */
@Data
@Builder    // Lombok: allows builder pattern for easy object creation
public class EmployeeResponseDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private Double salary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

