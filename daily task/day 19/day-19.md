# Day 19 – Database Schema and Seed Data

## Project: HorizonHR

### Objective
Design a relational database schema and prepare sample data for the HorizonHR Employee Management System using PostgreSQL.

### 1. Database Selection
**PostgreSQL** was selected because it supports relational data, primary keys, foreign keys, constraints, and reliable data management. It also integrates well with Java and Spring Boot.

### 2. Schema Design – `schema.sql`
Created three main tables:

- **Employee:** Stores employee ID, name, email, department, reporting manager, and role.
- **Attendance:** Stores employee attendance details, date, check-in time, check-out time, and status.
- **Leave Request:** Stores leave request details, employee ID, leave dates, leave type, status, and reason.

### 3. Relationships
- One employee can have multiple attendance records.
- One employee can submit multiple leave requests.
- An employee can report to another employee acting as their manager.

### 4. Database Constraints
Implemented:
- Primary key constraints.
- Foreign key constraints.
- Unique email addresses.
- Unique employee attendance per date.
- Check constraints for attendance status, leave status, and leave dates.

### 5. Seed Data – `seed.sql`
Prepared sample data for testing:

| Table | Number of Records |
|---|---:|
| Employee | 20 |
| Attendance | 20 |
| Leave Request | 20 |
| **Total** | **60** |

The sample data includes different departments, reporting managers, attendance records, and leave request statuses.

### 6. Files Created
- `horizonhr/src/main/resources/schema.sql`
- `horizonhr/src/main/resources/seed.sql`

### 7. Outcome
Designed the PostgreSQL database schema for HorizonHR and prepared 60 sample records across the three main tables. The scripts are ready for execution and database validation.

**Note:** PostgreSQL installation and execution of the SQL scripts have not yet been completed.