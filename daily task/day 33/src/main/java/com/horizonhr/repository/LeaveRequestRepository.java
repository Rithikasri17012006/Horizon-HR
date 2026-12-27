package com.horizonhr.repository;

import com.horizonhr.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    @Query("SELECT lr FROM LeaveRequest lr JOIN FETCH lr.employee e JOIN FETCH e.department WHERE lr.id = :id")
    Optional<LeaveRequest> findByIdWithEmployee(@Param("id") Long id);
}
