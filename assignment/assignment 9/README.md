# HorizonHR — Assignment 9: Logging and Monitoring

## Objective

Implement structured SLF4J/Logback logging, appropriate log levels, request correlation IDs (`MDC`), sensitive-data removal, Actuator monitoring endpoints, and a production monitoring checklist for a **HorizonHR** onboarding & login service.

## Deliverables in This Folder

| File | Description |
| --- | --- |
| `pom.xml` | Maven configuration (Spring Boot 3.4.2, Java 21, Web, Validation, Actuator, Test) |
| `src/main/java/com/horizonhr/` | SLF4J logging across startup, filter (`CorrelationIdFilter`), sanitizer (`LogSanitizer`), service, controller, and `GlobalExceptionHandler` |
| `src/main/resources/logback-spring.xml` | Console pattern including `[cid=%X{correlationId:-SYSTEM}]` |
| `src/main/resources/application.properties` | Log levels and safe Actuator exposure (`health`, `info`, `metrics`) |
| `src/test/java/com/horizonhr/CorrelationAndLoggingTest.java` | Automated MockMvc + `OutputCaptureExtension` tests verifying levels, correlation IDs, redaction, injection protection, and Actuator health |
| [LOG_REVIEW.md](LOG_REVIEW.md) | Audit table documenting passwords, tokens, PII, and log-injection risks removed |
| [MONITORING_CHECKLIST.md](MONITORING_CHECKLIST.md) | Production monitoring checklist covering availability, latency, errors, and resource use |

## Log Levels Chosen

| Event | Level | Rationale |
| --- | --- | --- |
| Application startup & ready summary | `INFO` | Confirms service name, port, active profiles, and Java version in deployment logs |
| Request start / completion (with `durationMs`) | `INFO` | Tracks traffic and latency per request without sensitive payloads |
| Successful onboarding / login | `INFO` | Audit trail using `employeeCode`, `role`, masked email, and `token=[REDACTED]` |
| Internal uniqueness checks | `DEBUG` | Helpful during local troubleshooting; suppressed in production (`INFO`) |
| Validation failure / auth failure / duplicate / 404 | `WARN` | Expected client/business rejections; alerts on spikes without noisy error pages |
| Service failure / unexpected exception | `ERROR` | Actionable runtime fault logged with full stack trace and `correlationId` |

## Correlation ID Flow

1. `CorrelationIdFilter` checks the incoming `X-Correlation-ID` header.
2. If valid (`^[A-Za-z0-9_-]{1,64}$`), it is reused; otherwise a safe UUID is generated (preventing CRLF log injection).
3. The ID is placed in SLF4J `MDC` (`correlationId`), echoed in the `X-Correlation-ID` response header, included in error JSON bodies, and cleared in `finally` to prevent cross-request thread leaks.

## Running Locally & Testing

```powershell
# Run automated tests (verifies logging output, redaction, correlation IDs, Actuator health)
mvn test

# Run the application
mvn spring-boot:run
```

### Example Endpoints

- `POST /api/onboarding/employees` — Onboard employee (`201`, `400`, `409`/invalid)
- `POST /api/onboarding/login` — Authenticate and issue simulated token (redacted in logs)
- `GET /api/onboarding/employees/HHR-001?simulateFailure=false` — Retrieve employee (`true` triggers `503` + `ERROR` log)
- `GET /actuator/health` — Readiness/liveness health check
- `GET /actuator/metrics` — Available JVM and HTTP metrics
