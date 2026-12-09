
-- HorizonHR Sample Seed Data
-- Database: PostgreSQL

-- 1. EMPLOYEE: 20 records

INSERT INTO employee
(employee_id, name, email, department, reporting_manager, role)
VALUES
('E001', 'Arun Kumar', 'arun@horizonhr.com', 'Human Resources', NULL, 'HR'),
('E002', 'Priya Sharma', 'priya@horizonhr.com', 'Engineering', NULL, 'MANAGER'),
('E003', 'Rahul Raj', 'rahul@horizonhr.com', 'Engineering', 'E002', 'EMPLOYEE'),
('E004', 'Divya S', 'divya@horizonhr.com', 'Engineering', 'E002', 'EMPLOYEE'),
('E005', 'Karthik M', 'karthik@horizonhr.com', 'Engineering', 'E002', 'EMPLOYEE'),
('E006', 'Sneha R', 'sneha@horizonhr.com', 'Engineering', 'E002', 'EMPLOYEE'),
('E007', 'Vijay Kumar', 'vijay@horizonhr.com', 'Human Resources', 'E001', 'EMPLOYEE'),
('E008', 'Meena P', 'meena@horizonhr.com', 'Human Resources', 'E001', 'EMPLOYEE'),
('E009', 'Ajay Kumar', 'ajay@horizonhr.com', 'Finance', 'E001', 'EMPLOYEE'),
('E010', 'Nithya S', 'nithya@horizonhr.com', 'Finance', 'E001', 'EMPLOYEE'),
('E011', 'Sanjay R', 'sanjay@horizonhr.com', 'Marketing', 'E001', 'EMPLOYEE'),
('E012', 'Anitha K', 'anitha@horizonhr.com', 'Marketing', 'E001', 'EMPLOYEE'),
('E013', 'Praveen M', 'praveen@horizonhr.com', 'Engineering', 'E002', 'EMPLOYEE'),
('E014', 'Lakshmi V', 'lakshmi@horizonhr.com', 'Engineering', 'E002', 'EMPLOYEE'),
('E015', 'Gokul S', 'gokul@horizonhr.com', 'Finance', 'E001', 'EMPLOYEE'),
('E016', 'Harini R', 'harini@horizonhr.com', 'Marketing', 'E001', 'EMPLOYEE'),
('E017', 'Manoj P', 'manoj@horizonhr.com', 'Engineering', 'E002', 'EMPLOYEE'),
('E018', 'Keerthana S', 'keerthana@horizonhr.com', 'Human Resources', 'E001', 'EMPLOYEE'),
('E019', 'Dinesh K', 'dinesh@horizonhr.com', 'Finance', 'E001', 'EMPLOYEE'),
('E020', 'Swetha M', 'swetha@horizonhr.com', 'Marketing', 'E001', 'EMPLOYEE');


-- 2. ATTENDANCE: 20 records

INSERT INTO attendance
(attendance_id, employee_id, attendance_date, check_in_time, check_out_time, status)
VALUES
('A001', 'E001', '2026-12-01', '09:00', '17:30', 'PRESENT'),
('A002', 'E002', '2026-12-01', '09:05', '17:30', 'PRESENT'),
('A003', 'E003', '2026-12-01', '09:10', '17:35', 'PRESENT'),
('A004', 'E004', '2026-12-01', '08:55', '17:30', 'PRESENT'),
('A005', 'E005', '2026-12-01', '09:00', '17:30', 'PRESENT'),
('A006', 'E006', '2026-12-01', '09:15', '17:40', 'PRESENT'),
('A007', 'E007', '2026-12-01', '09:00', '17:30', 'PRESENT'),
('A008', 'E008', '2026-12-01', '09:05', '17:30', 'PRESENT'),
('A009', 'E009', '2026-12-01', '08:50', '17:25', 'PRESENT'),
('A010', 'E010', '2026-12-01', '09:00', '17:30', 'PRESENT'),
('A011', 'E011', '2026-12-01', '09:10', '17:30', 'PRESENT'),
('A012', 'E012', '2026-12-01', '09:00', '17:30', 'PRESENT'),
('A013', 'E013', '2026-12-02', '09:05', '17:30', 'PRESENT'),
('A014', 'E014', '2026-12-02', '09:00', '17:30', 'PRESENT'),
('A015', 'E015', '2026-12-02', '09:20', '17:35', 'PRESENT'),
('A016', 'E016', '2026-12-02', '09:00', '17:30', 'PRESENT'),
('A017', 'E017', '2026-12-02', '08:55', '17:30', 'PRESENT'),
('A018', 'E018', '2026-12-02', '09:00', '17:30', 'PRESENT'),
('A019', 'E019', '2026-12-02', '09:10', '17:30', 'PRESENT'),
('A020', 'E020', '2026-12-02', '09:00', '17:30', 'PRESENT');


-- 3. LEAVE REQUEST: 20 records

INSERT INTO leave_request
(request_id, employee_id, start_date, end_date, leave_type, status, reason)
VALUES
('L001', 'E003', '2026-12-10', '2026-12-10', 'CASUAL', 'PENDING', 'Personal work'),
('L002', 'E004', '2026-12-11', '2026-12-12', 'SICK', 'APPROVED', 'Medical appointment'),
('L003', 'E005', '2026-12-14', '2026-12-14', 'CASUAL', 'REJECTED', 'Personal reason'),
('L004', 'E006', '2026-12-15', '2026-12-16', 'ANNUAL', 'PENDING', 'Family function'),
('L005', 'E007', '2026-12-17', '2026-12-17', 'SICK', 'APPROVED', 'Not feeling well'),
('L006', 'E008', '2026-12-18', '2026-12-18', 'CASUAL', 'PENDING', 'Personal work'),
('L007', 'E009', '2026-12-21', '2026-12-22', 'ANNUAL', 'APPROVED', 'Family trip'),
('L008', 'E010', '2026-12-23', '2026-12-23', 'CASUAL', 'REJECTED', 'Work requirement'),
('L009', 'E011', '2026-12-24', '2026-12-24', 'SICK', 'PENDING', 'Health reason'),
('L010', 'E012', '2026-12-28', '2026-12-29', 'ANNUAL', 'APPROVED', 'Personal travel'),
('L011', 'E013', '2026-12-30', '2026-12-30', 'CASUAL', 'PENDING', 'Personal work'),
('L012', 'E014', '2027-01-04', '2027-01-05', 'SICK', 'APPROVED', 'Medical rest'),
('L013', 'E015', '2027-01-06', '2027-01-06', 'CASUAL', 'REJECTED', 'Insufficient notice'),
('L014', 'E016', '2027-01-07', '2027-01-08', 'ANNUAL', 'PENDING', 'Family event'),
('L015', 'E017', '2027-01-11', '2027-01-11', 'CASUAL', 'APPROVED', 'Personal work'),
('L016', 'E018', '2027-01-12', '2027-01-12', 'SICK', 'PENDING', 'Not feeling well'),
('L017', 'E019', '2027-01-13', '2027-01-14', 'ANNUAL', 'APPROVED', 'Vacation'),
('L018', 'E020', '2027-01-18', '2027-01-18', 'CASUAL', 'REJECTED', 'Team availability'),
('L019', 'E003', '2027-01-19', '2027-01-19', 'SICK', 'PENDING', 'Medical appointment'),
('L020', 'E004', '2027-01-20', '2027-01-21', 'ANNUAL', 'APPROVED', 'Family function');
