package com.horizonhr.service;

import com.horizonhr.dto.DepartmentSummaryDTO;
import com.horizonhr.dto.EmployeeRequest;
import com.horizonhr.dto.EmployeeResponse;
import com.horizonhr.entity.Employee;
import com.horizonhr.exception.DuplicateResourceException;
import com.horizonhr.exception.EmployeeNotFoundException;
import com.horizonhr.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Employee email already exists: " + request.email());
        }
        if (employeeRepository.existsByEmployeeCodeIgnoreCase(request.employeeCode())) {
            throw new DuplicateResourceException("Employee code already exists: " + request.employeeCode());
        }

        Employee employee = new Employee(
                request.employeeCode().trim().toUpperCase(),
                request.name().trim(),
                request.email().trim().toLowerCase(),
                request.department().trim(),
                request.role().trim().toUpperCase(),
                request.joiningDate(),
                request.active() == null || request.active()
        );
        return EmployeeResponse.fromEntity(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(EmployeeResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = findEntityById(id);
        return EmployeeResponse.fromEntity(employee);
    }

    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee existing = findEntityById(id);

        if (!existing.getEmail().equalsIgnoreCase(request.email())
                && employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Employee email already exists: " + request.email());
        }
        if (!existing.getEmployeeCode().equalsIgnoreCase(request.employeeCode())
                && employeeRepository.existsByEmployeeCodeIgnoreCase(request.employeeCode())) {
            throw new DuplicateResourceException("Employee code already exists: " + request.employeeCode());
        }

        existing.setEmployeeCode(request.employeeCode().trim().toUpperCase());
        existing.setName(request.name().trim());
        existing.setEmail(request.email().trim().toLowerCase());
        existing.setDepartment(request.department().trim());
        existing.setRole(request.role().trim().toUpperCase());
        existing.setJoiningDate(request.joiningDate());
        existing.setActive(request.active() == null ? existing.isActive() : request.active());

        return EmployeeResponse.fromEntity(employeeRepository.save(existing));
    }

    @Transactional
    public void deleteEmployee(Long id) {
        Employee existing = findEntityById(id);
        employeeRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchByName(String name) {
        return employeeRepository.findByNameContainingIgnoreCase(name.trim()).stream()
                .map(EmployeeResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getActiveEmployeesByDepartment(String department) {
        return employeeRepository.findActiveByDepartment(department.trim()).stream()
                .map(EmployeeResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DepartmentSummaryDTO> getActiveDepartmentSummary() {
        return employeeRepository.countActiveEmployeesByDepartment();
    }

    private Employee findEntityById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));
    }
}
