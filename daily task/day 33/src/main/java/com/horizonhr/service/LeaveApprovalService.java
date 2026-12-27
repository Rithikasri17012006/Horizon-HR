package com.horizonhr.service;

import com.horizonhr.dto.LeaveRequestResponse;
import com.horizonhr.entity.Employee;
import com.horizonhr.entity.LeaveRequest;
import com.horizonhr.entity.LeaveStatus;
import com.horizonhr.exception.LeaveApprovalException;
import com.horizonhr.exception.ResourceNotFoundException;
import com.horizonhr.repository.EmployeeRepository;
import com.horizonhr.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeaveApprovalService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    public LeaveApprovalService(LeaveRequestRepository leaveRequestRepository,
                                EmployeeRepository employeeRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllLeaveRequests() {
        return leaveRequestRepository.findAll().stream()
                .map(LeaveRequestResponse::fromEntity)
                .toList();
    }

    /**
     * Transactional leave approval (HorizonHR equivalent of a borrow operation).
     * Deducts days from employee leaveBalance and marks the leave request APPROVED atomically.
     * If any step fails after flushing the balance deduction, Spring rolls back the entire transaction.
     */
    @Transactional
    public LeaveRequestResponse approveLeave(Long leaveRequestId, boolean simulateFailure) {
        LeaveRequest leaveRequest = leaveRequestRepository.findByIdWithEmployee(leaveRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveRequestId));

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new LeaveApprovalException("Only PENDING leave requests can be approved. Current status: " + leaveRequest.getStatus());
        }

        Employee employee = leaveRequest.getEmployee();
        if (employee.getLeaveBalance() < leaveRequest.getDaysRequested()) {
            throw new LeaveApprovalException(
                    "Insufficient leave balance. Available: " + employee.getLeaveBalance()
                            + ", Requested: " + leaveRequest.getDaysRequested());
        }

        // Step 1: Deduct balance and flush immediately to DB within the current transaction
        employee.setLeaveBalance(employee.getLeaveBalance() - leaveRequest.getDaysRequested());
        employeeRepository.saveAndFlush(employee);

        // Step 2: Simulate a downstream failure (e.g. notification/audit write failure)
        if (simulateFailure) {
            throw new IllegalStateException("Simulated failure after deducting leave balance — triggering rollback");
        }

        // Step 3: Mark leave request approved
        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequest.setApprovedAt(LocalDateTime.now());
        LeaveRequest saved = leaveRequestRepository.saveAndFlush(leaveRequest);

        return LeaveRequestResponse.fromEntity(saved);
    }
}
