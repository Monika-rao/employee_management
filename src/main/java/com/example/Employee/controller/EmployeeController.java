package com.example.Employee.controller;

import com.example.Employee.dto.ApiResponse;
import com.example.Employee.dto.EmployeePatchDTO;
import com.example.Employee.dto.EmployeeRequestDTO;
import com.example.Employee.dto.EmployeeResponseDTO;
import com.example.Employee.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * CONTROLLER LAYER - REST API Endpoints
 *
 * This is the entry point for HTTP requests.
 * Controllers should be thin - they just:
 * 1. Receive the request
 * 2. Call the service
 * 3. Return the response
 *
 * All business logic belongs in the Service layer!
 */
@RestController                     // Combines @Controller + @ResponseBody (returns JSON)
@RequestMapping("/api/employees")   // Base URL for all endpoints in this controller
@RequiredArgsConstructor           // Constructor injection via Lombok
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * CREATE - POST /api/employees
     *
     * @Valid triggers validation on the request body
     * @RequestBody converts JSON → Java object automatically (Jackson)
     *
     * Request:
     * POST http://localhost:8080/api/employees
     * Content-Type: application/json
     * {
     *     "firstName": "John",
     *     "lastName": "Doe",
     *     "email": "john.doe@example.com",
     *     "department": "Engineering",
     *     "salary": 75000
     * }
     *
     * Response: 201 Created with the created employee
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO requestDTO) {

        EmployeeResponseDTO created = employeeService.createEmployee(requestDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)  // 201 Created
                .body(ApiResponse.success("Employee created successfully", created));
    }

    /**
     * READ ONE - GET /api/employees/{id}
     *
     * @PathVariable extracts {id} from the URL
     *
     * Request: GET http://localhost:8080/api/employees/1
     * Response: 200 OK with employee data, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> getEmployeeById(
            @PathVariable Long id) {

        EmployeeResponseDTO employee = employeeService.getEmployeeById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Employee retrieved successfully", employee));
    }

    /**
     * READ ALL - GET /api/employees
     *
     * Optional query parameter for filtering by department.
     *
     * Requests:
     * - GET http://localhost:8080/api/employees          → All employees
     * - GET http://localhost:8080/api/employees?dept=Engineering → Filtered
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> getAllEmployees(
            @RequestParam(required = false) String dept) {

        List<EmployeeResponseDTO> employees;
        String message;

        if (dept != null && !dept.isEmpty()) {
            employees = employeeService.getEmployeesByDepartment(dept);
            message = "Employees in " + dept + " retrieved successfully";
        } else {
            employees = employeeService.getAllEmployees();
            message = "All employees retrieved successfully";
        }

        return ResponseEntity.ok(ApiResponse.success(message, employees));
    }

    /**
     * FULL UPDATE - PUT /api/employees/{id}
     *
     * Replaces the entire resource. All fields must be provided.
     *
     * Request:
     * PUT http://localhost:8080/api/employees/1
     * Content-Type: application/json
     * {
     *     "firstName": "John",
     *     "lastName": "Smith",         ← Changed
     *     "email": "john.smith@example.com",  ← Changed
     *     "department": "Engineering",
     *     "salary": 80000              ← Changed
     * }
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO requestDTO) {

        EmployeeResponseDTO updated = employeeService.updateEmployee(id, requestDTO);

        return ResponseEntity.ok(
                ApiResponse.success("Employee updated successfully", updated));
    }

    /**
     * PARTIAL UPDATE - PATCH /api/employees/{id}
     *
     * Updates only the provided fields. Other fields remain unchanged.
     *
     * Request:
     * PATCH http://localhost:8080/api/employees/1
     * Content-Type: application/json
     * {
     *     "salary": 85000    ← Only updating salary!
     * }
     *
     * This is more efficient than PUT when you only need to change one field.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> patchEmployee(
            @PathVariable Long id,
            @RequestBody EmployeePatchDTO patchDTO) {

        EmployeeResponseDTO patched = employeeService.patchEmployee(id, patchDTO);

        return ResponseEntity.ok(
                ApiResponse.success("Employee patched successfully", patched));
    }

    /**
     * DELETE - DELETE /api/employees/{id}
     *
     * Request: DELETE http://localhost:8080/api/employees/1
     * Response: 200 OK with success message, or 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);

        return ResponseEntity.ok(
                ApiResponse.success("Employee deleted successfully", null));
    }

    /**
     * SEARCH - GET /api/employees/search?name=john
     *
     * Searches by first name or last name (case-insensitive)
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> searchEmployees(
            @RequestParam String name) {

        List<EmployeeResponseDTO> results = employeeService.searchByName(name);

        return ResponseEntity.ok(
                ApiResponse.success("Search completed", results));
    }

    // =========================================================================
    // ADVANCED EXAMPLES: PATH PARAMS & QUERY PARAMS
    // =========================================================================

    /**
     * EXAMPLE 1: Multiple PATH PARAMETERS
     *
     * URL: GET /api/employees/department/{dept}/employee/{id}
     * Example: GET /api/employees/department/Engineering/employee/5
     *
     * @PathVariable extracts values from the URL path
     */
    @GetMapping("/department/{dept}/employee/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> getEmployeeByDeptAndId(
            @PathVariable("dept") String department,  // Extract {dept} from URL
            @PathVariable("id") Long employeeId) {    // Extract {id} from URL

        EmployeeResponseDTO employee = employeeService.getEmployeeById(employeeId);

        // You could add logic to verify department matches
        if (!employee.getDepartment().equalsIgnoreCase(department)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Employee not in " + department));
        }

        return ResponseEntity.ok(
                ApiResponse.success("Employee found in " + department, employee));
    }

    /**
     * EXAMPLE 2: OPTIONAL QUERY PARAMETERS
     *
     * URL: GET /api/employees/filter?dept=Engineering&minSalary=70000&maxSalary=100000
     *
     * Query params are OPTIONAL - you can call:
     * - /api/employees/filter
     * - /api/employees/filter?dept=Engineering
     * - /api/employees/filter?minSalary=50000
     * - /api/employees/filter?dept=HR&minSalary=40000&maxSalary=80000
     *
     * @RequestParam(required = false) makes the parameter optional
     * defaultValue provides a fallback if not provided
     */
    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> filterEmployees(
            @RequestParam(required = false) String dept,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary) {

        List<EmployeeResponseDTO> employees = employeeService.getAllEmployees();

        // Apply filters if provided
        if (dept != null && !dept.isEmpty()) {
            employees = employeeService.getEmployeesByDepartment(dept);
        }

        // Note: In real app, you'd do filtering in service/repository
        // This is just for demonstration

        return ResponseEntity.ok(
                ApiResponse.success("Filtered employees retrieved", employees));
    }

    /**
     * EXAMPLE 3: REQUIRED vs OPTIONAL QUERY PARAMETERS
     *
     * URL: GET /api/employees/search-advanced?query=john&page=1&size=10&sort=salary
     *
     * - query: REQUIRED (will return 400 Bad Request if missing)
     * - page: OPTIONAL with default value
     * - size: OPTIONAL with default value
     * - sort: OPTIONAL (can be null)
     */
    @GetMapping("/search-advanced")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> searchAdvanced(
            @RequestParam String query,                           // REQUIRED
            @RequestParam(defaultValue = "0") int page,           // Optional, defaults to 0
            @RequestParam(defaultValue = "10") int size,          // Optional, defaults to 10
            @RequestParam(required = false) String sort) {        // Optional, can be null

        List<EmployeeResponseDTO> results = employeeService.searchByName(query);

        // In real app, you'd implement pagination and sorting here
        String message = String.format(
                "Search: '%s' | Page: %d | Size: %d | Sort: %s",
                query, page, size, sort != null ? sort : "none");

        return ResponseEntity.ok(ApiResponse.success(message, results));
    }

    /**
     * EXAMPLE 4: PATH PARAM + MULTIPLE QUERY PARAMS
     *
     * URL: GET /api/employees/{id}/update-salary?amount=5000&reason=promotion
     * Example: GET /api/employees/3/update-salary?amount=5000&reason=promotion
     *
     * Combines PATH parameter (id) with QUERY parameters (amount, reason)
     */
    @PatchMapping("/{id}/update-salary")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> updateSalary(
            @PathVariable Long id,
            @RequestParam Double amount,
            @RequestParam(required = false, defaultValue = "salary_adjustment") String reason) {

        EmployeePatchDTO patchDTO = new EmployeePatchDTO();
        patchDTO.setSalary(amount);

        EmployeeResponseDTO updated = employeeService.patchEmployee(id, patchDTO);

        String message = String.format(
                "Salary updated to %.2f. Reason: %s", amount, reason);

        return ResponseEntity.ok(ApiResponse.success(message, updated));
    }

    /**
     * EXAMPLE 5: LIST/ARRAY QUERY PARAMETERS
     *
     * URL: GET /api/employees/by-departments?depts=Engineering&depts=Marketing&depts=HR
     * Or: GET /api/employees/by-departments?depts=Engineering,Marketing,HR
     *
     * @RequestParam List<String> accepts multiple values
     */
    @GetMapping("/by-departments")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> getByMultipleDepartments(
            @RequestParam(name = "depts", required = false) List<String> departments) {

        if (departments == null || departments.isEmpty()) {
            return ResponseEntity.ok(
                    ApiResponse.success("No departments specified",
                            employeeService.getAllEmployees()));
        }

        // In real app, you'd have a service method to handle this
        List<EmployeeResponseDTO> allResults = new java.util.ArrayList<>();
        for (String dept : departments) {
            allResults.addAll(employeeService.getEmployeesByDepartment(dept));
        }

        return ResponseEntity.ok(
                ApiResponse.success("Employees from " + departments.size() + " departments",
                        allResults));
    }

    /**
     * EXAMPLE 6: MATRIX PARAMETERS (less common, but useful)
     *
     * URL: GET /api/employees/matrix/{filters}
     * Example: GET /api/employees/matrix/dept=Engineering;minSalary=70000;maxSalary=100000
     *
     * Matrix params use semicolons instead of question marks
     * Good for hierarchical filtering
     */
    @GetMapping("/matrix/{filters}")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> matrixFilter(
            @PathVariable String filters) {

        // Parse matrix parameters manually (or use @MatrixVariable with proper config)
        // This is just a demonstration

        return ResponseEntity.ok(
                ApiResponse.success("Matrix filtering (demo)",
                        employeeService.getAllEmployees()));
    }

    /**
     * EXAMPLE 7: COMBINING EVERYTHING
     *
     * URL: GET /api/employees/department/{dept}/search?
     *          query=john&
     *          minSalary=50000&
     *          maxSalary=100000&
     *          page=0&
     *          size=20&
     *          sort=salary,desc
     *
     * Example: GET /api/employees/department/Engineering/search?query=smith&minSalary=70000
     *
     * This combines:
     * - PATH parameter: department
     * - REQUIRED query param: query
     * - OPTIONAL query params: minSalary, maxSalary, page, size, sort
     */
    @GetMapping("/department/{dept}/search")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> comprehensiveSearch(
            // PATH PARAMETER
            @PathVariable("dept") String department,

            // REQUIRED QUERY PARAMETER
            @RequestParam String query,

            // OPTIONAL QUERY PARAMETERS
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {

        // In real application, you'd pass these to service layer
        List<EmployeeResponseDTO> results = employeeService.getEmployeesByDepartment(department);

        String message = String.format(
                "Search in %s: '%s' | Salary: %s-%s | Page: %d/%d | Sort: %s",
                department, query,
                minSalary != null ? minSalary : "any",
                maxSalary != null ? maxSalary : "any",
                page, size,
                sort != null ? sort : "none");

        return ResponseEntity.ok(ApiResponse.success(message, results));
    }
}

/*
 * ============================================================================
 * PATH PARAMETERS vs QUERY PARAMETERS - WHEN TO USE WHAT?
 * ============================================================================
 *
 * PATH PARAMETERS (@PathVariable):
 * ✅ Use for: Identifying a specific resource
 * ✅ Examples:
 *    - /employees/{id}           → Get employee with ID 5
 *    - /departments/{dept}       → Get department named "Engineering"
 *    - /users/{userId}/posts/{postId} → Get post 10 from user 3
 * ✅ Characteristics:
 *    - Required (cannot be omitted)
 *    - Part of the URL structure
 *    - Better for SEO
 *    - More RESTful
 *
 * QUERY PARAMETERS (@RequestParam):
 * ✅ Use for: Filtering, sorting, pagination, optional parameters
 * ✅ Examples:
 *    - /employees?dept=Engineering     → Filter employees
 *    - /employees?page=2&size=10       → Pagination
 *    - /employees?sort=salary&order=desc → Sorting
 * ✅ Characteristics:
 *    - Can be optional
 *    - Easy to add more without breaking existing URLs
 *    - Good for search and filtering
 *    - Can have multiple values
 *
 * ============================================================================
 * BEST PRACTICES:
 * ============================================================================
 *
 * 1. Use PATH params for resource identity:
 *    ✅ /employees/123
 *    ❌ /employees?id=123
 *
 * 2. Use QUERY params for filtering:
 *    ✅ /employees?department=Engineering&status=active
 *    ❌ /employees/Engineering/active
 *
 * 3. Combine both when needed:
 *    ✅ /departments/Engineering/employees?sort=salary&order=desc
 *
 * 4. Keep URLs readable and meaningful:
 *    ✅ /api/employees/5/update-salary?amount=75000
 *    ❌ /api/upd?t=e&id=5&a=75000
 *
 * 5. Use consistent naming:
 *    ✅ minSalary, maxSalary (camelCase)
 *    ✅ min_salary, max_salary (snake_case)
 *    ❌ minSalary, max_salary (mixed)
 */

/*
 * HTTP METHODS SUMMARY:
 *
 * | Method | URL                    | Action                    | Status Codes    |
 * |--------|------------------------|---------------------------|-----------------|
 * | POST   | /api/employees         | Create new employee       | 201, 400, 409   |
 * | GET    | /api/employees         | Get all employees         | 200             |
 * | GET    | /api/employees/{id}    | Get one employee          | 200, 404        |
 * | PUT    | /api/employees/{id}    | Full update               | 200, 400, 404   |
 * | PATCH  | /api/employees/{id}    | Partial update            | 200, 400, 404   |
 * | DELETE | /api/employees/{id}    | Delete employee           | 200, 404        |
 * | GET    | /api/employees/search  | Search by name            | 200             |
 *
 * HOW JSON RESPONSES WORK:
 *
 * Spring Boot uses Jackson library to automatically:
 * 1. Convert Java objects → JSON (serialization) for responses
 * 2. Convert JSON → Java objects (deserialization) for requests
 *
 * @RestController tells Spring to convert all return values to JSON.
 * @RequestBody tells Spring to convert incoming JSON to Java object.
 */
