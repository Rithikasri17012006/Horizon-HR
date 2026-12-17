
package com.day28;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // JSON or XML based on Accept header
    @GetMapping(
            value = "/employees",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping(
            value = "/employees/{id}",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public Employee getEmployee(@PathVariable Long id) {
        return employeeService.getEmployee(id);
    }

    // PATCH: partial employee update
    @PatchMapping(
            value = "/employees/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public Employee updateEmployee(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {

        return employeeService.updateEmployee(id, updates);
    }

    // Nested endpoint: employee -> attendance
    @GetMapping(
            value = "/employees/{id}/attendance",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public List<Attendance> getEmployeeAttendance(
            @PathVariable Long id) {

        return employeeService.getEmployeeAttendance(id);
    }
}
