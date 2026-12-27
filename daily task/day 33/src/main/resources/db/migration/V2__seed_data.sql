INSERT INTO departments (code, name, location)
VALUES
    ('ENG', 'Engineering', 'Chennai'),
    ('HR', 'Human Resources', 'Bengaluru'),
    ('FIN', 'Finance', 'Hyderabad'),
    ('OPS', 'Operations', 'Pune');

INSERT INTO employees (employee_code, name, email, role, leave_balance, department_id, version)
VALUES
    ('HHR-001', 'Aarav Sharma', 'aarav.sharma@horizonhr.com', 'MANAGER', 18, 1, 0),
    ('HHR-002', 'Priya Nair', 'priya.nair@horizonhr.com', 'EMPLOYEE', 12, 1, 0),
    ('HHR-003', 'Vikram Rao', 'vikram.rao@horizonhr.com', 'EMPLOYEE', 10, 1, 0),
    ('HHR-004', 'Karthik Menon', 'karthik.menon@horizonhr.com', 'HR', 15, 2, 0),
    ('HHR-005', 'Neha Kulkarni', 'neha.kulkarni@horizonhr.com', 'EMPLOYEE', 9, 2, 0),
    ('HHR-006', 'Meera Krishnan', 'meera.krishnan@horizonhr.com', 'EMPLOYEE', 14, 3, 0),
    ('HHR-007', 'Rohan Verma', 'rohan.verma@horizonhr.com', 'MANAGER', 16, 4, 0),
    ('HHR-008', 'Ananya Iyer', 'ananya.iyer@horizonhr.com', 'ADMIN', 20, 4, 0);

INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, days_requested, status, reason)
VALUES
    (2, 'ANNUAL', '2027-01-11', '2027-01-13', 3, 'PENDING', 'Family function'),
    (3, 'SICK', '2027-01-18', '2027-01-19', 2, 'PENDING', 'Medical appointment'),
    (5, 'ANNUAL', '2027-02-01', '2027-02-15', 11, 'PENDING', 'Extended travel (exceeds balance)');
