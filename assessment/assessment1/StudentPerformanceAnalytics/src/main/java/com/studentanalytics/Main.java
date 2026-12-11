
package com.studentanalytics;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class Main {

    public static void main(String[] args) {

        StudentService service = new StudentService();

        // Add 10 student records
        List<Student> students = List.of(
                new Student(1, "Arun", "CSE", 5, 85, 90, 88),
                new Student(2, "Priya", "IT", 5, 78, 82, 80),
                new Student(3, "Karthik", "CSE", 5, 92, 95, 91),
                new Student(4, "Divya", "ECE", 5, 65, 70, 72),
                new Student(5, "Rahul", "IT", 5, 88, 84, 86),
                new Student(6, "Sneha", "CSE", 5, 95, 92, 98),
                new Student(7, "Vikram", "EEE", 5, 60, 68, 65),
                new Student(8, "Ananya", "ECE", 5, 80, 85, 82),
                new Student(9, "Rohan", "CSE", 5, 75, 78, 80),
                new Student(10, "Meena", "IT", 5, 90, 88, 92)
        );

        students.forEach(service::addStudent);

        // 1. Display all students
        System.out.println("\n--- ALL STUDENTS ---");
        service.displayAllStudents();

        // 2. Students scoring above 75%
        System.out.println("\n--- HIGH PERFORMERS ---");
        service.getHighPerformers().forEach(System.out::println);

        // 3. Overall average
        System.out.println("\n--- OVERALL AVERAGE ---");
        System.out.printf("%.2f%%%n", service.calculateAverageMarks());

        // 4. Highest scorer
        System.out.println("\n--- TOPPER ---");
        service.findTopper()
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("No student records found")
                );

        // 5. Department-wise grouping
        System.out.println("\n--- GROUP BY DEPARTMENT ---");
        Map<String, List<Student>> groups = service.groupByDepartment();

        groups.forEach((department, list) -> {
            System.out.println(department + ":");
            list.forEach(System.out::println);
        });

        // 6. Sort by total marks
        System.out.println("\n--- STUDENTS SORTED BY TOTAL MARKS ---");
        service.sortByTotalMarks().forEach(System.out::println);

        // 7. Optional: Find student by ID
        System.out.println("\n--- SEARCH STUDENT ---");
        service.findStudentById(5)
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Student not found")
                );

        // 8. Department-wise performance report
        System.out.println("\n--- DEPARTMENT PERFORMANCE REPORT ---");

        CompletableFuture<String> report =
                service.generateReportAsync();

        report.thenAccept(System.out::println).join();

        System.out.println("\n--- APPLICATION COMPLETED ---");
    }
}
