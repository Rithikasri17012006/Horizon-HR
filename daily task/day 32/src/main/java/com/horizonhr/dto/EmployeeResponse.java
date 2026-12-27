package com.horizonhr.dto;

import com.horizonhr.entity.Employee;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        String name,
        String email,
        String department,
        String role,
        LocalDate joiningDate,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static EmployeeResponse fromEntity(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getRole(),
                employee.getJoiningDate(),
                employee.isActive(),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }
}
