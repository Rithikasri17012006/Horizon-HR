
package com.horizonhr.service;

import com.horizonhr.dto.AttendanceDTO;
import com.horizonhr.entity.AttendanceEntity;
import com.horizonhr.entity.EmployeeEntity;
import com.horizonhr.repository.AttendanceRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AttendanceReportService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceReportService(
            AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    public List<AttendanceDTO> getTeamAttendance(
            String managerId,
            List<EmployeeEntity> employees) {

        if (managerId == null || managerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Manager ID is required");
        }

        if (employees == null) {
            throw new IllegalArgumentException(
                    "Employee list cannot be null");
        }

        Set<String> teamEmployeeIds = employees.stream()
                .filter(employee ->
                        managerId.equals(employee.getReportingManager()))
                .map(EmployeeEntity::getEmployeeId)
                .collect(Collectors.toSet());

        return attendanceRepository.findAll().stream()
                .filter(attendance ->
                        teamEmployeeIds.contains(attendance.getEmployeeId()))
                .map(this::toDTO)
                .toList();
    }

    private AttendanceDTO toDTO(AttendanceEntity entity) {
        return new AttendanceDTO(
                entity.getAttendanceId(),
                entity.getEmployeeId(),
                entity.getDate(),
                entity.getCheckInTime(),
                entity.getCheckOutTime(),
                entity.getStatus()
        );
    }
}
