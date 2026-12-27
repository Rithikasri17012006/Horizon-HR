package com.horizonhr.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record LeaveEligibilityRequest(

        @NotBlank(message = "Employee ID is required")
        String employeeId,

        @Min(value = 1, message = "Requested days must be at least 1")
        int requestedDays
) {
}
