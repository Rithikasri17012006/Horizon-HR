package com.horizonhr.attendance_service.controller;
import org.springframework.web.server.ResponseStatusException;
import com.horizonhr.attendance_service.entity.Attendance;
import com.horizonhr.attendance_service.repository.AttendanceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.horizonhr.attendance_service.client.LeaveClient;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceRepository repository;
private final LeaveClient leaveClient;

public AttendanceController(
        AttendanceRepository repository,
        LeaveClient leaveClient) {

    this.repository = repository;
    this.leaveClient = leaveClient;
}

    public record CheckInRequest(Long employeeId) {}

    @PostMapping("/check-in")
@ResponseStatus(HttpStatus.CREATED)
public Attendance checkIn(
        @RequestBody CheckInRequest request,
        @RequestHeader("Authorization") String authorization) {

    LocalDate today = LocalDate.now();

    if (leaveClient.hasApprovedLeave(
        request.employeeId(), today, authorization)) {

    throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Employee is on approved leave today");
}

    if (repository.findByEmployeeIdAndAttendanceDate(
        request.employeeId(), today).isPresent()) {

    throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Employee has already checked in today");
}

    Attendance attendance = new Attendance();
    attendance.setEmployeeId(request.employeeId());
    attendance.setAttendanceDate(today);
    attendance.setCheckIn(LocalTime.now());
    attendance.setStatus("PRESENT");

    return repository.save(attendance);
}
    @PutMapping("/check-out/{employeeId}")
    public Attendance checkOut(@PathVariable Long employeeId) {

        Attendance attendance = repository
                .findByEmployeeIdAndAttendanceDate(
                        employeeId, LocalDate.now())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No check-in record found for today"));

        if (attendance.getCheckOut() != null) {
            throw new IllegalArgumentException(
                    "Employee has already checked out");
        }

        attendance.setCheckOut(LocalTime.now());

        return repository.save(attendance);
    }

    @GetMapping("/employee/{employeeId}")
    public List<Attendance> getEmployeeAttendance(
            @PathVariable Long employeeId) {

        return repository.findByEmployeeIdOrderByAttendanceDateDesc(
                employeeId);
    }

    @GetMapping("/date/{date}")
    public List<Attendance> getAttendanceByDate(
            @PathVariable LocalDate date) {

        return repository.findByAttendanceDate(date);
    }
}