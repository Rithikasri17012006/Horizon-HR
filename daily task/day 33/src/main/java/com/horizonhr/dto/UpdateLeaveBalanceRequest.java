package com.horizonhr.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateLeaveBalanceRequest(
        @Min(value = 0, message = "Leave balance cannot be negative")
        int leaveBalance,

        @NotNull(message = "expectedVersion is required for optimistic locking")
        Long expectedVersion
) {
}
