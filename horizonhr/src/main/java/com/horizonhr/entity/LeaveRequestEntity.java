
package com.horizonhr.entity;

import com.horizonhr.enums.LeaveStatus;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "leave_request")
public class LeaveRequestEntity {

    @Id
    @Column(name = "request_id", length = 20)
    private String requestId;

    @Column(name = "employee_id", nullable = false, length = 20)
    private String employeeId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "leave_type", nullable = false, length = 30)
    private String leaveType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveStatus status;

    @Column(length = 500)
    private String reason;

    protected LeaveRequestEntity() {
    }

    public LeaveRequestEntity(String requestId, String employeeId,
                              LocalDate startDate, LocalDate endDate,
                              String leaveType, LeaveStatus status,
                              String reason) {
        this.requestId = requestId;
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.leaveType = leaveType;
        this.status = status;
        this.reason = reason;
    }

    public String getRequestId() { return requestId; }
    public String getEmployeeId() { return employeeId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getLeaveType() { return leaveType; }
    public LeaveStatus getStatus() { return status; }
    public String getReason() { return reason; }

    public void setStatus(LeaveStatus status) {
        this.status = status;
    }
}
