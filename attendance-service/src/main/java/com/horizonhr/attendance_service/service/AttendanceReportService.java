package com.horizonhr.attendance_service.service;

import com.horizonhr.attendance_service.entity.Attendance;
import com.horizonhr.attendance_service.repository.AttendanceRepository;

import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

@Service
public class AttendanceReportService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceReportService(
            AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    public record MonthlyReport(
            Long employeeId,
            int year,
            int month,
            long totalDaysPresent,
            long totalCompletedCheckouts) {
    }

    public MonthlyReport getMonthlyReport(
            Long employeeId, int year, int month) {

        YearMonth yearMonth = YearMonth.of(year, month);

        List<Attendance> records =
                attendanceRepository
                    .findByEmployeeIdAndAttendanceDateBetween(
                            employeeId,
                            yearMonth.atDay(1),
                            yearMonth.atEndOfMonth());

        long daysPresent = records.stream()
                .filter(a -> "PRESENT".equals(a.getStatus()))
                .count();

        long completedCheckouts = records.stream()
                .filter(a -> a.getCheckOut() != null)
                .count();

        return new MonthlyReport(
                employeeId,
                year,
                month,
                daysPresent,
                completedCheckouts);
    }
}