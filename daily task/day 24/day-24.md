# Day 24 – SQL Practical: HorizonHR Business Reports

**Project:** HorizonHR – HR Management System  
**Database:** PostgreSQL  
**Practical Duration:** 2.5 Hours  
**Task:** Solve 10 business questions using SQL and the project's database schema.

## 1. Objective

To apply SQL concepts to real-world HR business requirements using the HorizonHR database. The practical focuses on retrieving, filtering, joining, grouping and analysing employee, attendance and leave management data.

## 2. Business Questions Implemented

| No. | Business Question | SQL Concepts |
|---|---|---|
| 1 | List employees with their department, role and reporting manager. | Self JOIN, LEFT JOIN |
| 2 | Find the total number of employees in each department. | GROUP BY, COUNT |
| 3 | Display managers and their number of direct reports. | Self JOIN, Aggregation |
| 4 | Calculate present days for every employee. | LEFT JOIN, Conditional Aggregation |
| 5 | Find employees without attendance records. | NOT EXISTS, Subquery |
| 6 | Display leave requests with employee details. | INNER JOIN |
| 7 | Retrieve pending leave requests in date order. | WHERE, ORDER BY |
| 8 | Find employees with at least two leave requests. | GROUP BY, HAVING |
| 9 | Count leave requests by department and status. | JOIN, GROUP BY |
| 10 | Rank employees based on present days. | CTE, DENSE_RANK, Window Function |

## 3. Database Tables Used

- **employee:** Stores employee details, department, role and reporting-manager information.
- **attendance:** Stores employee attendance dates, check-in/check-out times and status.
- **leave_request:** Stores leave types, requested dates, reasons and approval status.

## 4. Implementation

Created `Day24_Practical.sql` containing 10 PostgreSQL queries based on HorizonHR business requirements.

The queries cover:
- Employee and manager information retrieval.
- Department-wise employee statistics.
- Attendance analysis.
- Leave request tracking.
- Employee ranking and reporting.

## 5. Execution

- Executed the SQL queries using PostgreSQL pgAdmin Query Tool.
- Used the existing HorizonHR database schema.
- Reviewed the query result grids.

**Execution Status:** Successfully executed.

## 6. Concepts Practised

- SELECT and WHERE
- INNER JOIN and LEFT JOIN
- Self JOIN
- GROUP BY and HAVING
- Aggregate functions
- Subqueries and NOT EXISTS
- Common Table Expressions (CTE)
- Window functions
- DENSE_RANK
- Conditional aggregation

## 7. Folder Structure

```text
day24/
├── Day24_Practical.sql
└── README.md
```

## 8. Conclusion

This practical strengthened SQL querying and data-analysis skills by applying 10 business questions to the HorizonHR database. It demonstrates how relational database concepts support employee management, attendance monitoring and leave reporting in an HR Management System.