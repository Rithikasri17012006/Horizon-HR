
package com.horizonhr.auth_service.controller;
import org.springframework.security.core.Authentication;
import com.horizonhr.auth_service.entity.Employee;
import com.horizonhr.auth_service.repository.EmployeeRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeRepository repository;

    public EmployeeController(EmployeeRepository repository) {
        this.repository = repository;
    }

    public record EmployeeResponse(
            Long id, String name, String email, String role) {}

    public record UpdateEmployeeRequest(String name, String role) {}

    @GetMapping
    public List<EmployeeResponse> getAll() {
        return repository.findAll().stream()
                .map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable Long id) {
        return toResponse(findEmployee(id));
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(
            @PathVariable Long id,
            @RequestBody UpdateEmployeeRequest request) {

        Employee employee = findEmployee(id);

        if (request.name() != null && !request.name().isBlank()) {
            employee.setName(request.name());
        }

        if (request.role() != null &&
                List.of("EMPLOYEE", "MANAGER", "ADMIN").contains(request.role())) {
            employee.setRole(request.role());
        }

        return toResponse(repository.save(employee));
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        repository.delete(findEmployee(id));
        return "Employee deleted successfully";
    }

    private Employee findEmployee(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getName(),
                employee.getEmail(), employee.getRole());
    }
    @GetMapping("/me")
public EmployeeResponse getCurrentEmployee(
        Authentication authentication) {

    Employee employee = repository.findByEmail(
            authentication.getName()
    ).orElseThrow(() ->
            new IllegalArgumentException("Employee not found"));

    return toResponse(employee);
}
}
