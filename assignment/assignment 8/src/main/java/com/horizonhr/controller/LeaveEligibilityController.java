package com.horizonhr.controller;

import com.horizonhr.dto.LeaveEligibilityRequest;
import com.horizonhr.dto.LeaveEligibilityResponse;
import com.horizonhr.dto.TierResponse;
import com.horizonhr.entity.LeaveEligibilityTier;
import com.horizonhr.service.LeaveEligibilityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leave-eligibility")
public class LeaveEligibilityController {

    private final LeaveEligibilityService leaveEligibilityService;

    public LeaveEligibilityController(LeaveEligibilityService leaveEligibilityService) {
        this.leaveEligibilityService = leaveEligibilityService;
    }

    @GetMapping("/tier")
    public ResponseEntity<TierResponse> getTier(@RequestParam int attendancePercentage) {
        LeaveEligibilityTier tier = leaveEligibilityService.determineTier(attendancePercentage);
        TierResponse response = new TierResponse(
                attendancePercentage,
                tier,
                tier == LeaveEligibilityTier.ELIGIBLE ? -1 : tier.getMaxDaysPerRequest(),
                tier.getDescription()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/evaluate")
    public ResponseEntity<LeaveEligibilityResponse> evaluate(@Valid @RequestBody LeaveEligibilityRequest request) {
        LeaveEligibilityResponse response = leaveEligibilityService.evaluateLeaveRequest(
                request.employeeId(), request.requestedDays());
        return ResponseEntity.ok(response);
    }
}
