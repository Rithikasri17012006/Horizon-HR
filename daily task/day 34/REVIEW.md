# Day 34 — REST & Validation Checklist Review

## Generation Tool Disclosure (Honesty Note)

- **Original task requirement:** Generate a full CRUD module with GitHub Copilot from one prompt; review it against the REST and validation checklist; fix at least five issues.
- **Actual tool used:** **GitHub Copilot was NOT available/used in this execution environment.** This module was generated and reviewed using the **Antigravity coding assistant (powered by Gemini)**.
- No false claim of Copilot usage is made.

## Original Single-Prompt Used

> Create a Spring Boot Employee Management CRUD module for HorizonHR with Java 21, Spring Web, Spring Data JPA, H2, and Bean Validation. Include entity, repository, service interface and implementation, REST controller for create/get all/get by id/update/delete, DTOs, global exception handling, and automated tests.

## Review Checklist & 7 Issues Identified and Fixed

An initial naive single-prompt CRUD draft commonly contains REST, validation, and data-integrity defects. Below are **7 genuine issues** identified during the checklist review and fixed in this module:

| # | Issue | Severity | Why It Matters | Fix Applied | Verification |
| --- | --- | --- | --- | --- | --- |
| 1 | Direct exposure of JPA `Employee` entity in controller request/response | High | Enables mass-assignment (clients supplying `id` or `createdAt`) and tightly couples the API contract to the DB schema. | Added immutable Java record DTOs: `EmployeeRequestDTO` (input) and `EmployeeResponseDTO` (output with `fromEntity`). | `createReturns201WithLocationHeaderAndDtoBody` verifies DTO response mapping. |
| 2 | Missing Bean Validation annotations and `@Valid` on request bodies | High | Invalid emails, blank names, arbitrary roles, and future joining dates could enter the database. | Added `@NotBlank`, `@Size`, `@Email`, `@Pattern(ADMIN\|HR\|MANAGER\|EMPLOYEE)`, `@NotNull`, `@PastOrPresent` on `EmployeeRequestDTO` and `@Valid` in `EmployeeController`. | `invalidPayloadReturns400WithFieldErrors` asserts all 5 field errors return `400`. |
| 3 | Incorrect HTTP status codes (`200 OK` on create/delete instead of `201`/`204`) | Medium | Violates REST semantics and breaks clients expecting `201 Created` + `Location` URI or `204 No Content`. | Returned `ResponseEntity.created(location).body(created)` on `POST` and `ResponseEntity.noContent().build()` on `DELETE`. | `createReturns201WithLocationHeaderAndDtoBody` and `deleteReturns204AndSubsequentGetReturns404`. |
| 4 | Missing resource-not-found handling (`null` body or unhandled `NoSuchElementException`) | High | Returning `200 OK` with empty body or `500 Internal Server Error` misleads clients. | Introduced `EmployeeNotFoundException` thrown from `findOrThrow(id)` and mapped to `404 Not Found` in `GlobalExceptionHandler`. | `getMissingEmployeeReturns404StructuredError`. |
| 5 | Missing duplicate email protection on create **and** update | High | Duplicate emails violate business uniqueness; naive checks also reject valid self-updates when an employee keeps its own email. | Added normalized lowercase comparison, `existsByEmailIgnoreCase` on create, `existsByEmailIgnoreCaseAndIdNot` on update, and `DuplicateEmailException` -> `409 Conflict`. | `duplicateEmailOnCreateReturns409` and `updateAllowsKeepingSameEmailAndRejectsOtherEmployeesEmail`. |
| 6 | Missing centralized exception handling for validation & malformed JSON | Medium | Default Spring whitelabel/error responses leak internal details and return inconsistent JSON shapes. | Added `GlobalExceptionHandler` (`@RestControllerAdvice`) returning structured `ErrorResponse(timestamp, status, error, message, path, fieldErrors)` for `400`, `404`, and `409`. | `invalidPayloadReturns400WithFieldErrors`, `malformedJsonReturns400`, `getMissingEmployeeReturns404StructuredError`. |
| 7 | Unsafe `PUT` update overwriting audit fields / ignoring whitespace & casing | Medium | Inconsistent casing (`AARAV@...` vs `aarav@...`) bypasses naive uniqueness checks; `createdAt` must remain immutable. | Marked `createdAt` with `updatable = false`, normalized `email` (lowercase trimmed), `role` (uppercase trimmed), and trimmed text fields during both create and update. | `createReturns201WithLocationHeaderAndDtoBody` and `updateAllowsKeepingSameEmailAndRejectsOtherEmployeesEmail`. |

## Checklist Summary

- [x] Resource-based plural nouns (`/api/employees`)
- [x] Appropriate HTTP verbs (`POST`, `GET`, `PUT`, `DELETE`)
- [x] Proper status codes (`201` + `Location`, `200`, `204`, `400`, `404`, `409`)
- [x] DTOs separate from JPA entity
- [x] Input validation with meaningful messages
- [x] Centralized error response format
- [x] Duplicate email handling on create and update
- [x] Service interface & implementation separation
- [x] Automated MockMvc test coverage for happy & negative paths
