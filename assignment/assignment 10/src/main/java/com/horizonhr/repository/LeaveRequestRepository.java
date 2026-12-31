package com.horizonhr.repository;

import com.horizonhr.model.LeaveRequest;

import java.util.Optional;

/**
 * Repository abstraction decoupling business logic from storage implementation.
 */
public interface LeaveRequestRepository {

    LeaveRequest save(LeaveRequest request);

    Optional<LeaveRequest> findById(String requestId);
}
