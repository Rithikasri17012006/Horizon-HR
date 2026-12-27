# HorizonHR — Day 32: Employee API with MySQL, JPA Queries, and Flyway

## Objective

Adapt the Day 32 requirement (*connect the Books API to MySQL with entity, repository, derived query `findByAuthorContainingIgnoreCase`, custom `@Query`, and Flyway migration*) to the **HorizonHR** domain by building a standalone Employee API.

| Original Concept | HorizonHR Adaptation |
| --- | --- |
| Book entity | `Employee` entity (`employees` table) |
| `findByAuthorContainingIgnoreCase` | `findByNameContainingIgnoreCase(String name)` |
| Custom `@Query` | `findActiveByDepartment` & `countActiveEmployeesByDepartment` |
| Flyway migration | `V1__create_employees_table.sql`, `V2__seed_sample_employees.sql` |

## Project Structure

```text
day 32/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/horizonhr/
    │   │   ├── Day32Application.java
    │   │   ├── controller/EmployeeController.java
    │   │   ├── dto/
    │   │   │   ├── DepartmentSummaryDTO.java
    │   │   │   ├── EmployeeRequest.java
    │   │   │   ├── EmployeeResponse.java
    │   │   │   └── ErrorResponse.java
    │   │   ├── entity/Employee.java
    │   │   ├── exception/
    │   │   │   ├── DuplicateResourceException.java
    │   │   │   ├── EmployeeNotFoundException.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── repository/EmployeeRepository.java
    │   │   └── service/EmployeeService.java
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/
    │           ├── V1__create_employees_table.sql
    │           └── V2__seed_sample_employees.sql
    └── test/
        ├── java/com/horizonhr/
        │   ├── EmployeeControllerTest.java
        │   └── EmployeeRepositoryTest.java
        └── resources/application-test.properties
```

## Queries Implemented

1. **Derived query** (direct adaptation of `findByAuthorContainingIgnoreCase`):
   ```java
   List<Employee> findByNameContainingIgnoreCase(String name);
   ```
   Additional derived queries: `findByDepartmentIgnoreCase`, `findByRoleIgnoreCase`, `findByEmailIgnoreCase`, `existsByEmailIgnoreCase`, `existsByEmployeeCodeIgnoreCase`.

2. **Custom JPQL `@Query`**:
   ```java
   @Query("SELECT e FROM Employee e WHERE LOWER(e.department) = LOWER(:department) AND e.active = true ORDER BY e.name ASC")
   List<Employee> findActiveByDepartment(@Param("department") String department);
   ```

3. **Custom JPQL aggregate `@Query`**:
   ```java
   @Query("SELECT new com.horizonhr.dto.DepartmentSummaryDTO(e.department, COUNT(e)) " +
          "FROM Employee e WHERE e.active = true GROUP BY e.department ORDER BY e.department ASC")
   List<DepartmentSummaryDTO> countActiveEmployeesByDepartment();
   ```

## Environment Setup (MySQL)

`src/main/resources/application.properties` uses environment variables so no credentials are committed:

- `DB_URL` (default: `jdbc:mysql://localhost:3306/horizonhr_day32?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `DB_USERNAME` (default: `root`)
- `DB_PASSWORD` (default: empty)
- `SERVER_PORT` (default: `8080`)

### Run with MySQL (PowerShell)

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/horizonhr_day32?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-mysql-password"
mvn spring-boot:run
```

Flyway runs automatically on startup and executes:
- `V1__create_employees_table.sql` — creates the `employees` table, unique constraints, and indexes.
- `V2__seed_sample_employees.sql` — inserts 6 HorizonHR sample employees (5 active, 1 inactive).

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=validate`, so Flyway is the single source of truth for the database schema.

## Running Automated Tests

```powershell
mvn test
```

> **Note on test database:** Automated tests activate the `test` profile (`src/test/resources/application-test.properties`), which uses **H2 in `MODE=MySQL`** while running the exact same Flyway migrations and `ddl-auto=validate`. Live MySQL execution requires setting `DB_USERNAME`/`DB_PASSWORD` for your local MySQL instance.

## REST Endpoints

| Method | Endpoint | Description | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/api/employees` | Create a new employee | `201`, `400`, `409` |
| `GET` | `/api/employees` | List all employees | `200` |
| `GET` | `/api/employees/{id}` | Get employee by ID | `200`, `404` |
| `PUT` | `/api/employees/{id}` | Update employee by ID | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/employees/{id}` | Delete employee by ID | `204`, `404` |
| `GET` | `/api/employees/search?name=...` | Case-insensitive partial name search | `200` |
| `GET` | `/api/employees/active?department=...` | Active employees in department (`@Query`) | `200` |
| `GET` | `/api/employees/department-summary` | Active employee counts per department (`@Query`) | `200` |

## Example Requests & Responses

### Create Employee (`POST /api/employees`)

Request:
```json
{
  "employeeCode": "HHR-100",
  "name": "Divya Menon",
  "email": "divya.menon@horizonhr.com",
  "department": "Engineering",
  "role": "EMPLOYEE",
  "joiningDate": "2025-01-15",
  "active": true
}
```

Response (`201 Created`):
```json
{
  "id": 7,
  "employeeCode": "HHR-100",
  "name": "Divya Menon",
  "email": "divya.menon@horizonhr.com",
  "department": "Engineering",
  "role": "EMPLOYEE",
  "joiningDate": "2025-01-15",
  "active": true,
  "createdAt": "2026-12-27T21:20:00",
  "updatedAt": "2026-12-27T21:20:00"
}
```

### Search by Name (`GET /api/employees/search?name=sharma`)

Response (`200 OK`):
```json
[
  {
    "id": 1,
    "employeeCode": "HHR-001",
    "name": "Aarav Sharma",
    "email": "aarav.sharma@horizonhr.com",
    "department": "Engineering",
    "role": "MANAGER",
    "joiningDate": "2023-02-15",
    "active": true
  }
]
```

### Active Department Summary (`GET /api/employees/department-summary`)

Response (`200 OK`):
```json
[
  { "department": "Administration", "activeEmployeeCount": 1 },
  { "department": "Engineering", "activeEmployeeCount": 2 },
  { "department": "Finance", "activeEmployeeCount": 1 },
  { "department": "Human Resources", "activeEmployeeCount": 1 }
]
```
