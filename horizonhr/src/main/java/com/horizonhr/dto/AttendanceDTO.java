
package com.horizonhr.dto;

import com.horizonhr.enums.AttendanceStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceDTO(
        String attendanceId,
        String employeeId,
        LocalDate date,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        AttendanceStatus status
) {}
