package com.example.Employee.helper;


import com.example.Employee.dao.entity.Employee;
import com.example.Employee.dto.EmployeePatchDTO;
import com.example.Employee.dto.EmployeeRequestDTO;
import com.example.Employee.dto.EmployeeResponseDTO;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MAPPER / HELPER CLASS
 *
 * Converts between Entity and DTO objects.
 *
 * Why use a mapper?
 * - Keeps conversion logic in one place
 * - Easy to modify if Entity or DTO changes
 * - Cleaner service code
 * - Can be easily tested
 *
 * Note: In larger projects, you might use MapStruct library
 * which generates these mappers automatically.
 */
@Component  // Makes this class available for dependency injection
public class EmployeeMapper {

    /**
     * Convert DTO → Entity (for CREATE operations)
     *
     * Used when: Client sends data, we need to save to database
     */
    public Employee toEntity(EmployeeRequestDTO dto) {
        Employee employee = new Employee();
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(dto.getDepartment());
        employee.setSalary(dto.getSalary());
        // Note: id, createdAt, updatedAt are set automatically
        return employee;
    }

    /**
     * Convert Entity → Response DTO (for READ operations)
     *
     * Used when: We fetch from database, need to send to client
     */
    public EmployeeResponseDTO toResponseDTO(Employee entity) {
        return EmployeeResponseDTO.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .department(entity.getDepartment())
                .salary(entity.getSalary())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * Convert List of Entities → List of Response DTOs
     *
     * Uses Java Streams for clean transformation
     */
    public List<EmployeeResponseDTO> toResponseDTOList(List<Employee> entities) {
        return entities.stream()
                .map(this::toResponseDTO)  // Method reference
                .collect(Collectors.toList());
    }

    /**
     * Update Entity from Request DTO (for full UPDATE - PUT)
     *
     * Updates ALL fields from the DTO
     */
    public void updateEntityFromDTO(Employee entity, EmployeeRequestDTO dto) {
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setEmail(dto.getEmail());
        entity.setDepartment(dto.getDepartment());
        entity.setSalary(dto.getSalary());
        // Note: updatedAt is set automatically by @PreUpdate
    }

    /**
     * Partial Update Entity from Patch DTO (for PATCH)
     *
     * Only updates fields that are NOT null in the DTO.
     * This is the key difference between PUT and PATCH.
     */
    public void patchEntityFromDTO(Employee entity, EmployeePatchDTO dto) {
        // Only update if the field was provided (not null)
        if (dto.getFirstName() != null) {
            entity.setFirstName(dto.getFirstName());
        }
        if (dto.getLastName() != null) {
            entity.setLastName(dto.getLastName());
        }
        if (dto.getEmail() != null) {
            entity.setEmail(dto.getEmail());
        }
        if (dto.getDepartment() != null) {
            entity.setDepartment(dto.getDepartment());
        }
        if (dto.getSalary() != null) {
            entity.setSalary(dto.getSalary());
        }
    }
}
