-- ASSIGNMENT 5: Student Course Enrollment Database

-- Create Student table
CREATE TABLE Student (
                         student_id INT PRIMARY KEY,
                         student_name VARCHAR(100) NOT NULL,
                         email VARCHAR(100) UNIQUE,
                         age INT,
                         department VARCHAR(50)
);

-- Create Course table
CREATE TABLE Course (
                        course_id INT PRIMARY KEY,
                        course_name VARCHAR(100) NOT NULL,
                        credits INT NOT NULL
);

-- Create Enrollment table
CREATE TABLE Enrollment (
                            enrollment_id INT PRIMARY KEY,
                            student_id INT REFERENCES Student(student_id),
                            course_id INT REFERENCES Course(course_id),
                            enrollment_date DATE NOT NULL,
                            marks DECIMAL(5,2)
);
-- insert data
INSERT INTO Student VALUES
                        (1, 'Arun', 'arun@gmail.com', 20, 'CSE'),
                        (2, 'Priya', 'priya@gmail.com', 21, 'IT'),
                        (3, 'Karthik', 'karthik@gmail.com', 20, 'CSE'),
                        (4, 'Divya', 'divya@gmail.com', 22, 'ECE'),
                        (5, 'Rahul', 'rahul@gmail.com', 21, 'IT'),
                        (6, 'Sneha', 'sneha@gmail.com', 20, 'CSE'),
                        (7, 'Vikram', 'vikram@gmail.com', 23, 'EEE'),
                        (8, 'Ananya', 'ananya@gmail.com', 21, 'ECE'),
                        (9, 'Rohan', 'rohan@gmail.com', 22, 'CSE'),
                        (10, 'Meena', 'meena@gmail.com', 20, 'IT');

-- Insert 5 courses
INSERT INTO Course VALUES
                       (101, 'Java Programming', 4),
                       (102, 'Database Management', 3),
                       (103, 'Web Development', 3),
                       (104, 'Data Structures', 4),
                       (105, 'Computer Networks', 3);


INSERT INTO Enrollment VALUES
                           (1, 1, 101, '2026-01-10', 85),
                           (2, 1, 102, '2026-01-11', 90),
                           (3, 2, 101, '2026-01-10', 78),
                           (4, 2, 103, '2026-01-12', 88),
                           (5, 3, 102, '2026-01-11', 92),
                           (6, 3, 104, '2026-01-13', 75),
                           (7, 4, 103, '2026-01-12', 81),
                           (8, 5, 101, '2026-01-10', 69),
                           (9, 5, 105, '2026-01-14', 73),
                           (10, 6, 104, '2026-01-13', 95),
                           (11, 7, 105, '2026-01-14', 80),
                           (12, 8, 103, '2026-01-12', 87),
                           (13, 9, 102, '2026-01-11', 76),
                           (14, 10, 101, '2026-01-10', 89);
-- 1. WHERE: Find students from CSE department
SELECT *
FROM Student
WHERE department = 'CSE';

-- 2. IN: Find students from CSE and IT departments
SELECT *
FROM Student
WHERE department IN ('CSE', 'IT');

-- 3. BETWEEN: Find students aged between 20 and 22
SELECT *
FROM Student
WHERE age BETWEEN 20 AND 22;

-- 4. LIKE: Find students whose names start with 'A'
SELECT *
FROM Student
WHERE student_name LIKE 'A%';
-- 1. INNER JOIN: Display students enrolled in courses
SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.marks
FROM Student s
         INNER JOIN Enrollment e
                    ON s.student_id = e.student_id
         INNER JOIN Course c
                    ON e.course_id = c.course_id;

-- 2. LEFT JOIN: Display all students,
-- including students who have not enrolled in any course
SELECT
    s.student_id,
    s.student_name,
    c.course_name
FROM Student s
         LEFT JOIN Enrollment e
                   ON s.student_id = e.student_id
         LEFT JOIN Course c
                   ON e.course_id = c.course_id;
-- 1. Count students enrolled in each course
SELECT
    c.course_name,
    COUNT(e.student_id) AS total_students
FROM Course c
         LEFT JOIN Enrollment e
                   ON c.course_id = e.course_id
GROUP BY c.course_name;

-- 2. Calculate average marks for each course
SELECT
    c.course_name,
    AVG(e.marks) AS average_marks
FROM Course c
         INNER JOIN Enrollment e
                    ON c.course_id = e.course_id
GROUP BY c.course_name;

-- 3. Display courses with more than 2 enrolled students
SELECT
    c.course_name,
    COUNT(e.student_id) AS total_students
FROM Course c
         INNER JOIN Enrollment e
                    ON c.course_id = e.course_id
GROUP BY c.course_name
HAVING COUNT(e.student_id) > 2;
-- TRANSACTION 1: COMMIT

BEGIN;

INSERT INTO Student
VALUES (11, 'TestCommit', 'commit@gmail.com', 21, 'CSE');

COMMIT;

-- Verify committed record
SELECT * FROM Student
WHERE student_id = 11;


-- TRANSACTION 2: ROLLBACK

BEGIN;

INSERT INTO Student
VALUES (12, 'TestRollback', 'rollback@gmail.com', 22, 'IT');

ROLLBACK;

-- Verify rolled-back record
SELECT * FROM Student
WHERE student_id = 12;