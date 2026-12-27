# Illustrative Suggested Fixes (Read-Only Reference)

These snippets show how the top findings from [CODE_REVIEW.md](../CODE_REVIEW.md) would be fixed in `daily task/day 30`. They are stored here for reference **without modifying** `daily task/day 30/`.

## F-01 & F-02: Typed Validated `PATCH` DTO + Atomic Update

**Issue:** Raw `Map<String, Object>` skips validation and mutates fields before verifying the full payload.

**Suggested fix:**

```java
public record EmployeePatchDTO(
        @Size(min = 2, max = 100) String name,
        @Email String email,
        @Size(min = 2, max = 100) String department,
        @Pattern(regexp = "ADMIN|HR|MANAGER|EMPLOYEE") String role
) {}
```

Apply inside a single atomic `computeIfPresent` operation only after all validations pass:

```java
public Employee updateEmployee(Long id, EmployeePatchDTO patch) {
    return employees.computeIfPresent(id, (key, existing) -> {
        if (patch.email() != null) {
            String normalized = patch.email().trim().toLowerCase();
            boolean taken = employees.values().stream()
                    .anyMatch(e -> !e.getId().equals(id) && e.getEmail().equalsIgnoreCase(normalized));
            if (taken) {
                throw new ResponseStatusException(CONFLICT, "Email already exists");
            }
        }
        return new Employee(
                existing.getId(),
                patch.name() != null ? patch.name().trim() : existing.getName(),
                patch.email() != null ? patch.email().trim().toLowerCase() : existing.getEmail(),
                patch.department() != null ? patch.department().trim() : existing.getDepartment(),
                patch.role() != null ? patch.role().trim().toUpperCase() : existing.getRole()
        );
    });
}
```

## F-03: Align `EmployeeRoleValidator` with HorizonHR `Role` Enum

```java
private static final Set<String> VALID_ROLES =
        Set.of("ADMIN", "HR", "MANAGER", "EMPLOYEE");
```

## F-06: Consistent `ProblemDetail` for `ResponseStatusException`

```java
@ExceptionHandler(ResponseStatusException.class)
public ProblemDetail handleStatusException(ResponseStatusException ex) {
    ProblemDetail detail = ProblemDetail.forStatusAndDetail(
            ex.getStatusCode(),
            ex.getReason() != null ? ex.getReason() : "Request failed"
    );
    detail.setTitle("Request Error");
    return detail;
}
```
