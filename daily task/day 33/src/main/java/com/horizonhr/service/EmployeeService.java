package com.horizonhr.service;

import com.horizonhr.dto.EmployeeResponse;
import com.horizonhr.dto.PageResponse;
import com.horizonhr.dto.UpdateLeaveBalanceRequest;
import com.horizonhr.entity.Employee;
import com.horizonhr.exception.ResourceNotFoundException;
import com.horizonhr.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class EmployeeService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "employeeCode", "name", "email", "role", "leaveBalance");

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> getEmployeesPaged(int page, int size, String sortBy, String direction) {
        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "name";
        Sort.Direction sortDir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        int safeSize = Math.min(Math.max(size, 1), 50);
        int safePage = Math.max(page, 0);

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(sortDir, safeSort));
        Page<EmployeeResponse> result = employeeRepository.findAll(pageable).map(EmployeeResponse::fromEntity);
        return PageResponse.fromPage(result);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return EmployeeResponse.fromEntity(employee);
    }

    @Transactional
    public EmployeeResponse updateLeaveBalance(Long id, UpdateLeaveBalanceRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        // Guard against stale version sent by a client holding an older snapshot
        if (!employee.getVersion().equals(request.expectedVersion())) {
            throw new ObjectOptimisticLockingFailureException(Employee.class, id);
        }

        employee.setLeaveBalance(request.leaveBalance());
        Employee saved = employeeRepository.saveAndFlush(employee);
        return EmployeeResponse.fromEntity(saved);
    }
}
