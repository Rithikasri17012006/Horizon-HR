# Assignment 9 — Log Security & PII Review

This document records the log audit performed on the HorizonHR Onboarding & Login service (`com.horizonhr`).

## Sensitive Data Findings Removed / Prevented

| # | Category | Unsafe Pattern (Before) | Safe Pattern (After) | Where Enforced |
| --- | --- | --- | --- | --- |
| 1 | **Plaintext passwords** | `log.info("Onboarding request: {}", request);` (default record `toString()` prints `password=...`) | Custom `toString()` outputs `password=[REDACTED]`; service logs only `employeeCode`, `department`, `role`, and masked email. | `EmployeeOnboardingRequest.java`, `LoginRequest.java`, `OnboardingService.java` |
| 2 | **Session / JWT tokens** | `log.info("Issued token {}", token);` | Logs `token=[REDACTED]` and overrides `LoginResponse.toString()` to redact `token`. | `LoginResponse.java`, `OnboardingService.java` |
| 3 | **Unnecessary PII (full email, full name)** | `log.info("Created {} ({})", name, email);` | Uses `LogSanitizer.maskEmail(email)` (`priya.nair@horizonhr.com` → `p***@horizonhr.com`) and omits full name from logs. | `LogSanitizer.java`, `OnboardingService.java` |
| 4 | **Rejected input values in validation logs** | Logging `error.getRejectedValue()` on `MethodArgumentNotValidException` (leaks bad passwords or emails) | Logs only field **names**: `log.warn("Validation failed for fields={}", invalidFields)`. | `GlobalExceptionHandler.java` |
| 5 | **Log injection (CRLF spoofing)** | Directly writing untrusted `X-Correlation-ID` header or path into logs | Validates `X-Correlation-ID` against `^[A-Za-z0-9_-]{1,64}$`; strips `\r`, `\n`, `\t` via `LogSanitizer.stripControlChars(...)`. | `CorrelationIdFilter.java`, `LogSanitizer.java` |
| 6 | **MDC leakage across threads** | Setting `MDC.put("correlationId", ...)` without cleanup | Calls `MDC.clear()` inside a `finally` block after every request. | `CorrelationIdFilter.java` |
| 7 | **Internal stack traces sent to clients** | Returning exception messages/traces in HTTP `500`/`503` responses | Logs full exception + stack trace server-side at `ERROR`, returns generic message with `correlationId` to client. | `GlobalExceptionHandler.java` |
| 8 | **Over-exposed Actuator endpoints** | Exposing `*` (`env`, `heapdump`, `beans`, `configprops`) | Restricts web exposure to `health,info,metrics` with `show-details=when_authorized`. | `application.properties` |

## Verification

All protections above are asserted automatically in [`CorrelationAndLoggingTest.java`](src/test/java/com/horizonhr/CorrelationAndLoggingTest.java) using Spring Boot's `OutputCaptureExtension`.
