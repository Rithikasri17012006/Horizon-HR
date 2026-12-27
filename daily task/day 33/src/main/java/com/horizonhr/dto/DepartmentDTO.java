package com.horizonhr.dto;

import com.horizonhr.entity.Department;

import java.util.List;

public record DepartmentDTO(
        Long id,
        String code,
        String name,
        String location,
        int employeeCount,
        List<String> employeeNames
) {
    public static DepartmentDTO fromEntity(Department department) {
        List<String> names = department.getEmployees().stream()
                .map(e -> e.getName())
                .sorted()
                .toList();
        return new DepartmentDTO(
                department.getId(),
                department.getCode(),
                department.getName(),
                department.getLocation(),
                names.size(),
                names
        );
    }
}
