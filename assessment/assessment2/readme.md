
## 1. Problem Statement

Design and implement an SQL database application to manage student registrations, course details, enrollment records, and payment information for an educational institution.

## 2. Approach

- Created four relational tables: Student, Course, Enrollment, and Payment.
- Established primary keys and foreign key relationships.
- Applied UNIQUE and CHECK constraints to maintain data integrity.
- Inserted 10 student records, 5 course records, 15 enrollment records, and corresponding payment records.
- Retrieved department-wise student information using WHERE.
- Filtered courses using BETWEEN.
- Used INNER JOIN and LEFT JOIN to retrieve student enrollment details.
- Generated course-wise reports using GROUP BY and COUNT().
- Used HAVING to identify courses with more than three enrollments.
- Calculated successful payment revenue using SUM().
- Created a VIEW to display student, course, enrollment, and payment information.
- Created an INDEX on the enrollment student_id column.
- Demonstrated transactions using COMMIT and ROLLBACK.
- Identified students with incomplete payments.

## 3. Implementation

All SQL statements are available in `assessment2.sql`.

The database was implemented and tested using PostgreSQL through pgAdmin 4.

## 4. Output and Testing Evidence

Screenshots of the following operations are included in the screenshots folder:

- Table creation
- Sample data insertion
- WHERE and BETWEEN queries
- INNER JOIN and LEFT JOIN results
- GROUP BY and HAVING reports
- Successful payment revenue
- VIEW and INDEX creation
- COMMIT and ROLLBACK operations
- Incomplete payment report

## 5. Learning Reflection

Through this assignment, I gained practical experience in relational database design and SQL query execution. I learned how to establish relationships using primary and foreign keys, maintain data integrity through constraints, retrieve related information using joins, and generate reports using aggregate functions. I also learned how views, indexes, and transactions support efficient and reliable database management.