package com.horizonhr.leave_service.repository;

import com.horizonhr.leave_service.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HolidayRepository
        extends JpaRepository<Holiday, String> {
}