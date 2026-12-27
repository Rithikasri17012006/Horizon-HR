package com.horizonhr.dto;

public record DepartmentSummaryDTO(
        String department,
        long activeEmployeeCount
) {
}
