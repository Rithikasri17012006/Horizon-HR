
package com.horizonhr.leave_service.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class EmployeeClient {

    private final RestClient client = RestClient.create(
            "http://localhost:8081"
    );

    public EmployeeResponse getCurrentEmployee(String authorization) {

        return client.get()
                .uri("/api/v1/employees/me")
                .header("Authorization", authorization)
                .retrieve()
                .body(EmployeeResponse.class);
    }

    public record EmployeeResponse(
            Long id,
            String name,
            String email,
            String role
    ) {}
}
