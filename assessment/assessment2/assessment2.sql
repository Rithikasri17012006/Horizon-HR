
-- =====================================================
-- ASSESSMENT 2
-- ONLINE COURSE ENROLLMENT AND ANALYTICS MANAGEMENT
-- DATABASE: PostgreSQL
-- =====================================================

-- Drop existing objects to allow a fresh execution
DROP VIEW IF EXISTS StudentCoursePaymentView;
DROP TABLE IF EXISTS Payment CASCADE;
DROP TABLE IF EXISTS Enrollment CASCADE;
DROP TABLE IF EXISTS Course CASCADE;
DROP TABLE IF EXISTS Student CASCADE;

-- =====================================================
-- 1. CREATE TABLES
-- =====================================================

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    admission_date DATE NOT NULL
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10,2) NOT NULL
        CHECK (course_fee > 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL REFERENCES Student(student_id),
    course_id INT NOT NULL REFERENCES Course(course_id),
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL
        CHECK (status IN ('Enrolled', 'Completed', 'Cancelled'))
);

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL REFERENCES Enrollment(enrollment_id),
    amount DECIMAL(10,2) NOT NULL CHECK (amount >= 0),
    payment_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL
        CHECK (payment_status IN ('Successful', 'Pending', 'Failed'))
);

-- =====================================================
-- 2. INSERT SAMPLE RECORDS
-- =====================================================

-- Insert 10 students

INSERT INTO Student VALUES
(1, 'Arun', 'CSE', 'arun@gmail.com', '2025-06-10'),
(2, 'Priya', 'IT', 'priya@gmail.com', '2025-06-12'),
(3, 'Karthik', 'ECE', 'karthik@gmail.com', '2025-06-15'),
(4, 'Divya', 'CSE', 'divya@gmail.com', '2025-06-18'),
(5, 'Rahul', 'IT', 'rahul@gmail.com', '2025-06-20'),
(6, 'Sneha', 'EEE', 'sneha@gmail.com', '2025-06-22'),
(7, 'Vikram', 'CSE', 'vikram@gmail.com', '2025-06-25'),
(8, 'Ananya', 'ECE', 'ananya@gmail.com', '2025-06-27'),
(9, 'Rohan', 'IT', 'rohan@gmail.com', '2025-06-29'),
(10, 'Meena', 'CSE', 'meena@gmail.com', '2025-07-01');

-- Insert 5 courses

INSERT INTO Course VALUES
(101, 'Java Programming', 'Programming', 8000),
(102, 'Python Development', 'Programming', 10000),
(103, 'Database Management', 'Database', 6000),
(104, 'Web Development', 'Web Technology', 15000),
(105, 'Data Science', 'Analytics', 20000);

-- Insert 15 enrollment records

INSERT INTO Enrollment VALUES
(1, 1, 101, '2026-01-05', 'Completed'),
(2, 1, 102, '2026-01-06', 'Enrolled'),
(3, 2, 101, '2026-01-07', 'Enrolled'),
(4, 2, 103, '2026-01-08', 'Completed'),
(5, 3, 102, '2026-01-09', 'Enrolled'),
(6, 3, 104, '2026-01-10', 'Enrolled'),
(7, 4, 101, '2026-01-11', 'Completed'),
(8, 4, 105, '2026-01-12', 'Enrolled'),
(9, 5, 102, '2026-01-13', 'Enrolled'),
(10, 5, 103, '2026-01-14', 'Completed'),
(11, 6, 104, '2026-01-15', 'Enrolled'),
(12, 7, 101, '2026-01-16', 'Enrolled'),
(13, 8, 102, '2026-01-17', 'Completed'),
(14, 9, 103, '2026-01-18', 'Enrolled'),
(15, 9, 105, '2026-01-19', 'Enrolled');

-- Insert corresponding payment records

INSERT INTO Payment VALUES
(1, 1, 8000, '2026-01-05', 'Successful'),
(2, 2, 10000, '2026-01-06', 'Pending'),
(3, 3, 8000, '2026-01-07', 'Successful'),
(4, 4, 6000, '2026-01-08', 'Successful'),
(5, 5, 10000, '2026-01-09', 'Failed'),
(6, 6, 15000, '2026-01-10', 'Pending'),
(7, 7, 8000, '2026-01-11', 'Successful'),
(8, 8, 20000, '2026-01-12', 'Successful'),
(9, 9, 10000, '2026-01-13', 'Pending'),
(10, 10, 6000, '2026-01-14', 'Successful'),
(11, 11, 15000, '2026-01-15', 'Successful'),
(12, 12, 8000, '2026-01-16', 'Successful'),
(13, 13, 10000, '2026-01-17', 'Successful'),
(14, 14, 6000, '2026-01-18', 'Failed'),
(15, 15, 20000, '2026-01-19', 'Successful');

-- =====================================================
-- 3. WHERE: Students from a particular department
-- =====================================================

SELECT *
FROM Student
WHERE department = 'CSE';

-- =====================================================
-- 4. BETWEEN: Courses with fees between 5000 and 20000
-- =====================================================

SELECT *
FROM Course
WHERE course_fee BETWEEN 5000 AND 20000;

-- =====================================================
-- 5. INNER JOIN: Students enrolled in multiple courses
-- =====================================================

SELECT
    s.student_id,
    s.student_name,
    c.course_name
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
WHERE s.student_id IN (
    SELECT student_id
    FROM Enrollment
    GROUP BY student_id
    HAVING COUNT(course_id) > 1
)
ORDER BY s.student_id;

-- =====================================================
-- 6. LEFT JOIN: All students including those not enrolled
-- =====================================================

SELECT
    s.student_id,
    s.student_name,
    c.course_name
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id
LEFT JOIN Course c
    ON e.course_id = c.course_id
ORDER BY s.student_id;

-- =====================================================
-- 7. GROUP BY: Course-wise enrollment report
-- =====================================================

SELECT
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY total_enrollments DESC;

-- =====================================================
-- 8. HAVING: Courses with more than 3 enrollments
-- =====================================================

SELECT
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

-- =====================================================
-- 9. SUM: Total revenue from successful payments
-- =====================================================

SELECT
    SUM(amount) AS total_revenue
FROM Payment
WHERE payment_status = 'Successful';

-- =====================================================
-- 10. CREATE VIEW
-- =====================================================

CREATE VIEW StudentCoursePaymentView AS
SELECT
    s.student_name,
    c.course_name,
    e.enrollment_date,
    p.payment_status
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
LEFT JOIN Payment p
    ON e.enrollment_id = p.enrollment_id;

-- Display the view

SELECT * FROM StudentCoursePaymentView;

-- =====================================================
-- 11. CREATE INDEX
-- =====================================================

CREATE INDEX idx_enrollment_student_id
ON Enrollment(student_id);

-- Test index-related search query

SELECT *
FROM Enrollment
WHERE student_id = 1;

-- =====================================================
-- 12. TRANSACTION: COMMIT
-- =====================================================

BEGIN;

INSERT INTO Student VALUES
(11, 'TestCommit', 'CSE', 'commit@gmail.com', '2026-02-01');

COMMIT;

-- Verify committed record

SELECT *
FROM Student
WHERE student_id = 11;

-- =====================================================
-- TRANSACTION: ROLLBACK
-- =====================================================

BEGIN;

INSERT INTO Student VALUES
(12, 'TestRollback', 'IT', 'rollback@gmail.com', '2026-02-02');

ROLLBACK;

-- Verify rolled-back record (should return no rows)

SELECT *
FROM Student
WHERE student_id = 12;

-- =====================================================
-- 13. IDENTIFY STUDENTS WITH INCOMPLETE PAYMENTS
-- =====================================================

SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    p.payment_status
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
LEFT JOIN Payment p
    ON e.enrollment_id = p.enrollment_id
WHERE p.payment_id IS NULL
   OR p.payment_status <> 'Successful'
ORDER BY s.student_id;
