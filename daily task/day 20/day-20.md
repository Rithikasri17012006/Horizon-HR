# Day 20 – Business Reports Using SQL JOIN and GROUP BY

## Project: HorizonHR

### Objective
Create five business reports using SQL JOIN operations, aggregate functions, GROUP BY, and HAVING based on HorizonHR functional requirements.

### 1. Reports Implemented

**Report 1: Department-wise Employee Report**
- Displays employee count for each department.
- Uses LEFT JOIN, COUNT, GROUP BY, and HAVING.

**Report 2: Employee Attendance Report**
- Displays attendance records and present days for each employee.
- Uses INNER JOIN, COUNT, SUM, CASE, and GROUP BY.

**Report 3: Department-wise Leave Report**
- Displays leave request counts grouped by department and approval status.
- Uses INNER JOIN, COUNT, GROUP BY, and HAVING.

**Report 4: Manager Team Report**
- Displays manager details, team size, and total team leave requests.
- Uses self JOIN, LEFT JOIN, COUNT DISTINCT, and GROUP BY.

**Report 5: Frequent Leave Request Report**
- Identifies employees who have submitted at least two leave requests.
- Uses INNER JOIN, COUNT, GROUP BY, and HAVING.

### 2. SQL Concepts Used

| Concept | Purpose |
|---|---|
| INNER JOIN | Retrieves matching records from related tables |
| LEFT JOIN | Retains all records from the left table |
| Self JOIN | Connects employees with their reporting managers |
| GROUP BY | Groups records for aggregate calculations |
| HAVING | Filters grouped results |
| COUNT | Counts records |
| SUM | Calculates totals |
| ORDER BY | Sorts report results |

### 3. File Created
`horizonhr/src/main/resources/reports.sql`

### 4. Outcome
Designed five HR business reports covering employee distribution, attendance, leave requests, manager teams, and frequent leave applications.

**Note:** The SQL queries have been written but have not yet been executed or validated against a running PostgreSQL database.