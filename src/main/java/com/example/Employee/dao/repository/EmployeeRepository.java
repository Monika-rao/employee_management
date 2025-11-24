package com.example.Employee.dao.repository;

import com.example.Employee.dao.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY (DAO - Data Access Object)
 *
 * This interface provides database operations.
 * Spring Data JPA automatically implements these methods!
 *
 * JpaRepository<Employee, Long> provides:
 * - save(entity)           → INSERT or UPDATE
 * - findById(id)           → SELECT by primary key
 * - findAll()              → SELECT all
 * - deleteById(id)         → DELETE by primary key
 * - count()                → COUNT rows
 * - existsById(id)         → Check existence
 *
 * You can also define custom queries using method naming conventions
 * or @Query annotation.
 */
@Repository  // Marks this as a Spring-managed DAO component
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * DERIVED QUERY - Spring generates SQL from method name
     *
     * findByEmail → SELECT * FROM employees WHERE email = ?
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Check if email exists (useful for validation)
     *
     * existsByEmail → SELECT EXISTS(SELECT 1 FROM employees WHERE email = ?)
     */
    boolean existsByEmail(String email);

    /**
     * Find employees by department
     *
     * findByDepartment → SELECT * FROM employees WHERE department = ?
     */
    List<Employee> findByDepartment(String department);

    /**
     * Find employees with salary greater than
     *
     * Generated: SELECT * FROM employees WHERE salary > ?
     */
    List<Employee> findBySalaryGreaterThan(Double salary);

    /**
     * Search by first name or last name (case insensitive)
     *
     * Generated: SELECT * FROM employees
     *            WHERE LOWER(first_name) LIKE LOWER(?)
     *            OR LOWER(last_name) LIKE LOWER(?)
     */
    List<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);

    /**
     * CUSTOM QUERY using JPQL (Java Persistence Query Language)
     *
     * Use @Query when method name would be too complex.
     * JPQL uses entity names (Employee), not table names (employees)
     */
    @Query("SELECT e FROM Employee e WHERE e.department = :dept AND e.salary >= :minSalary")
    List<Employee> findByDepartmentAndMinSalary(
            @Param("dept") String department,
            @Param("minSalary") Double minSalary);

    /**
     * NATIVE SQL QUERY
     *
     * When you need PostgreSQL-specific features.
     * Uses actual table/column names.
     */
    @Query(value = "SELECT * FROM employees WHERE salary BETWEEN :min AND :max",
            nativeQuery = true)
    List<Employee> findBySalaryRange(
            @Param("min") Double minSalary,
            @Param("max") Double maxSalary);
}

/*
 * HOW SPRING DATA JPA WORKS:
 *
 * 1. You define an interface extending JpaRepository
 * 2. Spring creates a proxy implementation at runtime
 * 3. Method names are parsed to generate SQL queries
 *
 * Method Naming Convention Examples:
 * - findBy[Field]              → WHERE field = ?
 * - findBy[Field]And[Field2]   → WHERE field = ? AND field2 = ?
 * - findBy[Field]Or[Field2]    → WHERE field = ? OR field2 = ?
 * - findBy[Field]Like          → WHERE field LIKE ?
 * - findBy[Field]OrderBy[X]    → ORDER BY x
 * - findBy[Field]GreaterThan   → WHERE field > ?
 * - countBy[Field]             → SELECT COUNT(*) WHERE field = ?
 */