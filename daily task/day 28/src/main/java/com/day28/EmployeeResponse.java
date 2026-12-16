
package com.day28;

public record EmployeeResponse(
        String employeeId,
        String name,
        String email,
        String department,
        String reportingManager,
        String role
) {
    public static EmployeeResponse from(EmployeeEntity employee) {
        return new EmployeeResponse(
                employee.getEmployeeId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getReportingManager(),
                employee.getRole()
        );
    }
}
