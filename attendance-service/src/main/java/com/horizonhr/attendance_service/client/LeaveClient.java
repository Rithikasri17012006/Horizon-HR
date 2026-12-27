package com.horizonhr.attendance_service.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class LeaveClient {

    private final RestClient client = RestClient.create(
            "http://localhost:8085"
    );

    public record LeaveResponse(
            String status,
            LocalDate startDate,
            LocalDate endDate
    ) {}

    public boolean hasApprovedLeave(
            Long employeeId,
            LocalDate date,
            String authorization) {

        LeaveResponse[] leaves = client.get()
                .uri("/api/v1/leaves/employee/{employeeId}", employeeId)
                .header("Authorization", authorization)
                .retrieve()
                .body(LeaveResponse[].class);

        if (leaves == null) {
            throw new IllegalStateException("Empty response from Leave Service");
        }

        for (LeaveResponse leave : leaves) {
            if ("APPROVED".equals(leave.status())
                    && !date.isBefore(leave.startDate())
                    && !date.isAfter(leave.endDate())) {
                return true;
            }
        }

        return false;
    }
}