package com.horizonhr.dto;

import com.horizonhr.entity.Employee;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmployeeResponseDTO(
        Long id,
        String name,
        String email,
        String department,
        String role,
        LocalDate joiningDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static EmployeeResponseDTO fromEntity(Employee employee) {
        return new EmployeeResponseDTO(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getRole(),
                employee.getJoiningDate(),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }
}
