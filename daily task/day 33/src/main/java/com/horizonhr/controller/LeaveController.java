package com.horizonhr.controller;

import com.horizonhr.dto.LeaveRequestResponse;
import com.horizonhr.service.LeaveApprovalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveApprovalService leaveApprovalService;

    public LeaveController(LeaveApprovalService leaveApprovalService) {
        this.leaveApprovalService = leaveApprovalService;
    }

    @GetMapping
    public ResponseEntity<List<LeaveRequestResponse>> getAllLeaveRequests() {
        return ResponseEntity.ok(leaveApprovalService.getAllLeaveRequests());
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<LeaveRequestResponse> approveLeave(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean simulateFailure) {
        return ResponseEntity.ok(leaveApprovalService.approveLeave(id, simulateFailure));
    }
}
