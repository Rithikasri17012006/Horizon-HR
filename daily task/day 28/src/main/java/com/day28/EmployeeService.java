
package com.day28;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public EmployeeResponse create(EmployeeRequest request) {

        if (repository.existsById(request.employeeId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Employee ID already exists");
        }

        if (repository.existsByEmail(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        validateManager(request.employeeId(), request.reportingManager());

        EmployeeEntity employee = new EmployeeEntity(
                request.employeeId(),
                request.name(),
                request.email(),
                request.department(),
                request.reportingManager(),
                request.role()
        );

        return EmployeeResponse.from(repository.save(employee));
    }

    public List<EmployeeResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    public EmployeeResponse getById(String id) {
        return EmployeeResponse.from(findEmployee(id));
    }

    @Transactional
    public EmployeeResponse update(String id, EmployeeRequest request) {

        EmployeeEntity employee = findEmployee(id);

        if (repository.existsByEmailAndEmployeeIdNot(
                request.email(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        validateManager(id, request.reportingManager());

        employee.update(
                request.name(),
                request.email(),
                request.department(),
                request.reportingManager(),
                request.role()
        );

        return EmployeeResponse.from(repository.save(employee));
    }

    public void delete(String id) {
        EmployeeEntity employee = findEmployee(id);
        repository.delete(employee);
    }

    public List<EmployeeResponse> search(
            String name, String department, String role) {

        return repository.search(name, department, role)
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    private EmployeeEntity findEmployee(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found: " + id));
    }

    private void validateManager(String employeeId, String managerId) {
        if (managerId == null || managerId.isBlank()) {
            return;
        }

        if (employeeId.equals(managerId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "An employee cannot be their own manager");
        }

        if (!repository.existsById(managerId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reporting manager does not exist");
        }
    }
}
