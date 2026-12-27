package com.horizonhr.leave_service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "leave_balance")
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long employeeId;
    private String leaveType;
    private int totalDays;
    private int usedDays;

    public LeaveBalance() {}

    public Long getId() { return id; }
    public Long getEmployeeId() { return employeeId; }
    public String getLeaveType() { return leaveType; }
    public int getTotalDays() { return totalDays; }
    public int getUsedDays() { return usedDays; }

    public void setId(Long id) { this.id = id; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public void setLeaveType(String leaveType) { this.leaveType = leaveType; }
    public void setTotalDays(int totalDays) { this.totalDays = totalDays; }
    public void setUsedDays(int usedDays) { this.usedDays = usedDays; }
}