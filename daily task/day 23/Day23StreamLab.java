
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class Day23StreamLab {

    record Employee(
            String employeeId,
            String name,
            String department
    ) {}

    record Attendance(
            String attendanceId,
            String employeeId,
            LocalDate date,
            String status
    ) {}

    record LeaveRequest(
            String requestId,
            String employeeId,
            LocalDate startDate,
            String status
    ) {}

    public static void main(String[] args) {

        List<Employee> employees = List.of(
                new Employee("E101", "Arun", "IT"),
                new Employee("E102", "Ravi", "IT"),
                new Employee("E103", "Meena", "HR"),
                new Employee("E104", "Kavi", "HR")
        );

        List<Attendance> attendanceRecords = List.of(
                new Attendance("A101", "E101",
                        LocalDate.of(2026, 12, 15), "PRESENT"),
                new Attendance("A102", "E101",
                        LocalDate.of(2026, 12, 16), "PRESENT"),
                new Attendance("A103", "E101",
                        LocalDate.of(2026, 12, 17), "WEEKEND"),
                new Attendance("A104", "E102",
                        LocalDate.of(2026, 12, 15), "PRESENT"),
                new Attendance("A105", "E102",
                        LocalDate.of(2026, 12, 16), "WEEKEND"),
                new Attendance("A106", "E103",
                        LocalDate.of(2026, 12, 15), "PRESENT"),
                new Attendance("A107", "E103",
                        LocalDate.of(2026, 12, 16), "PRESENT")
        );

        List<LeaveRequest> leaveRequests = List.of(
                new LeaveRequest("LR101", "E101",
                        LocalDate.of(2026, 12, 20), "PENDING"),
                new LeaveRequest("LR102", "E102",
                        LocalDate.of(2026, 12, 18), "APPROVED"),
                new LeaveRequest("LR103", "E103",
                        LocalDate.of(2026, 12, 17), "PENDING"),
                new LeaveRequest("LR104", "E104",
                        LocalDate.of(2026, 12, 22), "PENDING")
        );

        // PIPELINE 1:
        // Count employees department-wise.

        Map<String, Long> departmentCounts = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::department,
                        TreeMap::new,
                        Collectors.counting()
                ));

        System.out.println("1. Department-wise Employee Count");
        departmentCounts.forEach(
                (department, count) ->
                        System.out.println(department + " : " + count)
        );


        // PIPELINE 2:
        // Calculate present days for each employee.

        Map<String, Long> presentDays = attendanceRecords.stream()
                .filter(a -> a.status().equals("PRESENT"))
                .collect(Collectors.groupingBy(
                        Attendance::employeeId,
                        TreeMap::new,
                        Collectors.counting()
                ));

        System.out.println("\n2. Employee Present Days");
        presentDays.forEach(
                (employeeId, count) ->
                        System.out.println(employeeId + " : " + count)
        );


        // PIPELINE 3:
        // Find pending leave requests and sort by start date.

        List<LeaveRequest> pendingRequests = leaveRequests.stream()
                .filter(request ->
                        request.status().equals("PENDING"))
                .sorted(Comparator.comparing(
                        LeaveRequest::startDate))
                .toList();

        System.out.println("\n3. Pending Leave Requests");
        pendingRequests.forEach(request ->
                System.out.println(
                        request.requestId() + " | "
                                + request.employeeId() + " | "
                                + request.startDate()
                )
        );
    }
}
