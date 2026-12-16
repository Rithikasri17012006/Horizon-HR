
-- =====================================================
-- HORIZONHR - DAY 22
-- TRANSACTIONS, COMMIT, ROLLBACK & CONCURRENCY
-- Database: MySQL
-- Module: Leave Management
-- =====================================================


-- PART 1: CREATE TABLES
-- Employee leave balance acts like a bank account.

CREATE DATABASE IF NOT EXISTS horizonhr_day22;
USE horizonhr_day22;

CREATE TABLE IF NOT EXISTS employee_leave_balance (
    employee_id VARCHAR(20) NOT NULL,
    leave_type VARCHAR(30) NOT NULL,
    available_days INT NOT NULL,
    PRIMARY KEY (employee_id, leave_type),
    CONSTRAINT chk_available_days CHECK (available_days >= 0)
) ENGINE = InnoDB;


CREATE TABLE IF NOT EXISTS day22_leave_request (
    request_id VARCHAR(20) PRIMARY KEY,
    employee_id VARCHAR(20) NOT NULL,
    leave_type VARCHAR(30) NOT NULL,
    days_requested INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
    CONSTRAINT chk_days_requested CHECK (days_requested > 0)
) ENGINE = InnoDB;


-- Initial employee balance: 10 casual leave days.

INSERT INTO employee_leave_balance
    (employee_id, leave_type, available_days)
VALUES
    ('E101', 'CASUAL', 10)
ON DUPLICATE KEY UPDATE
    available_days = 10;


-- =====================================================
-- PART 2: TRANSACTION WITH COMMIT
-- Deduct leave days and create a leave request.
-- Both operations should succeed together.
-- =====================================================

START TRANSACTION;

UPDATE employee_leave_balance
SET available_days = available_days - 2
WHERE employee_id = 'E101'
AND leave_type = 'CASUAL'
AND available_days >= 2;

INSERT INTO day22_leave_request
    (request_id, employee_id, leave_type, days_requested, status)
VALUES
    ('LR-COMMIT-001', 'E101', 'CASUAL', 2, 'APPROVED');

COMMIT;

-- Verify committed changes.

SELECT * FROM employee_leave_balance
WHERE employee_id = 'E101';

SELECT * FROM day22_leave_request;


-- =====================================================
-- PART 3: FORCED FAILURE WITH ROLLBACK
-- Deduct leave days, then deliberately insert a
-- duplicate request ID to cause a primary key error.
-- Execute the failed INSERT, then execute ROLLBACK.
-- =====================================================

START TRANSACTION;

UPDATE employee_leave_balance
SET available_days = available_days - 3
WHERE employee_id = 'E101'
AND leave_type = 'CASUAL'
AND available_days >= 3;

-- This INSERT deliberately fails because the request ID
-- already exists from Part 2.

INSERT INTO day22_leave_request
    (request_id, employee_id, leave_type, days_requested, status)
VALUES
    ('LR-COMMIT-001', 'E101', 'CASUAL', 3, 'APPROVED');

-- Execute this after observing the duplicate-key error.

ROLLBACK;

-- Verify that the balance is unchanged by the failed transaction.

SELECT * FROM employee_leave_balance
WHERE employee_id = 'E101';


-- =====================================================
-- PART 4: LOST UPDATE DEMONSTRATION
-- First reset the balance to 10.
-- Run this reset outside any active transaction.
-- =====================================================

UPDATE employee_leave_balance
SET available_days = 10
WHERE employee_id = 'E101'
AND leave_type = 'CASUAL';

SELECT * FROM employee_leave_balance;


-- =====================================================
-- PART 5: FIX LOST UPDATE USING SELECT FOR UPDATE
-- Perform this part manually in TWO MySQL sessions.
-- Follow the session instructions in the explanation.
-- =====================================================

-- SESSION 1:
START TRANSACTION;

SELECT available_days
FROM employee_leave_balance
WHERE employee_id = 'E101'
AND leave_type = 'CASUAL'
FOR UPDATE;

-- After obtaining the lock, deduct 3 days.

UPDATE employee_leave_balance
SET available_days = available_days - 3
WHERE employee_id = 'E101'
AND leave_type = 'CASUAL';

-- COMMIT only after Session 2 has attempted its locking SELECT.

COMMIT;


-- SESSION 2:
-- Start this while Session 1 still holds the row lock.

START TRANSACTION;

SELECT available_days
FROM employee_leave_balance
WHERE employee_id = 'E101'
AND leave_type = 'CASUAL'
FOR UPDATE;

-- This SELECT waits until Session 1 commits.
-- It then reads the latest balance.

UPDATE employee_leave_balance
SET available_days = available_days - 4
WHERE employee_id = 'E101'
AND leave_type = 'CASUAL'
AND available_days >= 4;

COMMIT;


-- Final verification after both sessions commit.

SELECT * FROM employee_leave_balance
WHERE employee_id = 'E101';
