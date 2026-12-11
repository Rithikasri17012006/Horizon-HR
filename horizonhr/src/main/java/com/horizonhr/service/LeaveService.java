
package com.horizonhr.service;

import com.horizonhr.dto.LeaveRequestDTO;
import com.horizonhr.entity.LeaveRequestEntity;
import com.horizonhr.repository.EmployeeRepository;
import com.horizonhr.repository.LeaveRequestRepository;
import com.horizonhr.strategy.LeaveDayCalculator;

import java.util.List;

public class LeaveService {

    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveDayCalculator leaveDayCalculator;

    public LeaveService(
            EmployeeRepository employeeRepository,
            LeaveRequestRepository leaveRequestRepository,
            LeaveDayCalculator leaveDayCalculator) {
        this.employeeRepository = employeeRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveDayCalculator = leaveDayCalculator;
    }

    public LeaveRequestDTO applyForLeave(LeaveRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Leave request cannot be null");
        }

        employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found: " + request.employeeId()));

        if (leaveRequestRepository.existsById(request.requestId())) {
            throw new IllegalArgumentException(
                    "Duplicate leave request ID");
        }

        leaveDayCalculator.calculateDays(
                request.startDate(), request.endDate());

        LeaveRequestEntity entity = new LeaveRequestEntity(
                request.requestId(),
                request.employeeId(),
                request.startDate(),
                request.endDate(),
                request.leaveType(),
                request.status(),
                request.reason()
        );

        LeaveRequestEntity saved =
                leaveRequestRepository.save(entity);

        return toDTO(saved);
    }

    public List<LeaveRequestDTO> getAllLeaveRequests() {
        return leaveRequestRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public long calculateLeaveDays(LeaveRequestDTO request) {
        return leaveDayCalculator.calculateDays(
                request.startDate(), request.endDate());
    }

    private LeaveRequestDTO toDTO(LeaveRequestEntity entity) {
        return new LeaveRequestDTO(
                entity.getRequestId(),
                entity.getEmployeeId(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getLeaveType(),
                entity.getStatus(),
                entity.getReason()
        );
    }
}
