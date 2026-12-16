
-- DAY 23: HorizonHR test dataset
-- Run this in horizonhr_day23_test

INSERT INTO employee
(employee_id, name, email, department, role, reporting_manager)
VALUES
('E101', 'Arun', 'arun@day23.com', 'IT', 'EMPLOYEE', NULL),
('E102', 'Ravi', 'ravi@day23.com', 'IT', 'EMPLOYEE', 'E101'),
('E103', 'Meena', 'meena@day23.com', 'HR', 'EMPLOYEE', NULL),
('E104', 'Kavi', 'kavi@day23.com', 'HR', 'EMPLOYEE', 'E103');

INSERT INTO attendance
(attendance_id, employee_id, attendance_date, check_in_time, check_out_time, status)
VALUES
('A101', 'E101', '2026-12-15', '09:00', '17:00', 'PRESENT'),
('A102', 'E101', '2026-12-16', '09:00', '17:00', 'PRESENT'),
('A103', 'E101', '2026-12-17', NULL, NULL, 'WEEKEND'),
('A104', 'E102', '2026-12-15', '09:00', '17:00', 'PRESENT'),
('A105', 'E102', '2026-12-16', NULL, NULL, 'WEEKEND'),
('A106', 'E103', '2026-12-15', '09:00', '17:00', 'PRESENT'),
('A107', 'E103', '2026-12-16', '09:00', '17:00', 'PRESENT');

INSERT INTO leave_request
(request_id, employee_id, start_date, end_date, leave_type, status, reason)
VALUES
('LR101', 'E101', '2026-12-20', '2026-12-20', 'CASUAL', 'PENDING', 'Personal work'),
('LR102', 'E102', '2026-12-18', '2026-12-18', 'SICK', 'APPROVED', 'Medical appointment'),
('LR103', 'E103', '2026-12-17', '2026-12-17', 'ANNUAL', 'PENDING', 'Family function'),
('LR104', 'E104', '2026-12-22', '2026-12-22', 'CASUAL', 'PENDING', 'Personal work');
