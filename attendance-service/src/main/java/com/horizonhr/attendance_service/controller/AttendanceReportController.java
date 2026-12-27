package com.horizonhr.attendance_service.controller;

import com.horizonhr.attendance_service.service.AttendanceReportService;
import com.horizonhr.attendance_service.service.AttendanceReportService.MonthlyReport;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/reports")
public class AttendanceReportController {

    private final AttendanceReportService reportService;

    public AttendanceReportController(
            AttendanceReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/attendance/monthly")
    public MonthlyReport getMonthlyReport(
            @RequestParam Long employeeId,
            @RequestParam int year,
            @RequestParam int month) {

        if (month < 1 || month > 12 || year < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid month or year");
        }

        return reportService.getMonthlyReport(
                employeeId, year, month);
    }
}