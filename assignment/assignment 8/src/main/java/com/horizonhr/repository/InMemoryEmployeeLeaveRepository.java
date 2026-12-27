package com.horizonhr.repository;

import com.horizonhr.entity.EmployeeLeaveRecord;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryEmployeeLeaveRepository implements EmployeeLeaveRepository {

    private final Map<String, EmployeeLeaveRecord> records = Map.of(
            "HHR-001", new EmployeeLeaveRecord("HHR-001", "Aarav Sharma", "Engineering", 15, 88),
            "HHR-002", new EmployeeLeaveRecord("HHR-002", "Priya Nair", "Human Resources", 10, 62),
            "HHR-003", new EmployeeLeaveRecord("HHR-003", "Vikram Rao", "Operations", 8, 40)
    );

    @Override
    public Optional<EmployeeLeaveRecord> findByEmployeeId(String employeeId) {
        if (employeeId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(records.get(employeeId.trim().toUpperCase()));
    }
}
