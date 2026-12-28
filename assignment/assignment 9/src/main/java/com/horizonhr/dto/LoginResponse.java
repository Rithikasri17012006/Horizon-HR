package com.horizonhr.dto;

public record LoginResponse(
        String employeeCode,
        String role,
        String token,
        long expiresInSeconds
) {
    @Override
    public String toString() {
        return "LoginResponse[employeeCode=" + employeeCode
                + ", role=" + role
                + ", token=[REDACTED], expiresInSeconds=" + expiresInSeconds + "]";
    }
}
