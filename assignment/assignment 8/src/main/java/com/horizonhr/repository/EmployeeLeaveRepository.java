package com.horizonhr.repository;

import com.horizonhr.entity.EmployeeLeaveRecord;

import java.util.Optional;

public interface EmployeeLeaveRepository {

    Optional<EmployeeLeaveRecord> findByEmployeeId(String employeeId);
}
