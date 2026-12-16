
-- DAY 24: HORIZONHR SQL PRACTICAL
-- Database: PostgreSQL
-- 10 Business Questions and SQL Solutions

-- Q1. List all employees with their department, role and reporting manager.

SELECT
    e.employee_id,
    e.name AS employee_name,
    e.department,
    e.role,
    m.name AS reporting_manager
FROM employee e
LEFT JOIN employee m
    ON e.reporting_manager = m.employee_id
ORDER BY e.department, e.name;


-- Q2. Find the total number of employees in each department.

SELECT
    department,
    COUNT(*) AS employee_count
FROM employee
GROUP BY department
ORDER BY employee_count DESC, department;


-- Q3. Show each manager and the number of employees reporting directly to them.

SELECT
    m.employee_id AS manager_id,
    m.name AS manager_name,
    COUNT(e.employee_id) AS direct_report_count
FROM employee m
LEFT JOIN employee e
    ON e.reporting_manager = m.employee_id
WHERE m.role = 'MANAGER'
GROUP BY m.employee_id, m.name
ORDER BY direct_report_count DESC;


-- Q4. Calculate present days for every employee.

SELECT
    e.employee_id,
    e.name,
    COUNT(a.attendance_id)
        FILTER (WHERE a.status = 'PRESENT') AS present_days
FROM employee e
LEFT JOIN attendance a
    ON a.employee_id = e.employee_id
GROUP BY e.employee_id, e.name
ORDER BY present_days DESC;


-- Q5. Find employees who do not have any attendance records.

SELECT
    e.employee_id,
    e.name,
    e.department
FROM employee e
WHERE NOT EXISTS (
    SELECT 1
    FROM attendance a
    WHERE a.employee_id = e.employee_id
)
ORDER BY e.employee_id;


-- Q6. Display leave requests with employee name and department.

SELECT
    lr.request_id,
    e.employee_id,
    e.name AS employee_name,
    e.department,
    lr.leave_type,
    lr.start_date,
    lr.end_date,
    lr.status
FROM leave_request lr
JOIN employee e
    ON e.employee_id = lr.employee_id
ORDER BY lr.start_date;


-- Q7. List all pending leave requests in date order.

SELECT
    lr.request_id,
    e.name AS employee_name,
    lr.leave_type,
    lr.start_date,
    lr.end_date,
    lr.reason
FROM leave_request lr
JOIN employee e
    ON e.employee_id = lr.employee_id
WHERE lr.status = 'PENDING'
ORDER BY lr.start_date ASC;


-- Q8. Find employees who have submitted at least two leave requests.

SELECT
    e.employee_id,
    e.name,
    COUNT(lr.request_id) AS total_leave_requests
FROM employee e
JOIN leave_request lr
    ON lr.employee_id = e.employee_id
GROUP BY e.employee_id, e.name
HAVING COUNT(lr.request_id) >= 2
ORDER BY total_leave_requests DESC;


-- Q9. Show the number of leave requests by department and status.

SELECT
    e.department,
    lr.status,
    COUNT(lr.request_id) AS request_count
FROM employee e
JOIN leave_request lr
    ON lr.employee_id = e.employee_id
GROUP BY e.department, lr.status
ORDER BY e.department, lr.status;


-- Q10. Rank employees by their number of present days.

WITH employee_attendance AS (
    SELECT
        e.employee_id,
        e.name,
        COUNT(a.attendance_id)
            FILTER (WHERE a.status = 'PRESENT') AS present_days
    FROM employee e
    LEFT JOIN attendance a
        ON a.employee_id = e.employee_id
    GROUP BY e.employee_id, e.name
)
SELECT
    employee_id,
    name,
    present_days,
    DENSE_RANK() OVER (
        ORDER BY present_days DESC
    ) AS attendance_rank
FROM employee_attendance
ORDER BY attendance_rank, employee_id;
