
# Day 27 – REST API Design Review
## Project: HorizonHR – HR Management System

## 1. Objective

Design RESTful APIs for employee, attendance and leave management.
Review badly designed endpoints and replace them with REST-compliant alternatives.

## 2. API Base URL

/api/v1

## 3. Resource Design

Main resources:
- employees
- attendance
- leave-requests
- departments

## 4. REST API Endpoint Design

### A. Employee Management

| Method | Endpoint | Purpose | Status Code |
|---|---|---|---|
| GET | /api/v1/employees | Retrieve all employees | 200 OK |
| GET | /api/v1/employees/{id} | Retrieve one employee | 200 OK |
| POST | /api/v1/employees | Create employee | 201 Created |
| PUT | /api/v1/employees/{id} | Replace employee details | 200 OK |
| PATCH | /api/v1/employees/{id} | Partially update employee | 200 OK |
| DELETE | /api/v1/employees/{id} | Delete employee | 204 No Content |

### B. Attendance Management

| Method | Endpoint | Purpose | Status Code |
|---|---|---|---|
| GET | /api/v1/attendance | Retrieve attendance records | 200 OK |
| GET | /api/v1/attendance/{id} | Retrieve one attendance record | 200 OK |
| POST | /api/v1/attendance/check-in | Record employee check-in | 201 Created |
| PATCH | /api/v1/attendance/{id}/check-out | Record check-out | 200 OK |
| GET | /api/v1/employees/{id}/attendance | Retrieve employee attendance | 200 OK |

### C. Leave Management

| Method | Endpoint | Purpose | Status Code |
|---|---|---|---|
| GET | /api/v1/leave-requests | Retrieve leave requests | 200 OK |
| GET | /api/v1/leave-requests/{id} | Retrieve one leave request | 200 OK |
| POST | /api/v1/leave-requests | Apply for leave | 201 Created |
| PATCH | /api/v1/leave-requests/{id}/approve | Approve leave | 200 OK |
| PATCH | /api/v1/leave-requests/{id}/reject | Reject leave | 200 OK |
| GET | /api/v1/employees/{id}/leave-requests | Retrieve employee leave history | 200 OK |

### D. Department Management

| Method | Endpoint | Purpose | Status Code |
|---|---|---|---|
| GET | /api/v1/departments | Retrieve departments | 200 OK |
| GET | /api/v1/departments/{id} | Retrieve department details | 200 OK |
| POST | /api/v1/departments | Create department | 201 Created |
| PUT | /api/v1/departments/{id} | Update department | 200 OK |
| DELETE | /api/v1/departments/{id} | Delete department | 204 No Content |

## 5. HTTP Status Codes

| Status Code | Meaning | HorizonHR Example |
|---|---|---|
| 200 | OK | Employee details retrieved |
| 201 | Created | New employee created |
| 204 | No Content | Employee deleted successfully |
| 400 | Bad Request | Invalid leave dates |
| 401 | Unauthorized | Missing or invalid authentication |
| 403 | Forbidden | Employee attempts an HR-only action |
| 404 | Not Found | Employee ID does not exist |
| 409 | Conflict | Overlapping leave request |
| 500 | Internal Server Error | Unexpected server failure |

## 6. Review of 10 Badly Designed Endpoints

| No. | Bad Endpoint | Problem | Correct Endpoint |
|---|---|---|---|
| 1 | GET /deleteEmployee?id=5 | GET should not delete data | DELETE /api/v1/employees/5 |
| 2 | GET /getAllEmployees | Uses action-based naming | GET /api/v1/employees |
| 3 | POST /createEmployee | Verb in resource URL | POST /api/v1/employees |
| 4 | GET /getEmployeeById?id=5 | Uses query parameter unnecessarily | GET /api/v1/employees/5 |
| 5 | POST /updateEmployee?id=5 | Wrong method for full update | PUT /api/v1/employees/5 |
| 6 | GET /approveLeave?id=10 | GET must not change state | PATCH /api/v1/leave-requests/10/approve |
| 7 | GET /markAttendance | GET must not create attendance | POST /api/v1/attendance/check-in |
| 8 | POST /employee/delete/5 | Incorrect resource/action structure | DELETE /api/v1/employees/5 |
| 9 | GET /employees/5/delete | Delete operation incorrectly represented | DELETE /api/v1/employees/5 |
| 10 | POST /rejectLeaveRequest/10 | Action-based URL and unclear resource | PATCH /api/v1/leave-requests/10/reject |

## 7. REST API Design Principles

1. Use nouns for resource names.
2. Use HTTP methods according to their purpose.
3. Use plural resource names consistently.
4. Use path variables to identify individual resources.
5. Use appropriate HTTP status codes.
6. GET requests should not modify server data.
7. Use versioning such as /api/v1.
8. Return meaningful error responses.
9. Support pagination for large collections.
10. Apply authentication and role-based authorization.

## 8. Example Error Response

When an employee does not exist:

{
  "status": 404,
  "error": "Employee Not Found",
  "message": "Employee with ID E999 does not exist",
  "path": "/api/v1/employees/E999"
}

## 9. Conclusion

This API design provides a consistent REST interface for HorizonHR. It uses resource-based URLs, appropriate HTTP methods and meaningful status codes to support employee, attendance and leave management.
