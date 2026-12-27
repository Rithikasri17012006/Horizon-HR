package com.horizonhr.dto;

import com.horizonhr.entity.LeaveEligibilityTier;

public record LeaveEligibilityResponse(
        String employeeId,
        String employeeName,
        int attendancePercentage,
        LeaveEligibilityTier tier,
        int availableBalance,
        int requestedDays,
        boolean eligible,
        int remainingBalanceIfApproved,
        String decisionReason
) {
}
