package com.horizonhr.dto;

import com.horizonhr.entity.LeaveRequest;
import com.horizonhr.entity.LeaveStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String leaveType,
        LocalDate startDate,
        LocalDate endDate,
        int daysRequested,
        LeaveStatus status,
        String reason,
        int remainingLeaveBalance,
        LocalDateTime approvedAt
) {
    public static LeaveRequestResponse fromEntity(LeaveRequest lr) {
        return new LeaveRequestResponse(
                lr.getId(),
                lr.getEmployee().getId(),
                lr.getEmployee().getName(),
                lr.getLeaveType(),
                lr.getStartDate(),
                lr.getEndDate(),
                lr.getDaysRequested(),
                lr.getStatus(),
                lr.getReason(),
                lr.getEmployee().getLeaveBalance(),
                lr.getApprovedAt()
        );
    }
}
