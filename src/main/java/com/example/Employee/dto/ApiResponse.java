package com.example.Employee.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * STANDARDIZED API RESPONSE WRAPPER
 *
 * Wraps all responses in a consistent format.
 * This is a best practice for REST APIs.
 *
 * NOTE: We're not using @Builder here because Lombok's @Builder
 * has issues with generic classes and static factory methods.
 * Instead, we use constructors + static factory methods.
 *
 * Example JSON output:
 * {
 *     "success": true,
 *     "message": "Employee created successfully",
 *     "data": { ... employee object ... },
 *     "timestamp": "2024-01-15T10:30:00"
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)  // Exclude null fields from JSON
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;                    // Generic type - can hold any data
    private LocalDateTime timestamp;

//    public ApiResponse(boolean b, String message, T data, LocalDateTime now) {
//    }

    // Static factory methods for convenience (Factory Pattern)
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now());
    }
}