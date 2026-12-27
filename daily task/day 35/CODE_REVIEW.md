# HorizonHR Service Code Review — Day 35 (Self-Review)

> **Review Type:** Self-Review (no partner repository was provided for swapping)
> **Reviewer:** Rithikasri (`Rithikasri17012006`) — assisted by Antigravity static code review
> **Review Date:** `2026-12-27`
> **Target Service:** `daily task/day 30` — HorizonHR Employee & Attendance REST API (`com.day30`, read-only snapshot at commit `ae30ac9`)

---

## 1. Service Overview

`daily task/day 30` is a Spring Boot 3.4.2 (Java 21) REST service running on port `8082` that exposes employee and attendance endpoints under `/api/v1`:

- `EmployeeController.java` — `POST /employees`, `GET /employees`, `GET /employees/{id}`, `PATCH /employees/{id}`, `GET /employees/{id}/attendance`
- `EmployeeService.java` — in-memory `ConcurrentHashMap` storage for employees and attendance records
- `EmployeeRequestDTO.java` — validated input record (`@NotNull`, `@Positive`, `@NotBlank`, `@Email`, `@ValidEmployeeRole`)
- `ValidEmployeeRole.java` / `EmployeeRoleValidator.java` — custom Bean Validation annotation for roles
- `GlobalExceptionHandler.java` — `ProblemDetail` response for `MethodArgumentNotValidException`

---

## 2. Review Criteria & Checklist

### Concept Mandate Rows 5–6 (Attached Criteria Status)

> **Status:** Not provided in the task attachments or repository. **Do not fabricate criteria.**

| Mandate Row | Criterion | Status |
| --- | --- | --- |
| Row 5 | `[MISSING — awaiting Concept Mandate row 5]` | Pending attachment |
| Row 6 | `[MISSING — awaiting Concept Mandate row 6]` | Pending attachment |

### Supplemental Engineering Checklist (Standard Spring Boot REST Review)

These checks were applied during the self-review and are **separate** from the missing Concept Mandate rows 5–6:

- [ ] Request validation applied to *all* mutating endpoints (`POST` and `PATCH`)
- [ ] Atomic updates (failed updates do not leave partial state changes)
- [ ] Domain alignment (roles/enums consistent with `horizonhr` monolith)
- [ ] Uniqueness enforcement on natural keys (`email` as well as `id`)
- [x] `POST` returns `201 Created` (note: missing `Location` header — see finding F-05)
- [ ] Consistent error response shape across all `4xx` errors (`ProblemDetail`)
- [ ] Response DTOs separated from mutable domain classes
- [ ] Automated unit/MockMvc tests present

---

## 3. Detailed Review Findings

| ID | File / Class (Lines) | Issue | Severity | Recommended Improvement | Status |
| --- | --- | --- | --- | --- | --- |
| **F-01** | `EmployeeController.java` (58–70); `EmployeeService.java` (103–135) | `PATCH /api/v1/employees/{id}` accepts a raw `Map<String, Object>` without `@Valid`, bypassing `@Email` and `@ValidEmployeeRole`. Clients can save invalid emails or arbitrary roles. | **High** | Replace `Map<String, Object>` with a typed `EmployeePatchDTO` carrying validation annotations (or validate each field explicitly before mutating). | Documented (see `examples/SuggestedFixes.md`) |
| **F-02** | `EmployeeService.java` (113–133) | `updates.forEach(...)` mutates `employee` in place during iteration. If the first field is valid (`name`) and a later field fails (`unknownField`), the object is left partially modified in memory. | **High** | Validate all keys and values into local variables first (two-phase validate-then-apply) so rejected requests make zero state changes. | Documented (see `examples/SuggestedFixes.md`) |
| **F-03** | `EmployeeRoleValidator.java` (11–12) | `VALID_ROLES` only permits `EMPLOYEE`, `MANAGER`, `ADMIN` — omitting `HR`, which is a valid role in `horizonhr/src/main/java/com/horizonhr/enums/Role.java`. | **Medium** | Include `HR` (`Set.of("ADMIN", "HR", "MANAGER", "EMPLOYEE")`) and update the message in `ValidEmployeeRole.java` line 18. | Documented (see `examples/SuggestedFixes.md`) |
| **F-04** | `EmployeeService.java` (63–82, 124) | Duplicate check only verifies `id` via `putIfAbsent`. Duplicate emails (even case-insensitively) are silently accepted on both create and update. | **Medium** | Normalize emails to lowercase and check email uniqueness across existing records before creating or updating. | Documented (see `examples/SuggestedFixes.md`) |
| **F-05** | `EmployeeController.java` (23–34) | `createEmployee` returns `201 Created` without a `Location` header; service also lacks a `DELETE /api/v1/employees/{id}` endpoint. | **Medium** | Build and return `Location: /api/v1/employees/{id}` via `ServletUriComponentsBuilder`; add `DELETE` returning `204 No Content`. | Documented |
| **F-06** | `GlobalExceptionHandler.java` (12–39) | Only `MethodArgumentNotValidException` is mapped to `ProblemDetail`. `ResponseStatusException` (`404`, `409`, `400`) and malformed JSON errors return Spring's default format instead of a consistent `ProblemDetail` schema. | **Medium** | Add `@ExceptionHandler(ResponseStatusException.class)` and `@ExceptionHandler(HttpMessageNotReadableException.class)` returning `ProblemDetail`. | Documented |
| **F-07** | `EmployeeController.java` (28–56); `daily task/day 30/` | Controllers expose mutable `Employee`/`Attendance` model classes directly, and the project contains no `src/test/` automated tests. | **Low** | Return immutable response DTO records and add MockMvc + unit tests covering valid, invalid, duplicate, and partial-patch scenarios. | Documented |
| **F-08** | `EmployeeService.java` (63–82, 122–132) | Concurrent `PATCH` calls mutate unsynchronized `Employee` fields inside a `ConcurrentHashMap`, creating a race window across multi-field updates. | **Low** | Guard updates per employee (e.g., `employees.computeIfPresent(...)` or immutable record replacement) when staying in-memory, or use DB transactions + `@Version` locking (as in Day 33). | Documented |

---

## 4. Changes Made & Verification Results

- **Changes made to existing HorizonHR folders:** **None** (by requirement — existing folders including `daily task/day 30` remain untouched).
- **Changes made in `daily task/day 35`:** Created this self-review report, the peer review template, and illustrative suggested fixes.
- **Verification:** Static line-by-line inspection of `daily task/day 30/src/main/java/com/day30/{EmployeeController,EmployeeService,EmployeeRequestDTO,EmployeeRoleValidator,ValidEmployeeRole,GlobalExceptionHandler}.java` and `horizonhr/src/main/java/com/horizonhr/enums/Role.java`.
- **Automated tests in Day 35:** None executed (Day 35 is a code-review documentation deliverable, not an executable Maven service).

---

## 5. Partner Review Section

No partner repository or peer reviewer was available during this session. Use [PARTNER_REVIEW_TEMPLATE.md](PARTNER_REVIEW_TEMPLATE.md) when completing the live pair review with a classmate.

| Field | Value |
| --- | --- |
| Partner Name | `[Pending partner assignment]` |
| Partner Repository URL | `[Pending repository swap]` |
| Partner Branch / Commit | `[Pending]` |
| Peer Review Date | `[Pending]` |
| Peer Review Status | **Not Completed** |
