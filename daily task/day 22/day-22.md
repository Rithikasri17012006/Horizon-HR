# Day 22 – Transaction Management and Concurrency Control

**Project:** HorizonHR – HR Management System  
**Module:** Leave Management  
**Topic:** COMMIT, ROLLBACK, Lost Update and SELECT FOR UPDATE  
**Database:** MySQL (Standalone Lab)

## 1. Objective

Implement transaction management and concurrency control using an employee leave-balance scenario inspired by HorizonHR's Leave Management module.

## 2. Problem Statement

When multiple leave requests are processed simultaneously, employee leave balances must remain accurate. The system must ensure that balance deductions and leave request creation happen together and prevent concurrent transactions from overwriting each other's updates.

## 3. Implementation

Created `Day22_Transaction_Lab.sql` with the following operations:

1. **Database Setup**
   - Created `employee_leave_balance` table.
   - Created `day22_leave_request` table.
   - Inserted initial employee leave-balance data.

2. **COMMIT**
   - Deducted leave days from an employee's balance.
   - Inserted the corresponding leave request.
   - Used `COMMIT` to save both operations.

3. **ROLLBACK**
   - Started a transaction and deducted leave days.
   - Triggered a duplicate primary-key error during leave-request insertion.
   - Used `ROLLBACK` to undo the balance deduction.

4. **Lost Update Demonstration**
   - Opened two MySQL sessions.
   - Simulated concurrent leave-balance updates.
   - Demonstrated how an outdated balance can overwrite another transaction's update.

5. **Concurrency Control**
   - Used `SELECT ... FOR UPDATE` to lock the employee's leave-balance row.
   - Ensured the second transaction waited until the first transaction committed.
   - Verified that both deductions were correctly applied.

## 4. Expected Results

| Operation | Expected balance |
|---|---:|
| Initial balance | 10 days |
| After successful COMMIT (2 days deducted) | 8 days |
| After failed transaction and ROLLBACK | 8 days |
| After concurrent deductions (3 + 4 days) without locking | 6 days (incorrect) |
| After concurrent deductions with SELECT FOR UPDATE | 3 days (correct) |

## 5. Concepts Practiced

- Database transactions
- Atomicity
- COMMIT and ROLLBACK
- Concurrent transactions
- Lost update problem
- Row-level locking
- SELECT FOR UPDATE
- MySQL InnoDB storage engine

## 6. Project Relevance

This implementation demonstrates how transaction management can be applied to HorizonHR's Leave Management module.

In the actual application, leave approval and leave-balance deduction should be performed within a transaction to prevent inconsistent employee leave balances when multiple approval operations occur simultaneously.

**Note:** This is a standalone MySQL lab implementation. HorizonHR's main application currently uses PostgreSQL.

## 7. Files