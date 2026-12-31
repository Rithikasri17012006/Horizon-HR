package com.horizonhr.model;

import java.time.LocalDate;

public record LeaveRequest(
        String requestId,
        String employeeId,
        String employeeEmail,
        LocalDate startDate,
        LocalDate endDate,
        String leaveType,
        String reason
) {
}
