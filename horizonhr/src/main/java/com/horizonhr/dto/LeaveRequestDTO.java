
package com.horizonhr.dto;

import com.horizonhr.enums.LeaveStatus;
import java.time.LocalDate;

public record LeaveRequestDTO(
        String requestId,
        String employeeId,
        LocalDate startDate,
        LocalDate endDate,
        String leaveType,
        LeaveStatus status,
        String reason
) {}
