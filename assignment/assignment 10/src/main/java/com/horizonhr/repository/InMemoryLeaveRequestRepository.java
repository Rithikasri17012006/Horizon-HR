package com.horizonhr.repository;

import com.horizonhr.model.LeaveRequest;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Single Responsibility: Persist and retrieve leave requests (in-memory demo implementation).
 * Can be replaced with a JPA/PostgreSQL implementation without modifying LeaveApplicationService.
 */
public class InMemoryLeaveRequestRepository implements LeaveRequestRepository {

    private final Map<String, LeaveRequest> storage = new ConcurrentHashMap<>();

    @Override
    public LeaveRequest save(LeaveRequest request) {
        storage.put(request.requestId(), request);
        return request;
    }

    @Override
    public Optional<LeaveRequest> findById(String requestId) {
        return Optional.ofNullable(storage.get(requestId));
    }
}
