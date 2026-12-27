package com.horizonhr.entity;

public class EmployeeLeaveRecord {

    private final String employeeId;
    private final String name;
    private final String department;
    private final int availableBalance;
    private final int attendancePercentage;

    public EmployeeLeaveRecord(String employeeId, String name, String department,
                               int availableBalance, int attendancePercentage) {
        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.availableBalance = availableBalance;
        this.attendancePercentage = attendancePercentage;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getAvailableBalance() {
        return availableBalance;
    }

    public int getAttendancePercentage() {
        return attendancePercentage;
    }
}
