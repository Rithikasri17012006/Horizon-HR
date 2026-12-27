# HorizonHR — Day 34: Employee CRUD Module & Validation Review

## Objective

Build a complete HorizonHR **Employee Management CRUD module**, review it against a REST and validation checklist, and fix at least five genuine issues. See [REVIEW.md](REVIEW.md) for the original prompt, tool disclosure (Copilot was not available in this environment), and the 7 issues found and fixed.

## REST Endpoints

| Method | Endpoint | Description | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/api/employees` | Create employee | `201 Created` (`Location` header), `400`, `409` |
| `GET` | `/api/employees` | List all employees | `200 OK` |
| `GET` | `/api/employees/{id}` | Get employee by ID | `200 OK`, `404` |
| `PUT` | `/api/employees/{id}` | Replace/update employee | `200 OK`, `400`, `404`, `409` |
| `DELETE` | `/api/employees/{id}` | Delete employee | `204 No Content`, `404` |

## Validation Rules (`EmployeeRequestDTO`)

- `name`: required, 2–100 characters
- `email`: required, valid email format, max 150 characters, unique (case-insensitive)
- `department`: required, 2–100 characters
- `role`: required, one of `ADMIN`, `HR`, `MANAGER`, `EMPLOYEE`
- `joiningDate`: required, past or present date

## Running Locally & Testing

```powershell
mvn test
mvn spring-boot:run
```
