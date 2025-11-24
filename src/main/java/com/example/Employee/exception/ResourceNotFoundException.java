package com.example.Employee.exception;

/**
 * CUSTOM EXCEPTION - Thrown when a resource is not found
 *
 * Extends RuntimeException (unchecked exception)
 * so we don't need to declare it everywhere.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    // Convenience constructor for common "not found" scenarios
    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s not found with id: %d", resourceName, id));
    }
}

