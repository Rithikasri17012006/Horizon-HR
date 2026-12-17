
# Day 4 - HorizonHR Leave Balance Debugging

## Objective
Practise debugging a leave balance calculation in the
HorizonHR business logic.

## Concepts Practised
- Breakpoints
- Conditional breakpoints
- Variable inspection
- Watch expressions
- Step Into and Step Over
- Hot Code Replace

## Bug Scenario
An employee has 12 leave days and requests 3 days.
The expected remaining balance is 9, but the defective
implementation returns 10.

## Debugging Exercise
1. Place a breakpoint inside deductLeave().
2. Run LeaveBalanceDebugDemo in Debug mode.
3. Inspect currentBalance and requestedDays.
4. Add a watch expression for currentBalance.
5. Step through the calculation.
6. Identify and correct the deduction defect.
7. Run the program again to verify the expected result.

## Project Connection
This represents debugging a leave balance calculation
in HorizonHR's leave management functionality.
