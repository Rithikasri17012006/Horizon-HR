
package com.horizonhr.dto;

public record EmployeeDTO(
        String employeeId,
        String name,
        String email,
        String department,
        String reportingManager,
        String role
) {}
