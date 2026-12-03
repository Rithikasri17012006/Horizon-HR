# Day 15 — Optional and Java Time API

## HCL Task
1. Make every find-by-ID operation return Optional.
2. Use java.time for all date and time handling.

## HorizonHR Implementation Review

### 1. Optional
Verified the existing implementation:

- `CrudRepository.java` — findById returns `Optional<T>`.
- `InMemoryRepository.java` — uses `Optional.ofNullable()`.
- `EmployeeRepository.java` — inherits the Optional implementation.
- `EmployeeController.java` — handles missing employees using `orElseThrow()`.
- `HolidayService.java` — returns `Optional<Holiday>`.
- `LeaveService.java` — handles missing employees using `orElseThrow()`.

### 2. Java Time API
Verified modern date and time usage:

- `LocalDate` — attendance, holiday and leave dates.
- `LocalTime` — attendance check-in and check-out times.

Searched for legacy APIs:
- `java.util.Date`
- `java.util.Calendar`
- `java.sql.Date`
- `SimpleDateFormat`
- `java.sql.Timestamp`

No occurrences were found.

## Testing
Executed:

```powershell
.\mvnw.cmd clean test
```

**Result: BUILD SUCCESS**

## Project Contribution
Verified safe record retrieval and modern date/time handling in HorizonHR, supporting reliable employee, attendance, holiday and leave management.
