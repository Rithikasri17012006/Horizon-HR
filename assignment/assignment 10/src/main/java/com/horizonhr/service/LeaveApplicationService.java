package com.horizonhr.service;

import com.horizonhr.model.LeaveRequest;
import com.horizonhr.model.LeaveSubmissionResult;
import com.horizonhr.notification.NotificationSender;
import com.horizonhr.repository.LeaveRequestRepository;
import com.horizonhr.strategy.LeaveDayCalculationStrategy;
import com.horizonhr.validator.LeaveRequestValidator;

/**
 * AFTER REFACTORING — Coordinates leave submission cleanly via constructor injection.
 *
 * Depends on abstractions (LeaveRequestRepository, NotificationSender, LeaveDayCalculationStrategy)
 * rather than concrete classes, so storage, notification channel, and day-calculation rules
 * can all be swapped or mocked without changing this service.
 */
public class LeaveApplicationService {

    private final LeaveRequestValidator validator;
    private final LeaveRequestRepository repository;
    private final NotificationSender notificationSender;
    private final LeaveDayCalculationStrategy calculationStrategy;

    public LeaveApplicationService(LeaveRequestValidator validator,
                                   LeaveRequestRepository repository,
                                   NotificationSender notificationSender,
                                   LeaveDayCalculationStrategy calculationStrategy) {
        this.validator = validator;
        this.repository = repository;
        this.notificationSender = notificationSender;
        this.calculationStrategy = calculationStrategy;
    }

    public LeaveSubmissionResult submitLeave(LeaveRequest request, int availableBalance) {
        validator.validateRequest(request);

        int days = calculationStrategy.calculateDays(request.startDate(), request.endDate());
        validator.validateBalance(days, availableBalance);

        repository.save(request);

        String subject = "HorizonHR Leave Submitted: " + request.requestId();
        String body = "Your " + request.leaveType() + " leave request for " + days + " day(s) is PENDING approval.";
        notificationSender.send(request.employeeEmail(), subject, body);

        return new LeaveSubmissionResult(
                request.requestId(),
                request.employeeId(),
                days,
                "PENDING",
                calculationStrategy.getStrategyName(),
                true
        );
    }
}
