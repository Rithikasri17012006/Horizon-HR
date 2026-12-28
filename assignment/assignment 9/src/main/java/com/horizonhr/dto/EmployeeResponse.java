package com.horizonhr.dto;

public record EmployeeResponse(
        String employeeCode,
        String name,
        String email,
        String department,
        String role
) {
}
