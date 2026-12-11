
package com.horizonhr.controller;

import com.horizonhr.dto.EmployeeDTO;
import com.horizonhr.entity.EmployeeEntity;
import com.horizonhr.repository.EmployeeRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public EmployeeDTO getEmployee(@PathVariable String id) {
        EmployeeEntity employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        return toDTO(employee);
    }

    private EmployeeDTO toDTO(EmployeeEntity employee) {
        return new EmployeeDTO(
                employee.getEmployeeId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getReportingManager(),
                employee.getRole()
        );
    }
}
