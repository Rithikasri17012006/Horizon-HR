# Day 23 – Java Stream Pipelines and SQL Business Reports

**Project:** HorizonHR – HR Management System  
**Module:** Employee, Attendance and Leave Management  
**Task:** Implement and verify 3 Java Stream pipelines and 3 SQL reports.

## 1. Objective

Implement Java Stream pipelines and PostgreSQL reports based on HorizonHR business requirements. Use a common test dataset and compare the expected results.

## 2. Implementation

### Java Stream Pipelines

| No. | Pipeline | Purpose |
|---|---|---|
| 1 | Department-wise employee count | Groups employees by department and counts them. |
| 2 | Present days per employee | Filters PRESENT attendance records and counts them per employee. |
| 3 | Pending leave requests | Filters pending requests and sorts them by start date. |

### PostgreSQL Reports

| No. | Report | Purpose |
|---|---|---|
| 1 | Department-wise employee count | Uses GROUP BY and COUNT to calculate department strength. |
| 2 | Employee attendance report | Uses LEFT JOIN and conditional COUNT to calculate present days. |
| 3 | Pending leave report | Uses JOIN and WHERE to retrieve pending leave requests. |

## 3. Test Dataset

The sample dataset contains:

- 4 employees: E101, E102, E103 and E104.
- 7 attendance records.
- 4 leave requests.

## 4. Expected Results

**Report 1 – Department-wise employee count**

| Department | Employees |
|---|---:|
| HR | 2 |
| IT | 2 |

**Report 2 – Present days**

| Employee ID | Present Days |
|---|---:|
| E101 | 2 |
| E102 | 1 |
| E103 | 2 |
| E104 | 0 |

**Report 3 – Pending leave requests**

| Request ID | Employee ID | Start Date |
|---|---|---|
| LR103 | E103 | 2026-12-17 |
| LR101 | E101 | 2026-12-20 |
| LR104 | E104 | 2026-12-22 |

## 5. Verification and Error Log

| Issue identified | Correction |
|---|---|
| Attendance report counted all attendance statuses. | Added a condition to count only PRESENT records. |
| Employees without attendance were excluded. | Used LEFT JOIN to include employees with zero attendance. |
| Pending leave requests were not sorted chronologically. | Added ORDER BY start_date ASC. |
| Duplicate employee IDs during test-data insertion. | Identified existing primary-key records and avoided duplicate inserts. |

**Verification status:** Expected outputs are documented for comparison. Actual execution results should be recorded after successfully running the Java and PostgreSQL implementations.

## 6. Concepts Used

- Java Stream API
- filter()
- map()
- collect()
- groupingBy()
- counting()
- sorted()
- SQL JOIN and LEFT JOIN
- GROUP BY and ORDER BY
- COUNT and conditional aggregation
- Test data validation

## 7. Project Relevance

These implementations support HorizonHR's employee analytics, attendance tracking and leave management reports. They demonstrate how Java Streams process application data and how PostgreSQL retrieves aggregated business information.

## 8. Folder Structure

```text
day23/
├── Day23StreamLab.java
├── Day23Reports.sql
├── Day23TestData.sql
└── README.md
```

## 9. Conclusion

Day 23 applies Java Stream processing and PostgreSQL reporting to practical HR management requirements. The task demonstrates data filtering, grouping, aggregation, sorting and validation using a common test dataset.
