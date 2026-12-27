package com.horizonhr;

import com.horizonhr.entity.LeaveEligibilityTier;
import com.horizonhr.repository.InMemoryEmployeeLeaveRepository;
import com.horizonhr.service.LeaveEligibilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LeaveEligibilityServiceTest {

    private LeaveEligibilityService service;

    @BeforeEach
    void setUp() {
        service = new LeaveEligibilityService(new InMemoryEmployeeLeaveRepository());
    }

    @ParameterizedTest(name = "attendance={0}% -> tier={1}")
    @CsvSource({
            "0, INELIGIBLE",
            "49, INELIGIBLE",
            "50, CONDITIONAL",
            "74, CONDITIONAL",
            "75, ELIGIBLE",
            "100, ELIGIBLE"
    })
    @DisplayName("Boundary attendance percentages map to expected leave eligibility tiers")
    void determineTierHandlesBoundaryValues(int attendancePercentage, LeaveEligibilityTier expectedTier) {
        assertThat(service.determineTier(attendancePercentage)).isEqualTo(expectedTier);
    }

    @ParameterizedTest(name = "invalid attendance={0}% throws IllegalArgumentException")
    @ValueSource(ints = {-100, -1, 101, 150})
    void determineTierRejectsOutOfRangeValues(int invalidPercentage) {
        assertThatThrownBy(() -> service.determineTier(invalidPercentage))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("between 0 and 100");
    }

    @ParameterizedTest(name = "invalid requestedDays={0} throws IllegalArgumentException")
    @ValueSource(ints = {0, -1, -5})
    void evaluateRejectsNonPositiveRequestedDays(int requestedDays) {
        assertThatThrownBy(() -> service.evaluateLeaveRequest("HHR-001", requestedDays))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("greater than zero");
    }

    @Test
    void evaluateRejectsNullOrBlankEmployeeId() {
        assertThatThrownBy(() -> service.evaluateLeaveRequest(null, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be blank");

        assertThatThrownBy(() -> service.evaluateLeaveRequest("   ", 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be blank");
    }
}
