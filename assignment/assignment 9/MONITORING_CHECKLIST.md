# HorizonHR — Production Monitoring Checklist

A baseline production readiness checklist covering **Availability**, **Latency**, **Errors**, and **Resource Use** (inspired by the Four Golden Signals / RED + USE methods).

## 1. Availability

- [ ] **Liveness probe configured:** `GET /actuator/health/liveness` returns `200 OK` (`UP`) so orchestrators restart wedged instances.
- [ ] **Readiness probe configured:** `GET /actuator/health/readiness` verifies DB connectivity before routing traffic.
- [ ] **Uptime / synthetic check:** External monitor polls `/actuator/health` every 30–60s from outside the cluster.
- [ ] **Alert threshold:** Page on-call (`Critical`) if availability drops below **99.9%** over 5 minutes or 2+ consecutive health probes fail.
- [ ] **Graceful shutdown enabled:** `server.shutdown=graceful` so in-flight HR/leave requests finish before termination.

## 2. Latency

- [ ] **Request duration logged:** `CorrelationIdFilter` logs `durationMs` on every completed HTTP request.
- [ ] **Micrometer percentiles tracked:** Monitor `http.server.requests` **p50**, **p95**, and **p99** per endpoint (`/api/onboarding/**`, `/api/attendance/**`, `/api/leaves/**`).
- [ ] **Timeout budgets set:** Outbound REST / DB calls define explicit connect and read timeouts to prevent thread pile-ups.
- [ ] **Alert threshold:**
  - `Warning`: p95 > **500 ms** for 10 minutes
  - `Critical`: p99 > **2,000 ms** for 5 minutes

## 3. Errors

- [ ] **Structured error rates tracked:** Monitor `http.server.requests` grouped by HTTP status (`4xx` vs `5xx`).
- [ ] **Log-level separation enforced:**
  - `WARN` for client/validation errors (`400`, `401`, `404`) — never triggers pager noise by itself unless spiking.
  - `ERROR` for service/downstream/unexpected failures (`500`, `503`) with stack trace + `correlationId`.
- [ ] **Correlation ID propagation:** Every error response includes `correlationId` so support tickets map directly to centralized logs.
- [ ] **Alert threshold:**
  - `Warning`: `5xx` error rate > **1%** over 5 minutes
  - `Critical`: `5xx` error rate > **5%** over 2 minutes, or sudden spike in `401`/`403` indicating auth outage or brute-force attempt.

## 4. Resource Use

- [ ] **JVM Memory & GC:** Track `jvm.memory.used`, `jvm.memory.max`, and `jvm.gc.pause` via `/actuator/metrics`.
- [ ] **CPU utilization:** Track `system.cpu.usage` and `process.cpu.usage`.
- [ ] **Database connection pool (when DB-backed):** Monitor `hikaricp.connections.active`, `hikaricp.connections.pending`, and pool timeouts.
- [ ] **Disk space & log rotation:** Ensure log rotation / retention policies prevent disk exhaustion (never leave unbounded debug logs enabled in production).
- [ ] **Alert threshold:**
  - `Warning`: Heap usage > **80%** sustained for 10 minutes, CPU > **75%** for 10 minutes, or HikariCP pending connections > **0** for 1 minute.
  - `Critical`: Heap usage > **92%**, disk > **90%**, or repeated `OutOfMemoryError`.

## 5. Logging & Security Hygiene

- [ ] Root & app loggers run at `INFO` in production (`DEBUG` enabled temporarily only for active incidents).
- [ ] Zero passwords, JWTs, API keys, or unmasked PII in logs (see [LOG_REVIEW.md](LOG_REVIEW.md)).
- [ ] Sensitive Actuator endpoints (`env`, `heapdump`, `beans`, `configprops`) are disabled on public interfaces.
- [ ] Logs ship to a centralized aggregator (e.g., Loki / ELK / CloudWatch) indexed by `correlationId`, `service`, and `level`.
