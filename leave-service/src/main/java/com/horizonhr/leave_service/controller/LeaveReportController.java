package com.horizonhr.leave_service.controller;

import com.horizonhr.leave_service.repository.LeaveRepository;
import com.horizonhr.leave_service.repository.LeaveBalanceRepository;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/reports")
public class LeaveReportController {

    private final LeaveRepository leaveRepository;
    private final LeaveBalanceRepository balanceRepository;

    public LeaveReportController(
            LeaveRepository leaveRepository,
            LeaveBalanceRepository balanceRepository) {
        this.leaveRepository = leaveRepository;
        this.balanceRepository = balanceRepository;
    }

    @GetMapping("/leave-summary")
    public Map<String, Long> getLeaveSummary() {
        return leaveRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        leave -> leave.getStatus(),
                        Collectors.counting()
                ));
    }

    @GetMapping("/employee/{employeeId}")
    public Map<String, Object> getEmployeeReport(
            @PathVariable Long employeeId) {

        var leaves = leaveRepository.findByEmployeeId(employeeId);

        var balances = balanceRepository.findAll()
                .stream()
                .filter(b -> employeeId.equals(b.getEmployeeId()))
                .toList();

        return Map.of(
                "employeeId", employeeId,
                "totalRequests", leaves.size(),
                "leaveRequests", leaves,
                "balances", balances
        );
    }
}