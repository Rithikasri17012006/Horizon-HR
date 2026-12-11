
package com.horizonhr.controller;

import com.horizonhr.dto.AttendanceDTO;
import com.horizonhr.entity.EmployeeEntity;
import com.horizonhr.repository.AttendanceRepository;
import com.horizonhr.repository.EmployeeRepository;
import com.horizonhr.service.AttendanceReportService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceReportService reportService;

    public AttendanceController(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository,
            AttendanceReportService reportService) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
        this.reportService = reportService;
    }

    @GetMapping
    public List<AttendanceDTO> getAllAttendance() {
        return attendanceRepository.findAll()
                .stream()
                .map(attendance -> new AttendanceDTO(
                        attendance.getAttendanceId(),
                        attendance.getEmployeeId(),
                        attendance.getDate(),
                        attendance.getCheckInTime(),
                        attendance.getCheckOutTime(),
                        attendance.getStatus()
                ))
                .toList();
    }

    @GetMapping("/team/{managerId}")
    public List<AttendanceDTO> getTeamAttendance(
            @PathVariable String managerId) {

        List<EmployeeEntity> employees = employeeRepository.findAll();

        return reportService.getTeamAttendance(managerId, employees);
    }
}
