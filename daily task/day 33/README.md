# HorizonHR — Day 33: Relationships, Pagination, N+1 Fix, Transactions, and Optimistic Locking

## Objective

Adapt the Day 33 requirement (*Author ↔ Book relationships, paginated/sorted listing, N+1 fix with fetch join, transactional borrow with rollback, and `@Version` optimistic locking conflict*) to the **HorizonHR** domain as a standalone project.

| Original Concept | HorizonHR Adaptation |
| --- | --- |
| Author ↔ Book | `Department` (`@OneToMany`) ↔ `Employee` (`@ManyToOne`) |
| Paginated & sorted books | `GET /api/employees?page=0&size=5&sortBy=name&direction=asc` |
| N+1 fix with fetch join | `DepartmentRepository.findAllWithEmployees()` (`LEFT JOIN FETCH`) |
| Transactional borrow | `LeaveApprovalService.approveLeave(...)` (deduct balance + approve request atomically) |
| `@Version` conflict | `@Version Long version` on `Employee` with `409 Conflict` handling |

## Running the Application & Tests

By default, the project runs on in-memory **H2** (`MODE=MySQL`) with Flyway migrations so it is immediately reproducible without external database credentials. An optional `mysql` profile (`application-mysql.properties`) is also included using environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

```powershell
# Run automated verification tests
mvn test

# Run the application locally (default H2 profile)
mvn spring-boot:run

# Run against MySQL (optional)
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-mysql-password"
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## REST Endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/employees?page=0&size=5&sortBy=name&direction=asc` | Paginated & sorted employee listing |
| `GET` | `/api/employees/{id}` | Retrieve employee (includes current `version`) |
| `PUT` | `/api/employees/{id}/leave-balance` | Update leave balance with `expectedVersion` (`409` on conflict) |
| `GET` | `/api/departments/n-plus-one-demo` | Demonstrates N+1 lazy-loading SQL count |
| `GET` | `/api/departments/fetch-join` | Demonstrates `LEFT JOIN FETCH` reducing SQL count to `1` |
| `GET` | `/api/leaves` | List leave requests |
| `POST` | `/api/leaves/{id}/approve?simulateFailure=false` | Transactional leave approval (`true` triggers rollback) |

## Technical Concepts Demonstrated

### 1. JPA Relationships
- `Department` has `@OneToMany(mappedBy = "department", fetch = FetchType.LAZY) List<Employee> employees`.
- `Employee` owns the foreign key via `@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "department_id")`.
- `LeaveRequest` references `Employee` via `@ManyToOne(fetch = FetchType.LAZY, optional = false)`.

### 2. Pagination & Sorting
`EmployeeService.getEmployeesPaged(...)` validates the `sortBy` field against an allowlist (`id`, `employeeCode`, `name`, `email`, `role`, `leaveBalance`), caps page size, and returns a clean `PageResponse<EmployeeResponse>` DTO.

### 3. N+1 Query Problem vs Fetch Join
- `/api/departments/n-plus-one-demo` calls `SELECT d FROM Department d` and then iterates `d.getEmployees()`, triggering **1 + N = 5** SQL SELECT statements for the 4 seeded departments.
- `/api/departments/fetch-join` uses `SELECT DISTINCT d FROM Department d LEFT JOIN FETCH d.employees`, fetching all departments and employees in **1** SQL SELECT statement.
- Hibernate `Statistics.getPrepareStatementCount()` reports the actual SQL statement count in both API responses and tests.

### 4. Transactional Leave Approval & Rollback
`LeaveApprovalService.approveLeave(id, simulateFailure)` runs inside `@Transactional`:
1. Validates the request is `PENDING` and the employee has sufficient `leaveBalance`.
2. Deducts `daysRequested` and calls `saveAndFlush(employee)`.
3. If `simulateFailure=true`, throws `IllegalStateException` *after* the flush.
4. Spring rolls back the entire transaction so both the employee's `leaveBalance` and the leave request's `PENDING` status remain unchanged.

### 5. Optimistic Locking (`@Version`)
`Employee` defines `@Version Long version`. When two transactions read version `0` and both attempt to update, the first succeeds (incrementing version to `1`) and the second throws `ObjectOptimisticLockingFailureException`, mapped to HTTP `409 Conflict` by `GlobalExceptionHandler`.
