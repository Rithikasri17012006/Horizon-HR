package com.horizonhr.leave_service.controller;

import com.horizonhr.leave_service.entity.LeaveRequest;
import com.horizonhr.leave_service.entity.LeaveBalance;

import com.horizonhr.leave_service.client.EmployeeClient;
import com.horizonhr.leave_service.service.LeaveService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.horizonhr.leave_service.service.LeaveService;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
@RestController
@RequestMapping("/api/v1/leaves")
public class LeaveController {

   private final LeaveService leaveService;
private final EmployeeClient employeeClient;

public LeaveController(
        LeaveService leaveService,
        EmployeeClient employeeClient) {

    this.leaveService = leaveService;
    this.employeeClient = employeeClient;
}

    @PostMapping
    public ResponseEntity<?> applyLeave(
            @RequestBody LeaveRequest request,
            @RequestHeader("Authorization") String authorization) {

        if (request.getEmployeeId() == null ||
            request.getLeaveType() == null ||
            request.getStartDate() == null ||
            request.getEndDate() == null ||
            request.getReason() == null ||
            request.getReason().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("All leave details are required");
        }

        if (request.getEndDate().isBefore(request.getStartDate()) ||
            request.getStartDate().isBefore(LocalDate.now())) {

            return ResponseEntity.badRequest()
                    .body("Invalid leave dates");
        }

        // Verify employee through Auth Service
    try {
    EmployeeClient.EmployeeResponse employee =
            employeeClient.getCurrentEmployee(authorization);

    if (!employee.id().equals(request.getEmployeeId())) {
        return ResponseEntity.status(403)
                .body("You cannot apply leave for another employee");
    }

} catch (HttpClientErrorException ex) {
    return ResponseEntity.status(502)
            .body("Employee verification failed. Auth Service returned "
                    + ex.getStatusCode().value());

} catch (ResourceAccessException ex) {
    return ResponseEntity.status(503)
            .body("Auth Service is unavailable");
}

        return ResponseEntity.status(201)
        .body(leaveService.saveLeave(request));
    }

    @GetMapping
public List<LeaveRequest> getAllLeaves() {
    return leaveService.getAllLeaves();
}

@GetMapping("/employee/{employeeId}")
public List<LeaveRequest> getEmployeeLeaves(
        @PathVariable Long employeeId) {

    return leaveService.getEmployeeLeaves(employeeId);
}

@PostMapping("/balance")
public ResponseEntity<?> createBalance(
        @RequestBody LeaveBalance balance) {

    if (!leaveService.isValidBalance(balance)) {
        return ResponseEntity.badRequest()
                .body("Invalid leave balance");
    }

    return ResponseEntity.status(201)
            .body(leaveService.createBalance(balance));
}

@GetMapping("/balance")
public List<LeaveBalance> getAllBalances() {
    return leaveService.getAllBalances();
}

@PutMapping("/{id}/approve")
public ResponseEntity<?> approveLeave(
        @PathVariable Long id,
        @RequestParam Long managerId,
        @RequestParam String action) {

    try {
        return ResponseEntity.ok(
                leaveService.approveLeave(id, managerId, action));
    } catch (IllegalArgumentException ex) {
        if ("Leave not found".equals(ex.getMessage())) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.badRequest()
                .body(ex.getMessage());
    }
}

    }
