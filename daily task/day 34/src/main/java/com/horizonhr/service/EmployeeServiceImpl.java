package com.horizonhr.service;

import com.horizonhr.dto.EmployeeRequestDTO;
import com.horizonhr.dto.EmployeeResponseDTO;
import com.horizonhr.entity.Employee;
import com.horizonhr.exception.DuplicateEmailException;
import com.horizonhr.exception.EmployeeNotFoundException;
import com.horizonhr.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (employeeRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("An employee with email already exists: " + normalizedEmail);
        }

        Employee employee = new Employee(
                request.name().trim(),
                normalizedEmail,
                request.department().trim(),
                request.role().trim().toUpperCase(),
                request.joiningDate()
        );
        return EmployeeResponseDTO.fromEntity(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(EmployeeResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseDTO getEmployeeById(Long id) {
        return EmployeeResponseDTO.fromEntity(findOrThrow(id));
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request) {
        Employee existing = findOrThrow(id);
        String normalizedEmail = request.email().trim().toLowerCase();

        // Check uniqueness against OTHER employees only so updating the same employee keeps its own email
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateEmailException("An employee with email already exists: " + normalizedEmail);
        }

        existing.setName(request.name().trim());
        existing.setEmail(normalizedEmail);
        existing.setDepartment(request.department().trim());
        existing.setRole(request.role().trim().toUpperCase());
        existing.setJoiningDate(request.joiningDate());

        return EmployeeResponseDTO.fromEntity(employeeRepository.save(existing));
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee existing = findOrThrow(id);
        employeeRepository.delete(existing);
    }

    private Employee findOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));
    }
}
