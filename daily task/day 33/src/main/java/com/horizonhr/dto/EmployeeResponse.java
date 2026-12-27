package com.horizonhr.dto;

import com.horizonhr.entity.Employee;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        String name,
        String email,
        String role,
        int leaveBalance,
        String departmentCode,
        String departmentName,
        Long version
) {
    public static EmployeeResponse fromEntity(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getName(),
                employee.getEmail(),
                employee.getRole(),
                employee.getLeaveBalance(),
                employee.getDepartment().getCode(),
                employee.getDepartment().getName(),
                employee.getVersion()
        );
    }
}
