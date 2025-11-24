package com.example.Employee.dao.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * ENTITY CLASS - Maps to a database table
 *
 * This class represents the "employees" table in PostgreSQL.
 * JPA (Java Persistence API) uses this to:
 * - Create/update the table structure
 * - Map database rows to Java objects
 * - Handle CRUD operations
 */
@Entity                          // Marks this class as a JPA entity (database table)
@Table(name = "employees")       // Specifies the table name in database
@Data                            // Lombok: generates getters, setters, toString, equals, hashCode
@NoArgsConstructor              // Lombok: generates no-args constructor
@AllArgsConstructor             // Lombok: generates all-args constructor
@Setter
public class Employee {

    @Id                          // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment in PostgreSQL
    private Long id;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 50)
    private String department;

    @Column(name = "salary")
    private Double salary;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * @PrePersist - Runs BEFORE the entity is saved for the first time
     * Perfect for setting creation timestamps
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * @PreUpdate - Runs BEFORE the entity is updated
     * Perfect for updating modification timestamps
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

/*
 * WHAT HAPPENS IN POSTGRESQL:
 *
 * This entity creates a table like:
 *
 * CREATE TABLE employees (
 *     id BIGSERIAL PRIMARY KEY,
 *     first_name VARCHAR(50) NOT NULL,
 *     last_name VARCHAR(50) NOT NULL,
 *     email VARCHAR(100) NOT NULL UNIQUE,
 *     department VARCHAR(50),
 *     salary DOUBLE PRECISION,
 *     created_at TIMESTAMP,
 *     updated_at TIMESTAMP
 * );
 */