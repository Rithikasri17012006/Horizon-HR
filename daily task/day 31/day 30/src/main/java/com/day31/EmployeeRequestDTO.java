package com.day31;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EmployeeRequestDTO(

        @NotNull(message = "Employee ID is required")
        @Positive(message = "Employee ID must be positive")
        Long id,

        @NotBlank(message = "Employee name is required")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        String email,

        @NotBlank(message = "Department is required")
        String department,

        @ValidEmployeeRole
        String role
) {}