package com.horizonhr.entity;

public enum LeaveEligibilityTier {
    INELIGIBLE(0, "Attendance below 50%; paid annual leave requires HR exception"),
    CONDITIONAL(5, "Attendance between 50% and 74%; capped at 5 days with manager and HR review"),
    ELIGIBLE(Integer.MAX_VALUE, "Attendance 75% or above; eligible up to available leave balance");

    private final int maxDaysPerRequest;
    private final String description;

    LeaveEligibilityTier(int maxDaysPerRequest, String description) {
        this.maxDaysPerRequest = maxDaysPerRequest;
        this.description = description;
    }

    public int getMaxDaysPerRequest() {
        return maxDaysPerRequest;
    }

    public String getDescription() {
        return description;
    }
}
