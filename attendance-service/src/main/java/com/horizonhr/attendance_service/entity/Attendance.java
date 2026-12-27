
package com.horizonhr.attendance_service.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
    name = "attendance",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"employee_id", "attendance_date"}
    )
)
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attendanceId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    private LocalTime checkIn;
    private LocalTime checkOut;

    private String status;

    public Attendance() {}

    public Long getAttendanceId() { return attendanceId; }
    public Long getEmployeeId() { return employeeId; }
    public LocalDate getAttendanceDate() { return attendanceDate; }
    public LocalTime getCheckIn() { return checkIn; }
    public LocalTime getCheckOut() { return checkOut; }
    public String getStatus() { return status; }

    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public void setAttendanceDate(LocalDate date) { this.attendanceDate = date; }
    public void setCheckIn(LocalTime checkIn) { this.checkIn = checkIn; }
    public void setCheckOut(LocalTime checkOut) { this.checkOut = checkOut; }
    public void setStatus(String status) { this.status = status; }
}
