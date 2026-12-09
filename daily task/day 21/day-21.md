# Day 21 – Database Constraints, Indexes and Reporting View

## Objective
Add business-rule constraints, two justified indexes and one reporting view to the HorizonHR database schema.

## Implementation

### 1. Business-rule constraints
- Employee name and department cannot be empty.
- Employee email must follow a basic email format.
- Employee roles are restricted to ADMIN, HR, MANAGER and EMPLOYEE.
- An employee cannot be their own reporting manager.
- Attendance records must have valid statuses and check-in/check-out times.
- Each employee can have only one attendance record per date.
- Leave end dates cannot be earlier than start dates.
- Leave types and statuses are restricted to valid values.
- Active leave requests cannot overlap for the same employee.

### 2. Indexes
- `idx_employee_reporting_manager` – improves manager-to-team lookups.
- `idx_leave_employee_status` – improves employee leave-history and status searches.

### 3. Reporting view
Created `department_leave_summary` to display leave-request counts grouped by department and leave status.

## File Updated
`horizonhr/src/main/resources/schema.sql`

## Validation
The SQL schema was updated, but it has not yet been executed against PostgreSQL.