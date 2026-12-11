
package com.horizonhr.controller;

import com.horizonhr.dto.LeaveRequestDTO;
import com.horizonhr.enums.LeaveStatus;
import com.horizonhr.service.LeaveService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    public record LeaveApplication(
            String employeeId,
            LocalDate startDate,
            LocalDate endDate,
            String leaveType,
            String reason) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequestDTO applyForLeave(
            @RequestBody LeaveApplication application) {

        // Database column allows VARCHAR(20).
        String requestId = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 20);

        LeaveRequestDTO request = new LeaveRequestDTO(
                requestId,
                application.employeeId(),
                application.startDate(),
                application.endDate(),
                application.leaveType(),
                LeaveStatus.PENDING,
                application.reason()
        );

        return leaveService.applyForLeave(request);
    }

    @GetMapping
    public List<LeaveRequestDTO> getAllLeaveRequests() {
        return leaveService.getAllLeaveRequests();
    }
}
