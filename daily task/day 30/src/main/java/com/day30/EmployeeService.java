
package com.day30;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class EmployeeService {

    private final Map<Long, Employee> employees =
            new ConcurrentHashMap<>();

    private final Map<Long, List<Attendance>> attendanceRecords =
            new ConcurrentHashMap<>();

    public EmployeeService() {

        employees.put(101L, new Employee(
                101L, "Arun", "arun@horizonhr.com",
                "IT", "EMPLOYEE"));

        employees.put(102L, new Employee(
                102L, "Priya", "priya@horizonhr.com",
                "HR", "MANAGER"));

        employees.put(103L, new Employee(
                103L, "Kavin", "kavin@horizonhr.com",
                "Finance", "EMPLOYEE"));

        attendanceRecords.put(101L, new ArrayList<>(List.of(
                new Attendance(1L, 101L,
                        LocalDate.of(2026, 12, 15),
                        LocalTime.of(9, 0),
                        LocalTime.of(17, 0), "PRESENT"),
                new Attendance(2L, 101L,
                        LocalDate.of(2026, 12, 16),
                        LocalTime.of(9, 15),
                        LocalTime.of(17, 10), "PRESENT")
        )));

        attendanceRecords.put(102L, new ArrayList<>(List.of(
                new Attendance(3L, 102L,
                        LocalDate.of(2026, 12, 15),
                        LocalTime.of(9, 5),
                        LocalTime.of(17, 5), "PRESENT")
        )));

        attendanceRecords.put(103L, new ArrayList<>());
    }

    // Create employee
    public Employee createEmployee(EmployeeRequestDTO request) {

        Employee employee = new Employee(
                request.id(),
                request.name(),
                request.email(),
                request.department(),
                request.role()
        );

        Employee existing = employees.putIfAbsent(
                request.id(), employee);

        if (existing != null) {
            throw new ResponseStatusException(
                    CONFLICT, "Employee ID already exists");
        }

        return employee;
    }

    // Get all employees
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }

    // Get employee by ID
    public Employee getEmployee(Long id) {

        Employee employee = employees.get(id);

        if (employee == null) {
            throw new ResponseStatusException(
                    NOT_FOUND, "Employee not found");
        }

        return employee;
    }

    // Update employee
    public Employee updateEmployee(
            Long id, Map<String, Object> updates) {

        Employee employee = getEmployee(id);

        if (updates == null || updates.isEmpty()) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "No fields provided for update");
        }

        updates.forEach((field, value) -> {

            if (!(value instanceof String text)
                    || text.isBlank()) {
                throw new ResponseStatusException(
                        BAD_REQUEST,
                        "Employee field values must be non-empty strings");
            }

            switch (field) {
                case "name" -> employee.setName(text);
                case "email" -> employee.setEmail(text);
                case "department" -> employee.setDepartment(text);
                case "role" -> employee.setRole(text);

                default -> throw new ResponseStatusException(
                        BAD_REQUEST,
                        "Field cannot be updated: " + field);
            }
        });

        return employee;
    }

    // Get employee attendance
    public List<Attendance> getEmployeeAttendance(Long employeeId) {

        getEmployee(employeeId);

        return attendanceRecords.getOrDefault(
                employeeId, List.of());
    }
}
