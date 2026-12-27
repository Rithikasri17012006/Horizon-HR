package com.horizonhr;

import com.horizonhr.dto.LeaveEligibilityResponse;
import com.horizonhr.entity.EmployeeLeaveRecord;
import com.horizonhr.entity.LeaveEligibilityTier;
import com.horizonhr.exception.EmployeeNotFoundException;
import com.horizonhr.repository.EmployeeLeaveRepository;
import com.horizonhr.service.LeaveEligibilityService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveEligibilityServiceMockitoTest {

    @Mock
    private EmployeeLeaveRepository repository;

    @InjectMocks
    private LeaveEligibilityService service;

    @Test
    void eligibleEmployeeReceivesApprovalAndUpdatedRemainingBalance() {
        EmployeeLeaveRecord record = new EmployeeLeaveRecord("HHR-010", "Meera Krishnan", "Finance", 12, 85);
        when(repository.findByEmployeeId("HHR-010")).thenReturn(Optional.of(record));

        LeaveEligibilityResponse result = service.evaluateLeaveRequest("hhr-010", 4);

        assertThat(result.eligible()).isTrue();
        assertThat(result.tier()).isEqualTo(LeaveEligibilityTier.ELIGIBLE);
        assertThat(result.remainingBalanceIfApproved()).isEqualTo(8);
        assertThat(result.decisionReason()).contains("standard manager approval");
        verify(repository, times(1)).findByEmployeeId("HHR-010");
    }

    @Test
    void conditionalEmployeeWithinCapIsConditionallyEligible() {
        EmployeeLeaveRecord record = new EmployeeLeaveRecord("HHR-011", "Karthik Menon", "HR", 10, 60);
        when(repository.findByEmployeeId("HHR-011")).thenReturn(Optional.of(record));

        LeaveEligibilityResponse result = service.evaluateLeaveRequest("HHR-011", 5);

        assertThat(result.eligible()).isTrue();
        assertThat(result.tier()).isEqualTo(LeaveEligibilityTier.CONDITIONAL);
        assertThat(result.remainingBalanceIfApproved()).isEqualTo(5);
        assertThat(result.decisionReason()).contains("manager and HR review");
        verify(repository, times(1)).findByEmployeeId("HHR-011");
    }

    @Test
    void conditionalEmployeeExceedingFiveDayCapIsRejected() {
        EmployeeLeaveRecord record = new EmployeeLeaveRecord("HHR-012", "Neha Kulkarni", "HR", 10, 74);
        when(repository.findByEmployeeId("HHR-012")).thenReturn(Optional.of(record));

        LeaveEligibilityResponse result = service.evaluateLeaveRequest("HHR-012", 6);

        assertThat(result.eligible()).isFalse();
        assertThat(result.tier()).isEqualTo(LeaveEligibilityTier.CONDITIONAL);
        assertThat(result.remainingBalanceIfApproved()).isEqualTo(10);
        assertThat(result.decisionReason()).contains("caps leave requests at 5 days");
        verify(repository, times(1)).findByEmployeeId("HHR-012");
    }

    @Test
    void ineligibleEmployeeBelowFiftyPercentIsRejected() {
        EmployeeLeaveRecord record = new EmployeeLeaveRecord("HHR-013", "Rohan Verma", "Ops", 12, 49);
        when(repository.findByEmployeeId("HHR-013")).thenReturn(Optional.of(record));

        LeaveEligibilityResponse result = service.evaluateLeaveRequest("HHR-013", 1);

        assertThat(result.eligible()).isFalse();
        assertThat(result.tier()).isEqualTo(LeaveEligibilityTier.INELIGIBLE);
        assertThat(result.remainingBalanceIfApproved()).isEqualTo(12);
        verify(repository, times(1)).findByEmployeeId("HHR-013");
    }

    @Test
    void insufficientBalanceIsRejected() {
        EmployeeLeaveRecord record = new EmployeeLeaveRecord("HHR-014", "Ananya Iyer", "Admin", 3, 92);
        when(repository.findByEmployeeId("HHR-014")).thenReturn(Optional.of(record));

        LeaveEligibilityResponse result = service.evaluateLeaveRequest("HHR-014", 5);

        assertThat(result.eligible()).isFalse();
        assertThat(result.decisionReason()).contains("insufficient leave balance");
        assertThat(result.remainingBalanceIfApproved()).isEqualTo(3);
        verify(repository, times(1)).findByEmployeeId("HHR-014");
    }

    @Test
    void missingEmployeeThrowsEmployeeNotFoundException() {
        when(repository.findByEmployeeId("HHR-999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.evaluateLeaveRequest("HHR-999", 2))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("HHR-999");

        verify(repository, times(1)).findByEmployeeId("HHR-999");
    }

    @Test
    void invalidRequestedDaysDoesNotQueryRepository() {
        assertThatThrownBy(() -> service.evaluateLeaveRequest("HHR-010", 0))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).findByEmployeeId("HHR-010");
    }
}
