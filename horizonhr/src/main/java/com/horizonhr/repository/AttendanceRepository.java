
package com.horizonhr.repository;

import com.horizonhr.entity.AttendanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository
        extends JpaRepository<AttendanceEntity, String> {
}
