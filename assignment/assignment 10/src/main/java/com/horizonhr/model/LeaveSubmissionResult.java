package com.horizonhr.model;

public record LeaveSubmissionResult(
        String requestId,
        String employeeId,
        int calculatedDays,
        String status,
        String calculationStrategy,
        boolean notificationSent
) {
}
