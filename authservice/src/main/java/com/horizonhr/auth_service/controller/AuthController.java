
package com.horizonhr.auth_service.controller;

import com.horizonhr.auth_service.entity.Employee;
import com.horizonhr.auth_service.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record RegisterRequest(
            @NotBlank String name,
            @Email @NotBlank String email,
            @NotBlank String password) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password) {}

    public record AuthResponse(
            String token, Long employeeId, String name, String email, String role) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        Employee employee = authService.register(
                request.name(), request.email(), request.password());

        return new AuthResponse(null, employee.getId(),
                employee.getName(), employee.getEmail(), employee.getRole());
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request.email(), request.password());

        Employee employee = authService.findByEmail(request.email());

        return new AuthResponse(token, employee.getId(),
                employee.getName(), employee.getEmail(), employee.getRole());
    }
}
