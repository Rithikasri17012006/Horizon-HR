
-- HorizonHR Database Schema
-- Database: PostgreSQL

-- 1. EMPLOYEE TABLE
CREATE EXTENSION IF NOT EXISTS btree_gist;
CREATE TABLE IF NOT EXISTS employee (
                                        employee_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    department VARCHAR(100) NOT NULL,
    reporting_manager VARCHAR(20),
    role VARCHAR(30) NOT NULL,

    CONSTRAINT chk_employee_name
    CHECK (LENGTH(TRIM(name)) > 0),

    CONSTRAINT chk_employee_email
    CHECK (email LIKE '%_@_%._%'),

    CONSTRAINT chk_employee_department
    CHECK (LENGTH(TRIM(department)) > 0),

    CONSTRAINT chk_employee_role
    CHECK (role IN ('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE')),

    CONSTRAINT chk_employee_manager
    CHECK (reporting_manager IS NULL
           OR reporting_manager <> employee_id),

    CONSTRAINT fk_employee_manager
    FOREIGN KEY (reporting_manager)
    REFERENCES employee(employee_id)
    );


-- 2. ATTENDANCE TABLE

CREATE TABLE IF NOT EXISTS attendance (
                                          attendance_id VARCHAR(20) PRIMARY KEY,
    employee_id VARCHAR(20) NOT NULL,
    attendance_date DATE NOT NULL,
    check_in_time TIME,
    check_out_time TIME,
    status VARCHAR(20) NOT NULL,

    CONSTRAINT fk_attendance_employee
    FOREIGN KEY (employee_id)
    REFERENCES employee(employee_id),

    CONSTRAINT uq_employee_attendance
    UNIQUE (employee_id, attendance_date),

    CONSTRAINT chk_attendance_status
    CHECK (status IN ('PRESENT', 'WEEKEND')),

    CONSTRAINT chk_attendance_times
    CHECK (
              check_out_time IS NULL
              OR (
              check_in_time IS NOT NULL
              AND check_out_time > check_in_time
                 )
    ),

    CONSTRAINT chk_weekend_attendance
    CHECK (
              status <> 'WEEKEND'
              OR (
              check_in_time IS NULL
              AND check_out_time IS NULL
                 )
    )
    );


-- 3. LEAVE REQUEST TABLE

CREATE TABLE IF NOT EXISTS leave_request (
                                             request_id VARCHAR(20) PRIMARY KEY,
    employee_id VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    leave_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reason VARCHAR(500),

    CONSTRAINT fk_leave_employee
    FOREIGN KEY (employee_id)
    REFERENCES employee(employee_id),

    CONSTRAINT chk_leave_dates
    CHECK (end_date >= start_date),

    CONSTRAINT chk_leave_type
    CHECK (leave_type IN ('CASUAL', 'SICK', 'ANNUAL')),

    CONSTRAINT chk_leave_status
    CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),

    CONSTRAINT chk_leave_reason
    CHECK (reason IS NULL OR LENGTH(TRIM(reason)) > 0)
    CONSTRAINT ex_leave_no_overlap
    EXCLUDE USING gist (
                           employee_id WITH =,
                           daterange(start_date, end_date, '[]') WITH &&
                )
    WHERE (status IN ('PENDING', 'APPROVED'))
    );


-- 4. INDEX 1: Employee reporting manager
-- Supports manager-to-team lookup.

CREATE INDEX IF NOT EXISTS idx_employee_reporting_manager
    ON employee(reporting_manager);


-- 5. INDEX 2: Employee leave requests and their status
-- Supports employee leave history and status filtering.

CREATE INDEX IF NOT EXISTS idx_leave_employee_status
    ON leave_request(employee_id, status);


-- 6. REPORTING VIEW: Department-wise leave summary

CREATE OR REPLACE VIEW department_leave_summary AS
SELECT
    e.department,
    l.status,
    COUNT(l.request_id) AS total_leave_requests
FROM employee e
         INNER JOIN leave_request l
                    ON e.employee_id = l.employee_id
GROUP BY
    e.department,
    l.status;
