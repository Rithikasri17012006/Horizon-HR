package com.horizonhr.leave_service.service;

import com.horizonhr.leave_service.entity.LeaveRequest;
import com.horizonhr.leave_service.entity.LeaveBalance;
import com.horizonhr.leave_service.repository.LeaveRepository;
import com.horizonhr.leave_service.repository.LeaveBalanceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final LeaveBalanceRepository balanceRepository;

    public LeaveService(
            LeaveRepository leaveRepository,
            LeaveBalanceRepository balanceRepository) {

        this.leaveRepository = leaveRepository;
        this.balanceRepository = balanceRepository;
    }

    public boolean isValidLeave(LeaveRequest request) {
        return request.getEmployeeId() != null
                && request.getLeaveType() != null
                && request.getStartDate() != null
                && request.getEndDate() != null
                && request.getReason() != null
                && !request.getReason().isBlank()
                && !request.getStartDate().isBefore(LocalDate.now())
                && !request.getEndDate().isBefore(request.getStartDate());
    }

    public LeaveRequest saveLeave(LeaveRequest request) {
        request.setRequestId(null);
        request.setStatus("PENDING");
        request.setApprovalLevel(1);

        return leaveRepository.save(request);
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveRepository.findAll();
    }

    public List<LeaveRequest> getEmployeeLeaves(Long employeeId) {
        return leaveRepository.findByEmployeeId(employeeId);
    }

    public boolean isValidBalance(LeaveBalance balance) {
        return balance.getEmployeeId() != null
                && balance.getLeaveType() != null
                && balance.getTotalDays() >= 0
                && balance.getUsedDays() >= 0
                && balance.getUsedDays() <= balance.getTotalDays();
    }

    public LeaveBalance createBalance(LeaveBalance balance) {
        return balanceRepository.save(balance);
    }

    public List<LeaveBalance> getAllBalances() {
        return balanceRepository.findAll();
    }

    @Transactional
    public LeaveRequest approveLeave(
            Long id, Long managerId, String action) {

        LeaveRequest leave = leaveRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Leave not found"));

        if (!"PENDING".equals(leave.getStatus())) {
            throw new IllegalArgumentException(
                    "Leave is already processed");
        }

        if ("REJECT".equalsIgnoreCase(action)) {
            leave.setStatus("REJECTED");
            leave.setManagerId(managerId);
            return leaveRepository.save(leave);
        }

        if (!"APPROVE".equalsIgnoreCase(action)) {
            throw new IllegalArgumentException(
                    "Action must be APPROVE or REJECT");
        }

        if (leave.getApprovalLevel() == 1) {
            leave.setApprovalLevel(2);
            leave.setManagerId(managerId);
            return leaveRepository.save(leave);
        }

        if (leave.getApprovalLevel() != 2) {
            throw new IllegalArgumentException(
                    "Invalid approval level");
        }

        LeaveBalance balance = balanceRepository
                .findByEmployeeIdAndLeaveType(
                        leave.getEmployeeId(),
                        leave.getLeaveType())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Leave balance not found"));

        int leaveDays = (int) ChronoUnit.DAYS.between(
                leave.getStartDate(), leave.getEndDate()) + 1;

        if (balance.getUsedDays() + leaveDays >
                balance.getTotalDays()) {
            throw new IllegalArgumentException(
                    "Insufficient leave balance");
        }

        balance.setUsedDays(balance.getUsedDays() + leaveDays);
        balanceRepository.save(balance);

        leave.setStatus("APPROVED");
        leave.setManagerId(managerId);

        return leaveRepository.save(leave);
    }
}