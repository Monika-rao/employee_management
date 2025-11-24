package com.example.Employee.service;

import com.example.Employee.dao.entity.Employee;
import com.example.Employee.dao.repository.EmployeeRepository;
import com.example.Employee.dto.*;
import com.example.Employee.exception.DuplicateResourceException;
import com.example.Employee.exception.ResourceNotFoundException;
import com.example.Employee.helper.EmployeeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * SERVICE LAYER - Business Logic
 *
 * This layer sits between Controller and Repository.
 * It contains all business rules and logic.
 *
 * Responsibilities:
 * - Validate business rules
 * - Coordinate between repositories
 * - Transform data (using mappers)
 * - Handle transactions
 */
@Service                    // Marks this as a Spring Service bean // Lombok: generates constructor for final fields (dependency injection)
@Transactional              // All methods run in a transaction by default
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final KafkaProducerService kafkaProducerService;  // NEW!

    // Constructor injection (no Lombok)
    public EmployeeService(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper,KafkaProducerService kafkaProducerService) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.kafkaProducerService = kafkaProducerService;
    }


    /**
     * CREATE - Add a new employee
     *
     * Business rules:
     * - Email must be unique
     */
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO requestDTO) {
        // Business rule: Check for duplicate email
        if (employeeRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException(
                    "Employee with email '" + requestDTO.getEmail() + "' already exists");
        }

        // Convert DTO to Entity
        Employee employee = employeeMapper.toEntity(requestDTO);

        // Save to database (INSERT)
        Employee savedEmployee = employeeRepository.save(employee);

        EmployeeResponseDTO responseDTO = employeeMapper.toResponseDTO(savedEmployee);

        // 🆕 Publish Kafka event
        kafkaProducerService.publishEmployeeCreatedEvent(
                new EmployeeCreatedEvent(responseDTO)
        );

        return responseDTO;

    }

    /**
     * READ - Get employee by ID
     */
    @Transactional(readOnly = true)  // Optimization for read-only operations
    public EmployeeResponseDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        return employeeMapper.toResponseDTO(employee);
    }

    /**
     * READ - Get all employees
     */
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        return employeeMapper.toResponseDTOList(employees);
    }

    /**
     * READ - Get employees by department
     */
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesByDepartment(String department) {
        List<Employee> employees = employeeRepository.findByDepartment(department);
        return employeeMapper.toResponseDTOList(employees);
    }

    /**
     * UPDATE (PUT) - Full update of an employee
     *
     * All fields are replaced with new values.
     * Client must send ALL fields.
     */
    /**
     * UPDATE (PUT) - Full update + Publish Kafka Event
     */
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO requestDTO) {
        // Find existing employee or throw exception
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        // Store old data for event
        EmployeeResponseDTO oldData = employeeMapper.toResponseDTO(existingEmployee);

        // Check if new email conflicts with another employee
        if (!existingEmployee.getEmail().equals(requestDTO.getEmail())
                && employeeRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException(
                    "Email '" + requestDTO.getEmail() + "' is already in use");
        }

        // Update all fields
        employeeMapper.updateEntityFromDTO(existingEmployee, requestDTO);

        // Save changes (UPDATE)
        Employee updatedEmployee = employeeRepository.save(existingEmployee);

        EmployeeResponseDTO newData = employeeMapper.toResponseDTO(updatedEmployee);

        // 🆕 Publish Kafka event
        kafkaProducerService.publishEmployeeUpdatedEvent(
                new EmployeeUpdatedEvent(oldData, newData)
        );

        return newData;
    }



    /**
     * UPDATE (PATCH) - Partial update of an employee
     *
     * Only updates fields that are provided (not null).
     * Client sends only the fields they want to change.
     *
     * PATCH vs PUT:
     * - PUT /employees/1 body: {firstName, lastName, email, ...} → All fields required
     * - PATCH /employees/1 body: {salary: 75000} → Only salary is updated
     */
    /**
     * UPDATE (PATCH) - Partial update + Publish Kafka Event
     */
    public EmployeeResponseDTO patchEmployee(Long id, EmployeePatchDTO patchDTO) {
        // Find existing employee
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        // Store old data for event
        EmployeeResponseDTO oldData = employeeMapper.toResponseDTO(existingEmployee);

        // If email is being changed, check for conflicts
        if (patchDTO.getEmail() != null
                && !existingEmployee.getEmail().equals(patchDTO.getEmail())
                && employeeRepository.existsByEmail(patchDTO.getEmail())) {
            throw new DuplicateResourceException(
                    "Email '" + patchDTO.getEmail() + "' is already in use");
        }

        // Apply only the provided fields
        employeeMapper.patchEntityFromDTO(existingEmployee, patchDTO);

        // Save changes
        Employee patchedEmployee = employeeRepository.save(existingEmployee);

        EmployeeResponseDTO newData = employeeMapper.toResponseDTO(patchedEmployee);

        // 🆕 Publish Kafka event
        kafkaProducerService.publishEmployeeUpdatedEvent(
                new EmployeeUpdatedEvent(oldData, newData)
        );

        return newData;
    }

    /**
     * DELETE - Remove an employee
     */
    public void deleteEmployee(Long id) {
        // Check if exists first (better error message than letting DB complain)
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee", id);
        }

        employeeRepository.deleteById(id);

        // 🆕 Publish Kafka event
        kafkaProducerService.publishEmployeeDeletedEvent(
                new EmployeeDeletedEvent(id, "Deleted via API")
        );

    }

    /**
     * SEARCH - Find employees by name
     */
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> searchByName(String searchTerm) {
        List<Employee> employees = employeeRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        searchTerm, searchTerm);
        return employeeMapper.toResponseDTOList(employees);
    }
}