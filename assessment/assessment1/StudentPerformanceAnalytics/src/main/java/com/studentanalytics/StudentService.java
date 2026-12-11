
package com.studentanalytics;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StudentService {

    private final List<Student> students = new ArrayList<>();

    // Add a student
    public void addStudent(Student student) {
        students.add(student);
    }

    // Display all students
    public void displayAllStudents() {
        students.forEach(System.out::println);
    }
    // Filter students scoring above 75%
    public List<Student> getHighPerformers() {
        Predicate<Student> highScore =
                student -> student.getAverageMarks() > 75;

        return students.stream()
                .filter(highScore)
                .toList();
    }
    // Calculate overall average marks
    public double calculateAverageMarks() {
        return students.stream()
                .mapToDouble(s -> s.getAverageMarks())
                .average()
                .orElse(0.0);
    }

    // Find student with highest total marks
    public Optional<Student> findTopper() {
        return students.stream()
                .max(Comparator.comparingDouble(s -> s.getTotalMarks()));
    }

    // Group students by department
    public Map<String, List<Student>> groupByDepartment() {
        return students.stream()
                .collect(Collectors.groupingBy(s -> s.getDepartment()));
    }

    // Sort students by total marks
    public List<Student> sortByTotalMarks() {
        return students.stream()
                .sorted((s1, s2) ->
                        Double.compare(s2.getTotalMarks(), s1.getTotalMarks()))
                .toList();
    }

    // Find student by ID using Optional
    public Optional<Student> findStudentById(int studentId) {
        return students.stream()
                .filter(student -> student.getStudentId() == studentId)
                .findFirst();
    }

    // Generate department-wise performance report
    public String generateDepartmentReport() {

        Map<String, List<Student>> departmentGroups = groupByDepartment();

        StringBuilder report = new StringBuilder();

        departmentGroups.forEach((department, studentList) -> {

            double average = studentList.stream()
                    .mapToDouble(s -> s.getAverageMarks())
                    .average()
                    .orElse(0.0);

            report.append("\nDepartment: ").append(department)
                    .append("\nTotal Students: ").append(studentList.size())
                    .append("\nAverage Performance: ")
                    .append(String.format("%.2f", average))
                    .append("%\n");
        });

        return report.toString();
    }

    // Generate report asynchronously
    public CompletableFuture<String> generateReportAsync() {
        return CompletableFuture.supplyAsync(this::generateDepartmentReport);
    }
}
