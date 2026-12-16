
-- =====================================================
-- HORIZONHR - DAY 23
-- THREE SQL BUSINESS REPORTS
-- Database: PostgreSQL
-- =====================================================

-- REPORT 1:
-- Department-wise employee count.

SELECT
    department,
    COUNT(employee_id) AS total_employees
FROM employee
GROUP BY department
ORDER BY department;


-- REPORT 2:
-- Present days for each employee.
-- LEFT JOIN includes employees with zero attendance.

SELECT
    e.employee_id,
    e.name,
    COUNT(a.attendance_id) FILTER (
        WHERE a.status = 'PRESENT'
    ) AS present_days
FROM employee e
LEFT JOIN attendance a
    ON e.employee_id = a.employee_id
GROUP BY e.employee_id, e.name
ORDER BY e.employee_id;


-- REPORT 3:
-- Pending leave requests ordered by start date.

SELECT
    l.request_id,
    e.employee_id,
    e.name,
    l.start_date,
    l.status
FROM leave_request l
INNER JOIN employee e
    ON l.employee_id = e.employee_id
WHERE l.status = 'PENDING'
ORDER BY l.start_date ASC;
