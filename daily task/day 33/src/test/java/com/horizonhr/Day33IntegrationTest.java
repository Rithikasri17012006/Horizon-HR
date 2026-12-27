package com.horizonhr;

import com.horizonhr.dto.EmployeeResponse;
import com.horizonhr.dto.PageResponse;
import com.horizonhr.dto.QueryDemoResponse;
import com.horizonhr.dto.UpdateLeaveBalanceRequest;
import com.horizonhr.entity.Employee;
import com.horizonhr.entity.LeaveRequest;
import com.horizonhr.entity.LeaveStatus;
import com.horizonhr.exception.LeaveApprovalException;
import com.horizonhr.repository.EmployeeRepository;
import com.horizonhr.repository.LeaveRequestRepository;
import com.horizonhr.service.DepartmentService;
import com.horizonhr.service.EmployeeService;
import com.horizonhr.service.LeaveApprovalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Day33IntegrationTest {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private LeaveApprovalService leaveApprovalService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void paginationAndSortingReturnsExpectedPage() {
        PageResponse<EmployeeResponse> page0 = employeeService.getEmployeesPaged(0, 3, "name", "asc");

        assertThat(page0.totalElements()).isEqualTo(8);
        assertThat(page0.totalPages()).isEqualTo(3);
        assertThat(page0.content()).hasSize(3);
        assertThat(page0.first()).isTrue();
        assertThat(page0.last()).isFalse();
        assertThat(page0.content()).extracting(EmployeeResponse::name)
                .containsExactly("Aarav Sharma", "Ananya Iyer", "Karthik Menon");
    }

    @Test
    void fetchJoinFixesNPlusOneQueryProblem() {
        QueryDemoResponse nPlusOne = departmentService.loadDepartmentsWithNPlusOne();
        QueryDemoResponse fetchJoin = departmentService.loadDepartmentsWithFetchJoin();

        // 4 departments => N+1 executes 1 (departments) + 4 (lazy employees) = 5 SELECTs
        assertThat(nPlusOne.departmentCount()).isEqualTo(4);
        assertThat(nPlusOne.sqlStatementsExecuted()).isEqualTo(5L);

        // Fetch join loads all 4 departments and their employees in exactly 1 SELECT
        assertThat(fetchJoin.departmentCount()).isEqualTo(4);
        assertThat(fetchJoin.sqlStatementsExecuted()).isEqualTo(1L);
        assertThat(fetchJoin.sqlStatementsExecuted()).isLessThan(nPlusOne.sqlStatementsExecuted());
    }

    @Test
    void leaveApprovalCommitsBalanceDeductionAndApprovedStatus() {
        leaveApprovalService.approveLeave(1L, false);

        Employee priya = employeeRepository.findById(2L).orElseThrow();
        LeaveRequest request = leaveRequestRepository.findById(1L).orElseThrow();

        assertThat(priya.getLeaveBalance()).isEqualTo(9); // 12 - 3
        assertThat(request.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(request.getApprovedAt()).isNotNull();
    }

    @Test
    void leaveApprovalRollsBackWhenFailureOccursAfterBalanceFlush() {
        assertThatThrownBy(() -> leaveApprovalService.approveLeave(2L, true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("triggering rollback");

        Employee vikram = employeeRepository.findById(3L).orElseThrow();
        LeaveRequest request = leaveRequestRepository.findById(2L).orElseThrow();

        // Verify both employee leave balance and leave status were rolled back
        assertThat(vikram.getLeaveBalance()).isEqualTo(10);
        assertThat(request.getStatus()).isEqualTo(LeaveStatus.PENDING);
        assertThat(request.getApprovedAt()).isNull();
    }

    @Test
    void leaveApprovalRejectsInsufficientBalance() {
        assertThatThrownBy(() -> leaveApprovalService.approveLeave(3L, false))
                .isInstanceOf(LeaveApprovalException.class)
                .hasMessageContaining("Insufficient leave balance");

        Employee neha = employeeRepository.findById(5L).orElseThrow();
        assertThat(neha.getLeaveBalance()).isEqualTo(9);
    }

    @Test
    void optimisticLockDetectsConcurrentUpdateConflict() {
        // Load two detached snapshots of the same employee (both at version 0)
        Employee tx1Copy = transactionTemplate.execute(status -> employeeRepository.findById(1L).orElseThrow());
        Employee tx2Copy = transactionTemplate.execute(status -> employeeRepository.findById(1L).orElseThrow());
        assertThat(tx1Copy.getVersion()).isEqualTo(0L);
        assertThat(tx2Copy.getVersion()).isEqualTo(0L);

        // Transaction 1 commits first, incrementing version from 0 -> 1
        transactionTemplate.executeWithoutResult(status -> {
            tx1Copy.setLeaveBalance(15);
            employeeRepository.saveAndFlush(tx1Copy);
        });

        // Transaction 2 tries to save its stale version 0 snapshot -> optimistic lock conflict!
        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
            tx2Copy.setLeaveBalance(14);
            employeeRepository.saveAndFlush(tx2Copy);
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void serviceEndpointRejectsStaleExpectedVersion() {
        EmployeeResponse updated = employeeService.updateLeaveBalance(1L, new UpdateLeaveBalanceRequest(17, 0L));
        assertThat(updated.version()).isEqualTo(1L);
        assertThat(updated.leaveBalance()).isEqualTo(17);

        assertThatThrownBy(() -> employeeService.updateLeaveBalance(1L, new UpdateLeaveBalanceRequest(12, 0L)))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
