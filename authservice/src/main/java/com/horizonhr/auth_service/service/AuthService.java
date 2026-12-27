
package com.horizonhr.auth_service.service;

import com.horizonhr.auth_service.entity.Employee;
import com.horizonhr.auth_service.repository.EmployeeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final EmployeeRepository repository;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(EmployeeRepository repository,
                       PasswordEncoder encoder,
                       JwtService jwtService) {
        this.repository = repository;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public Employee register(String name, String email, String password) {
        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        Employee employee = new Employee(
                name, email, encoder.encode(password), "ADMIN"
        );

        return repository.save(employee);
    }

    public String login(String email, String password) {
        Employee employee = repository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!encoder.matches(password, employee.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return jwtService.generateToken(employee.getEmail(), employee.getRole());
    }
    public Employee findByEmail(String email) {
    return repository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("Employee not found"));
}
}
