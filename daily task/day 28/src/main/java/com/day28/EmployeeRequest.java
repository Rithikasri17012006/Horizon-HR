
package com.day28;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EmployeeRequest(

        @NotBlank
        String employeeId,

        @NotBlank
        String name,

        @NotBlank
        @Email
        String email,

        @NotBlank
        String department,

        String reportingManager,

        @NotBlank
        @Pattern(regexp = "ADMIN|HR|MANAGER|EMPLOYEE")
        String role
) {
}
