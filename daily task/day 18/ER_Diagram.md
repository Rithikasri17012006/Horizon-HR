# HorizonHR – Entity Relationship Diagram

## 1. ER Diagram

```mermaid
erDiagram
    EMPLOYEE {
        string employeeId PK
        string name
        string email
        string department
        string reportingManager FK
        string role
    }

    ATTENDANCE {
        string attendanceId PK
        string employeeId FK
        date date
        time checkInTime
        time checkOutTime
        string status
    }

    LEAVE_REQUEST {
        string requestId PK
        string employeeId FK
        date startDate
        date endDate
        string leaveType
        string status
        string reason
    }

    EMPLOYEE ||--o{ ATTENDANCE : records
    EMPLOYEE ||--o{ LEAVE_REQUEST : submits
    EMPLOYEE o|--o{ EMPLOYEE : manages
```

## 2. Relationships and Cardinalities

| Relationship | Cardinality | Explanation |
|---|---|---|
| Employee – Attendance | One-to-Many (1:M) | One employee can have multiple attendance records. |
| Employee – Leave Request | One-to-Many (1:M) | One employee can submit multiple leave requests. |
| Employee – Employee | One-to-Many (1:M) | One manager can manage multiple employees. An employee may have zero or one reporting manager. |

## 3. Key Notations

- **PK:** Primary Key – uniquely identifies each record.
- **FK:** Foreign Key – references another entity's primary key.
- **1:** Exactly one.
- **0..Many:** Zero or many.
- **0..1:** Zero or one.

## 4. Conclusion

The HorizonHR ER diagram represents the relationships between employees, attendance records, and leave requests. It provides a logical database design for employee management, attendance tracking, and leave management.