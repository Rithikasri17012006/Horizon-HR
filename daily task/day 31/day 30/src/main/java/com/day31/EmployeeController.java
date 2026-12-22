package com.day31;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/employees")
@Tag(
    name = "Employee Management",
    description = "Employee management APIs"
)
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // 1. Create employee
    @Operation(
        summary = "Create employee",
        description = "Creates a new employee record",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Employee details",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "employeeId": 101,
                      "name": "Arun",
                      "email": "arun@gmail.com",
                      "role": "EMPLOYEE"
                    }
                    """
                )
            )
        )
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201",
            description = "Employee created successfully"),
        @ApiResponse(responseCode = "400",
            description = "Invalid employee details"),
        @ApiResponse(responseCode = "409",
            description = "Employee already exists")
    })
    @PostMapping
    public ResponseEntity<Employee> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO request) {

        Employee employee = employeeService.createEmployee(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(employee);
    }

    // 2. Get all employees
    @Operation(
        summary = "Get all employees",
        description = "Retrieves all employee records"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "Employees retrieved successfully")
    })
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    // 3. Get employee by ID
    @Operation(
        summary = "Get employee by ID",
        description = "Retrieves an employee using their ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "Employee found"),
        @ApiResponse(responseCode = "404",
            description = "Employee not found")
    })
    @GetMapping("/{id}")
    public Employee getEmployee(
            @Parameter(description = "Employee ID", example = "101")
            @PathVariable Long id) {

        return employeeService.getEmployee(id);
    }

    // 4. Update employee
    @Operation(
        summary = "Update employee",
        description = "Updates selected employee information using employee ID",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Fields to update",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "name": "Arun Kumar",
                      "email": "arunkumar@gmail.com"
                    }
                    """
                )
            )
        )
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "Employee updated successfully"),
        @ApiResponse(responseCode = "400",
            description = "Invalid update details"),
        @ApiResponse(responseCode = "404",
            description = "Employee not found")
    })
    @PatchMapping(
        value = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
        }
    )
    public Employee updateEmployee(
            @Parameter(description = "Employee ID", example = "101")
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {

        return employeeService.updateEmployee(id, updates);
    }

    // 5. Get employee attendance
    @Operation(
        summary = "Get employee attendance",
        description = "Retrieves attendance records for a particular employee"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "Attendance records retrieved successfully"),
        @ApiResponse(responseCode = "404",
            description = "Employee not found")
    })
    @GetMapping(
        value = "/{id}/attendance",
        produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
        }
    )
    public List<Attendance> getEmployeeAttendance(
            @Parameter(description = "Employee ID", example = "101")
            @PathVariable Long id) {

        return employeeService.getEmployeeAttendance(id);
    }
}