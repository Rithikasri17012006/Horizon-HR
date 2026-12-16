# Day 27 – REST API Design Review

**Project:** HorizonHR – HR Management System  
**Task:** REST API design and endpoint review.

## 1. Objective

Design RESTful API endpoints for HorizonHR and identify problems in poorly designed endpoints. Replace them with resource-oriented URLs and appropriate HTTP methods.

## 2. Implementation

Designed REST APIs for four modules:

- Employee Management
- Attendance Management
- Leave Management
- Department Management

Defined HTTP methods, endpoint URLs, purposes and expected status codes.

## 3. Bad Endpoint Review

Reviewed 10 poorly designed endpoints and corrected them using REST principles.

Examples:

| Bad Endpoint | Correct Endpoint |
|---|---|
| GET /deleteEmployee?id=5 | DELETE /api/v1/employees/5 |
| GET /getAllEmployees | GET /api/v1/employees |
| POST /createEmployee | POST /api/v1/employees |
| GET /approveLeave?id=10 | PATCH /api/v1/leave-requests/10/approve |

## 4. Concepts Practised

- REST architecture
- Resource-based URL design
- HTTP methods: GET, POST, PUT, PATCH, DELETE
- HTTP status codes
- API versioning
- Error response design
- REST endpoint review

## 5. Deliverables

- `Day27_API_Design.md` – Complete API design and endpoint review.
- `README.md` – Task documentation.

## 6. Conclusion

Designed a RESTful API structure for HorizonHR and corrected 10 badly designed endpoints. This practical improves API consistency, readability and communication between frontend and backend services.