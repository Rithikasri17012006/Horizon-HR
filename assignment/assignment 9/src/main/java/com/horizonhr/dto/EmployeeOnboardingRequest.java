package com.horizonhr.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmployeeOnboardingRequest(

        @NotBlank(message = "Employee code is required")
        @Pattern(regexp = "^HHR-[0-9]{3,5}$", message = "Employee code must match HHR-### format")
        String employeeCode,

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @NotBlank(message = "Department is required")
        String department,

        @NotBlank(message = "Role is required")
        @Pattern(regexp = "ADMIN|HR|MANAGER|EMPLOYEE", message = "Role must be ADMIN, HR, MANAGER, or EMPLOYEE")
        String role,

        @NotBlank(message = "Temporary password is required")
        @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
        String password
) {
    /**
     * Custom toString prevents accidental logging of password or full personal details.
     */
    @Override
    public String toString() {
        return "EmployeeOnboardingRequest[employeeCode=" + employeeCode
                + ", department=" + department
                + ", role=" + role
                + ", password=[REDACTED]]";
    }
}
