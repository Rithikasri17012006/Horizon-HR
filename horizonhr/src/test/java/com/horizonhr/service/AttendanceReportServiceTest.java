
package com.horizonhr.service;
import org.mockito.Mockito;
import com.horizonhr.dto.AttendanceDTO;
import com.horizonhr.entity.AttendanceEntity;
import com.horizonhr.entity.EmployeeEntity;
import com.horizonhr.enums.AttendanceStatus;
import com.horizonhr.repository.AttendanceRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceReportServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    private AttendanceReportService reportService;
    private List<EmployeeEntity> employees;

    @BeforeEach
    void setUp() {
        reportService = new AttendanceReportService(attendanceRepository);

        employees = List.of(
                new EmployeeEntity("E001", "Arun", "arun@example.com",
                        "Engineering", "M001", "EMPLOYEE"),
                new EmployeeEntity("E002", "Priya", "priya@example.com",
                        "Engineering", "M001", "EMPLOYEE"),
                new EmployeeEntity("E003", "Kavin", "kavin@example.com",
                        "Finance", "M002", "EMPLOYEE")
        );

        Mockito.lenient().when(attendanceRepository.findAll()).thenReturn(List.of(
                new AttendanceEntity(
                        "A001", "E001", LocalDate.of(2026, 10, 31),
                        LocalTime.of(9, 0), LocalTime.of(17, 0),
                        AttendanceStatus.PRESENT
                ),
                new AttendanceEntity(
                        "A002", "E002", LocalDate.of(2026, 10, 31),
                        LocalTime.of(9, 15), LocalTime.of(17, 10),
                        AttendanceStatus.PRESENT
                ),
                new AttendanceEntity(
                        "A003", "E003", LocalDate.of(2026, 10, 31),
                        LocalTime.of(9, 5), LocalTime.of(17, 5),
                        AttendanceStatus.PRESENT
                )
        ));
    }

    @Test
    void shouldReturnOnlyManagersTeamAttendance() {
        List<AttendanceDTO> result =
                reportService.getTeamAttendance("M001", employees);

        assertEquals(2, result.size());

        assertTrue(result.stream()
                .allMatch(a -> a.employeeId().equals("E001")
                        || a.employeeId().equals("E002")));
    }

    @Test
    void shouldReturnEmptyListWhenManagerHasNoTeam() {
        List<AttendanceDTO> result =
                reportService.getTeamAttendance("M999", employees);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectBlankManagerId() {
        assertThrows(IllegalArgumentException.class,
                () -> reportService.getTeamAttendance(" ", employees));
    }

    @Test
    void shouldRejectNullEmployeeList() {
        assertThrows(IllegalArgumentException.class,
                () -> reportService.getTeamAttendance("M001", null));
    }
}
