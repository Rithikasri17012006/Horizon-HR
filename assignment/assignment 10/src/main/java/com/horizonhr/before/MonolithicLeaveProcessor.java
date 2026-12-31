package com.horizonhr.before;

import com.horizonhr.model.LeaveRequest;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BEFORE REFACTORING — Intentional Single Responsibility Principle (SRP) Violation Example.
 *
 * This single class has THREE unrelated reasons to change:
 *   1. Validation rules change (dates, required fields, leave balance rules).
 *   2. Database persistence changes (schema, JDBC/JPA, storage engine).
 *   3. Email notification changes (SMTP provider, message template, Slack/SMS channel).
 *
 * In addition, the day-count formula is hard-coded (calendar days only) and dependencies
 * cannot be mocked or swapped in unit tests.
 *
 * See com.horizonhr.service.LeaveApplicationService for the refactored design.
 */
public class MonolithicLeaveProcessor {

    private final Map<String, LeaveRequest> fakeDatabase = new ConcurrentHashMap<>();
    private final List<String> sentEmails = new ArrayList<>();

    public int processLeave(LeaveRequest request, int availableBalance) {
        // Responsibility 1: Input & business validation
        if (request == null || request.employeeId() == null || request.employeeId().isBlank()) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (request.startDate() == null || request.endDate() == null || request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("Invalid leave date range");
        }
        if (request.reason() == null || request.reason().isBlank()) {
            throw new IllegalArgumentException("Reason is required");
        }

        // Hard-coded calculation (cannot swap algorithm without editing this class)
        int days = (int) ChronoUnit.DAYS.between(request.startDate(), request.endDate()) + 1;
        if (days > availableBalance) {
            throw new IllegalArgumentException("Insufficient leave balance");
        }

        // Responsibility 2: Database access
        fakeDatabase.put(request.requestId(), request);

        // Responsibility 3: Email formatting & sending
        String emailMessage = "To: " + request.employeeEmail()
                + " | Subject: Leave submitted (" + request.requestId() + ", " + days + " day(s))";
        sentEmails.add(emailMessage);

        return days;
    }

    public int storedCount() {
        return fakeDatabase.size();
    }

    public List<String> getSentEmails() {
        return List.copyOf(sentEmails);
    }
}
