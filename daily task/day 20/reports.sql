
-- HorizonHR Business Reports
-- Database: PostgreSQL

-- REPORT 1: Department-wise Employee Report
-- Purpose: Count employees in each department.

SELECT
    e.department,
    COUNT(e.employee_id) AS total_employees,
    COUNT(m.employee_id) AS employees_with_manager
FROM employee e
LEFT JOIN employee m
    ON e.reporting_manager = m.employee_id
GROUP BY e.department
HAVING COUNT(e.employee_id) >= 2
ORDER BY total_employees DESC;


-- REPORT 2: Employee Attendance Report
-- Purpose: Calculate attendance records and present days per employee.

SELECT
    e.employee_id,
    e.name,
    e.department,
    COUNT(a.attendance_id) AS total_attendance_records,
    SUM(
        CASE
            WHEN a.status = 'PRESENT' THEN 1
            ELSE 0
        END
    ) AS present_days
FROM employee e
INNER JOIN attendance a
    ON e.employee_id = a.employee_id
GROUP BY e.employee_id, e.name, e.department
HAVING COUNT(a.attendance_id) >= 1
ORDER BY present_days DESC;


-- REPORT 3: Department-wise Leave Report
-- Purpose: Count leave requests by department and approval status.

SELECT
    e.department,
    l.status,
    COUNT(l.request_id) AS total_leave_requests
FROM employee e
INNER JOIN leave_request l
    ON e.employee_id = l.employee_id
GROUP BY e.department, l.status
HAVING COUNT(l.request_id) >= 2
ORDER BY e.department, total_leave_requests DESC;


-- REPORT 4: Manager Team Report
-- Purpose: Show each manager's team size and their team's leave requests.

SELECT
    m.employee_id AS manager_id,
    m.name AS manager_name,
    COUNT(DISTINCT e.employee_id) AS team_size,
    COUNT(DISTINCT l.request_id) AS total_team_leave_requests
FROM employee m
INNER JOIN employee e
    ON e.reporting_manager = m.employee_id
LEFT JOIN leave_request l
    ON e.employee_id = l.employee_id
GROUP BY m.employee_id, m.name
HAVING COUNT(DISTINCT e.employee_id) >= 1
ORDER BY team_size DESC;


-- REPORT 5: Frequent Leave Request Report
-- Purpose: Identify employees who have submitted at least two leave requests.

SELECT
    e.employee_id,
    e.name,
    e.department,
    COUNT(l.request_id) AS total_leave_requests
FROM employee e
INNER JOIN leave_request l
    ON e.employee_id = l.employee_id
GROUP BY e.employee_id, e.name, e.department
HAVING COUNT(l.request_id) >= 2
ORDER BY total_leave_requests DESC;
