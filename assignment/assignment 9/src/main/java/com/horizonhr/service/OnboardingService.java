package com.horizonhr.service;

import com.horizonhr.dto.EmployeeOnboardingRequest;
import com.horizonhr.dto.EmployeeResponse;
import com.horizonhr.dto.LoginRequest;
import com.horizonhr.dto.LoginResponse;
import com.horizonhr.exception.AuthenticationFailedException;
import com.horizonhr.exception.ResourceNotFoundException;
import com.horizonhr.exception.ServiceFailureException;
import com.horizonhr.logging.LogSanitizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OnboardingService {

    private static final Logger log = LoggerFactory.getLogger(OnboardingService.class);
    private static final long TOKEN_TTL_SECONDS = 3600L;

    private final Map<String, StoredEmployee> employeesByCode = new ConcurrentHashMap<>();
    private final Map<String, String> employeeCodeByEmail = new ConcurrentHashMap<>();

    public OnboardingService() {
        // Seed one non-sensitive demo record using a hashed password (no plaintext secret stored)
        String demoEmail = "aarav.sharma@horizonhr.com";
        String demoHash = sha256(System.getenv().getOrDefault("HORIZONHR_DEMO_CREDENTIAL", "demo-only-not-for-prod"));
        employeesByCode.put("HHR-001", new StoredEmployee("HHR-001", "Aarav Sharma", demoEmail, "Engineering", "MANAGER", demoHash));
        employeeCodeByEmail.put(demoEmail, "HHR-001");
    }

    public EmployeeResponse onboardEmployee(EmployeeOnboardingRequest request) {
        String code = request.employeeCode().trim().toUpperCase(Locale.ROOT);
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String maskedEmail = LogSanitizer.maskEmail(email);

        log.debug("Checking uniqueness for employeeCode={}", code);

        if (employeesByCode.containsKey(code)) {
            log.warn("Onboarding rejected: duplicate employeeCode={}", code);
            throw new IllegalArgumentException("Employee code already exists: " + code);
        }
        if (employeeCodeByEmail.containsKey(email)) {
            log.warn("Onboarding rejected: duplicate email={}", maskedEmail);
            throw new IllegalArgumentException("Employee email already exists");
        }

        String passwordHash = sha256(request.password());
        StoredEmployee stored = new StoredEmployee(
                code,
                request.name().trim(),
                email,
                request.department().trim(),
                request.role().trim().toUpperCase(Locale.ROOT),
                passwordHash
        );
        employeesByCode.put(code, stored);
        employeeCodeByEmail.put(email, code);

        // Safe INFO log: includes identifiers, masked email, and NO password/raw email/full name
        log.info("Employee onboarded successfully: employeeCode={}, department={}, role={}, email={}",
                code, stored.department(), stored.role(), maskedEmail);

        return stored.toResponse();
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String maskedEmail = LogSanitizer.maskEmail(email);
        String code = employeeCodeByEmail.get(email);

        if (code == null) {
            log.warn("Login failed: unknown account email={}", maskedEmail);
            throw new AuthenticationFailedException("Account not found");
        }

        StoredEmployee employee = employeesByCode.get(code);
        String incomingHash = sha256(request.password());
        if (!MessageDigest.isEqual(
                incomingHash.getBytes(StandardCharsets.UTF_8),
                employee.passwordHash().getBytes(StandardCharsets.UTF_8))) {
            log.warn("Login failed: credential mismatch for employeeCode={}", code);
            throw new AuthenticationFailedException("Credential mismatch");
        }

        // Simulated opaque session token (never logged!)
        String token = "sim-tok-" + UUID.randomUUID();
        log.info("Login succeeded: employeeCode={}, role={}, token={}",
                employee.employeeCode(), employee.role(), LogSanitizer.redactSecret());

        return new LoginResponse(employee.employeeCode(), employee.role(), token, TOKEN_TTL_SECONDS);
    }

    public EmployeeResponse getEmployee(String employeeCode, boolean simulateFailure) {
        String code = LogSanitizer.stripControlChars(employeeCode.trim().toUpperCase(Locale.ROOT));

        if (simulateFailure) {
            throw new ServiceFailureException("Simulated downstream HR directory timeout for employeeCode=" + code);
        }

        StoredEmployee employee = employeesByCode.get(code);
        if (employee == null) {
            throw new ResourceNotFoundException("Employee not found: " + code);
        }

        log.info("Employee retrieved: employeeCode={}, department={}", employee.employeeCode(), employee.department());
        return employee.toResponse();
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException ex) {
            throw new ServiceFailureException("Password hashing algorithm unavailable", ex);
        }
    }

    private record StoredEmployee(
            String employeeCode,
            String name,
            String email,
            String department,
            String role,
            String passwordHash
    ) {
        EmployeeResponse toResponse() {
            return new EmployeeResponse(employeeCode, name, email, department, role);
        }
    }
}
