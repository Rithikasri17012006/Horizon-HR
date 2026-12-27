package com.horizonhr.controller;

import com.horizonhr.dto.EmployeeResponse;
import com.horizonhr.dto.PageResponse;
import com.horizonhr.dto.UpdateLeaveBalanceRequest;
import com.horizonhr.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<EmployeeResponse>> getEmployeesPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(employeeService.getEmployeesPaged(page, size, sortBy, direction));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @PutMapping("/{id}/leave-balance")
    public ResponseEntity<EmployeeResponse> updateLeaveBalance(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLeaveBalanceRequest request) {
        return ResponseEntity.ok(employeeService.updateLeaveBalance(id, request));
    }
}
