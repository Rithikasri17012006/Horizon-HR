package com.horizonhr.dto;

import com.horizonhr.entity.LeaveEligibilityTier;

public record TierResponse(
        int attendancePercentage,
        LeaveEligibilityTier tier,
        int maxDaysPerRequest,
        String description
) {
}
