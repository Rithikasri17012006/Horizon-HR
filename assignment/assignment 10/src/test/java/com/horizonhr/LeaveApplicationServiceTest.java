package com.horizonhr;

import com.horizonhr.before.MonolithicLeaveProcessor;
import com.horizonhr.model.LeaveRequest;
import com.horizonhr.model.LeaveSubmissionResult;
import com.horizonhr.notification.EmailNotificationSender;
import com.horizonhr.notification.NotificationSender;
import com.horizonhr.repository.InMemoryLeaveRequestRepository;
import com.horizonhr.repository.LeaveRequestRepository;
import com.horizonhr.service.LeaveApplicationService;
import com.horizonhr.strategy.BusinessDayCalculationStrategy;
import com.horizonhr.strategy.CalendarDayCalculationStrategy;
import com.horizonhr.validator.LeaveRequestValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LeaveApplicationServiceTest {

    // Fri 2027-01-08 to Mon 2027-01-11 => 4 calendar days, 2 business days (Sat/Sun excluded)
    private static final LeaveRequest WEEKEND_SPAN_REQUEST = new LeaveRequest(
            "LR-101",
            "HHR-001",
            "aarav.sharma@horizonhr.com",
            LocalDate.of(2027, 1, 8),
            LocalDate.of(2027, 1, 11),
            "ANNUAL",
            "Long weekend travel"
    );

    @Mock
    private LeaveRequestRepository mockRepository;

    @Mock
    private NotificationSender mockSender;

    @Test
    void calendarDayStrategyCountsWeekendsInclusively() {
        CalendarDayCalculationStrategy strategy = new CalendarDayCalculationStrategy();
        assertEquals(4, strategy.calculateDays(WEEKEND_SPAN_REQUEST.startDate(), WEEKEND_SPAN_REQUEST.endDate()));
        assertEquals("CALENDAR_DAYS", strategy.getStrategyName());
    }

    @Test
    void businessDayStrategyExcludesSaturdayAndSunday() {
        BusinessDayCalculationStrategy strategy = new BusinessDayCalculationStrategy();
        assertEquals(2, strategy.calculateDays(WEEKEND_SPAN_REQUEST.startDate(), WEEKEND_SPAN_REQUEST.endDate()));
        assertEquals("BUSINESS_DAYS", strategy.getStrategyName());
    }

    @Test
    void constructorInjectedStrategiesAreInterchangeableWithoutChangingService() {
        LeaveRequestValidator validator = new LeaveRequestValidator();
        InMemoryLeaveRequestRepository repository = new InMemoryLeaveRequestRepository();
        EmailNotificationSender emailSender = new EmailNotificationSender();

        LeaveApplicationService calendarService = new LeaveApplicationService(
                validator, repository, emailSender, new CalendarDayCalculationStrategy());
        LeaveApplicationService businessService = new LeaveApplicationService(
                validator, repository, emailSender, new BusinessDayCalculationStrategy());

        LeaveSubmissionResult calendarResult = calendarService.submitLeave(WEEKEND_SPAN_REQUEST, 10);
        LeaveSubmissionResult businessResult = businessService.submitLeave(WEEKEND_SPAN_REQUEST, 10);

        assertEquals(4, calendarResult.calculatedDays());
        assertEquals("CALENDAR_DAYS", calendarResult.calculationStrategy());
        assertEquals(2, businessResult.calculatedDays());
        assertEquals("BUSINESS_DAYS", businessResult.calculationStrategy());
        assertTrue(repository.findById("LR-101").isPresent());
        assertEquals(2, emailSender.getSentMessages().size());
    }

    @Test
    void refactoredServiceMatchesOriginalCalendarBehaviorOnValidRequest() {
        MonolithicLeaveProcessor legacy = new MonolithicLeaveProcessor();
        int legacyDays = legacy.processLeave(WEEKEND_SPAN_REQUEST, 10);

        LeaveApplicationService refactored = new LeaveApplicationService(
                new LeaveRequestValidator(),
                new InMemoryLeaveRequestRepository(),
                new EmailNotificationSender(),
                new CalendarDayCalculationStrategy()
        );
        LeaveSubmissionResult result = refactored.submitLeave(WEEKEND_SPAN_REQUEST, 10);

        assertEquals(legacyDays, result.calculatedDays());
        assertEquals(1, legacy.storedCount());
        assertEquals(1, legacy.getSentEmails().size());
    }

    @Test
    void mocksVerifyRepositoryAndNotificationAreCalledOnlyWhenValidationPasses() {
        LeaveApplicationService service = new LeaveApplicationService(
                new LeaveRequestValidator(), mockRepository, mockSender, new BusinessDayCalculationStrategy());

        service.submitLeave(WEEKEND_SPAN_REQUEST, 5);
        verify(mockRepository, times(1)).save(WEEKEND_SPAN_REQUEST);
        verify(mockSender, times(1)).send(
                WEEKEND_SPAN_REQUEST.employeeEmail(),
                "HorizonHR Leave Submitted: LR-101",
                "Your ANNUAL leave request for 2 day(s) is PENDING approval."
        );
    }

    @Test
    void invalidRequestPreventsPersistenceAndNotification() {
        LeaveRequest invalid = new LeaveRequest(
                "LR-102", "", "invalid-email",
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 8),
                "ANNUAL", ""
        );
        LeaveApplicationService service = new LeaveApplicationService(
                new LeaveRequestValidator(), mockRepository, mockSender, new BusinessDayCalculationStrategy());

        assertThrows(IllegalArgumentException.class, () -> service.submitLeave(invalid, 10));
        verify(mockRepository, never()).save(any());
        verify(mockSender, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void insufficientBalancePreventsPersistenceAndNotification() {
        LeaveApplicationService service = new LeaveApplicationService(
                new LeaveRequestValidator(), mockRepository, mockSender, new CalendarDayCalculationStrategy());

        assertThrows(IllegalArgumentException.class, () -> service.submitLeave(WEEKEND_SPAN_REQUEST, 3));
        verify(mockRepository, never()).save(any());
        verify(mockSender, never()).send(anyString(), anyString(), anyString());
    }
}
