package com.horizonhr.service;

import com.horizonhr.dto.LeaveEligibilityResponse;
import com.horizonhr.entity.EmployeeLeaveRecord;
import com.horizonhr.entity.LeaveEligibilityTier;
import com.horizonhr.exception.EmployeeNotFoundException;
import com.horizonhr.repository.EmployeeLeaveRepository;
import org.springframework.stereotype.Service;

@Service
public class LeaveEligibilityService {

    private static final int MIN_ATTENDANCE = 0;
    private static final int MAX_ATTENDANCE = 100;
    private static final int CONDITIONAL_THRESHOLD = 50;
    private static final int ELIGIBLE_THRESHOLD = 75;

    private final EmployeeLeaveRepository repository;

    public LeaveEligibilityService(EmployeeLeaveRepository repository) {
        this.repository = repository;
    }

    /**
     * Classifies attendance percentage into a HorizonHR leave eligibility tier.
     * Boundary values align directly with Assignment 8: 0, 49, 50, 74, 75, and 100.
     */
    public LeaveEligibilityTier determineTier(int attendancePercentage) {
        if (attendancePercentage < MIN_ATTENDANCE || attendancePercentage > MAX_ATTENDANCE) {
            throw new IllegalArgumentException(
                    "Attendance percentage must be between 0 and 100, got: " + attendancePercentage);
        }
        if (attendancePercentage < CONDITIONAL_THRESHOLD) {
            return LeaveEligibilityTier.INELIGIBLE;
        }
        if (attendancePercentage < ELIGIBLE_THRESHOLD) {
            return LeaveEligibilityTier.CONDITIONAL;
        }
        return LeaveEligibilityTier.ELIGIBLE;
    }

    public LeaveEligibilityResponse evaluateLeaveRequest(String employeeId, int requestedDays) {
        if (employeeId == null || employeeId.isBlank()) {
            throw new IllegalArgumentException("Employee ID must not be blank");
        }
        if (requestedDays <= 0) {
            throw new IllegalArgumentException("Requested days must be greater than zero");
        }

        EmployeeLeaveRecord employee = repository.findByEmployeeId(employeeId.trim().toUpperCase())
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + employeeId));

        LeaveEligibilityTier tier = determineTier(employee.getAttendancePercentage());
        int balance = employee.getAvailableBalance();

        if (tier == LeaveEligibilityTier.INELIGIBLE) {
            return buildDecision(employee, tier, requestedDays, false, balance,
                    "Ineligible: attendance below 50% requires HR exception");
        }

        if (requestedDays > tier.getMaxDaysPerRequest()) {
            return buildDecision(employee, tier, requestedDays, false, balance,
                    "Rejected: conditional tier caps leave requests at " + tier.getMaxDaysPerRequest() + " days");
        }

        if (requestedDays > balance) {
            return buildDecision(employee, tier, requestedDays, false, balance,
                    "Rejected: insufficient leave balance (" + balance + " available, " + requestedDays + " requested)");
        }

        int remaining = balance - requestedDays;
        String reason = tier == LeaveEligibilityTier.CONDITIONAL
                ? "Conditionally eligible: requires manager and HR review"
                : "Eligible: standard manager approval";
        return buildDecision(employee, tier, requestedDays, true, remaining, reason);
    }

    private LeaveEligibilityResponse buildDecision(EmployeeLeaveRecord employee,
                                                   LeaveEligibilityTier tier,
                                                   int requestedDays,
                                                   boolean eligible,
                                                   int remainingBalance,
                                                   String reason) {
        return new LeaveEligibilityResponse(
                employee.getEmployeeId(),
                employee.getName(),
                employee.getAttendancePercentage(),
                tier,
                employee.getAvailableBalance(),
                requestedDays,
                eligible,
                remainingBalance,
                reason
        );
    }
}
