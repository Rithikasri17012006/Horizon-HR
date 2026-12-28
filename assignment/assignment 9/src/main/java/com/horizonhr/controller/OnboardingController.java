package com.horizonhr.controller;

import com.horizonhr.dto.EmployeeOnboardingRequest;
import com.horizonhr.dto.EmployeeResponse;
import com.horizonhr.dto.LoginRequest;
import com.horizonhr.dto.LoginResponse;
import com.horizonhr.service.OnboardingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/onboarding")
public class OnboardingController {

    private final OnboardingService onboardingService;

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @PostMapping("/employees")
    public ResponseEntity<EmployeeResponse> onboardEmployee(@Valid @RequestBody EmployeeOnboardingRequest request) {
        EmployeeResponse created = onboardingService.onboardEmployee(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{employeeCode}")
                .buildAndExpand(created.employeeCode())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(onboardingService.login(request));
    }

    @GetMapping("/employees/{employeeCode}")
    public ResponseEntity<EmployeeResponse> getEmployee(
            @PathVariable String employeeCode,
            @RequestParam(defaultValue = "false") boolean simulateFailure) {
        return ResponseEntity.ok(onboardingService.getEmployee(employeeCode, simulateFailure));
    }
}
