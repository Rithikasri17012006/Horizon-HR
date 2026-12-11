
package com.horizonhr.repository;

import com.horizonhr.entity.LeaveRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequestEntity, String> {
}
