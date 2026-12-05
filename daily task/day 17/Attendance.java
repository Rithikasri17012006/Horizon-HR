
package com.horizonhr.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Attendance {
    private String attendanceId;
    private String employeeId;
    private LocalDate date;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private AttendanceStatus status;

    public Attendance(String attendanceId, String employeeId,
                      LocalDate date, LocalTime checkInTime,
                      LocalTime checkOutTime, AttendanceStatus status) {
        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.date = date;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.status = status;
    }

    public String getAttendanceId() {
        return attendanceId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getCheckInTime() {
        return checkInTime;
    }

    public LocalTime getCheckOutTime() {
        return checkOutTime;
    }

    public AttendanceStatus getStatus() {
        return status;
    }
}
