
package com.horizonhr.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee")
public class EmployeeEntity {

    @Id
    @Column(name = "employee_id", length = 20)
    private String employeeId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(name = "reporting_manager", length = 20)
    private String reportingManager;

    @Column(nullable = false, length = 30)
    private String role;

    protected EmployeeEntity() {
    }

    public EmployeeEntity(String employeeId, String name, String email,
                          String department, String reportingManager, String role) {
        this.employeeId = employeeId;
        this.name = name;
        this.email = email;
        this.department = department;
        this.reportingManager = reportingManager;
        this.role = role;
    }

    public String getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getReportingManager() { return reportingManager; }
    public String getRole() { return role; }
}
