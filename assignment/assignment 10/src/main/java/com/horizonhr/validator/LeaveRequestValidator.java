package com.horizonhr.validator;

import com.horizonhr.model.LeaveRequest;

/**
 * Single Responsibility: Validates leave request fields and leave-balance eligibility.
 */
public class LeaveRequestValidator {

    public void validateRequest(LeaveRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Leave request must not be null");
        }
        if (isBlank(request.requestId())) {
            throw new IllegalArgumentException("Request ID is required");
        }
        if (isBlank(request.employeeId())) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (isBlank(request.employeeEmail()) || !request.employeeEmail().contains("@")) {
            throw new IllegalArgumentException("A valid employee email is required");
        }
        if (request.startDate() == null || request.endDate() == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        if (isBlank(request.reason())) {
            throw new IllegalArgumentException("Leave reason is required");
        }
    }

    public void validateBalance(int calculatedDays, int availableBalance) {
        if (calculatedDays <= 0) {
            throw new IllegalArgumentException("Leave request must include at least 1 chargeable day");
        }
        if (calculatedDays > availableBalance) {
            throw new IllegalArgumentException(
                    "Insufficient leave balance: requested " + calculatedDays + " day(s), available " + availableBalance);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
