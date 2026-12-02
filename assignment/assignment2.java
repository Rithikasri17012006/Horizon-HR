
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Assignment2 {

    // Student class
    static class Student {
        private int studentId;
        private String name;
        private int marks;

        public Student(int studentId, String name, int marks) {
            this.studentId = studentId;
            this.name = name;
            this.marks = marks;
        }

        public int getStudentId() {
            return studentId;
        }

        public String getName() {
            return name;
        }

        public int getMarks() {
            return marks;
        }
    }

    // Switch expression to assign grades
    public static String getGrade(int marks) {
        return switch (marks / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }

    public static void main(String[] args) {

        // Store 10 students
        List<Student> students = Arrays.asList(
            new Student(101, "Arun", 85),
            new Student(102, "Priya", 45),
            new Student(103, "Kavin", 67),
            new Student(104, "Meena", 39),
            new Student(105, "Rahul", 90),
            new Student(106, "Divya", 50),
            new Student(107, "Vijay", 72),
            new Student(108, "Anu", 30),
            new Student(109, "Hari", 55),
            new Student(110, "Nila", 48)
        );

        // Task 1: Stream pipeline

        long passedCount = students.stream()
                .filter(student -> student.getMarks() >= 50)
                .count();

        int highestMark = students.stream()
                .mapToInt(Student::getMarks)
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToInt(Student::getMarks)
                .average()
                .orElse(0.0);

        // Task 2: Optional student search

        String searchName = "Meena";

        Optional<Student> result = students.stream()
                .filter(student ->
                        student.getName().equalsIgnoreCase(searchName))
                .findFirst();

        String searchMessage = result
                .map(student -> "Found: " + student.getName()
                        + ", Marks: " + student.getMarks())
                .orElse("Student not found: " + searchName);

        // Task 3: Generate student report

        String studentDetails = students.stream()
                .map(student -> student.getName()
                        + " | Marks: " + student.getMarks()
                        + " | Grade: " + getGrade(student.getMarks()))
                .collect(Collectors.joining("\n"));

        String report = """
                ===== STUDENT REPORT =====

                Total Students: %d
                Passed Students: %d
                Highest Mark: %d
                Average Mark: %.2f

                Student Search:
                %s

                Student Grades:
                %s
                ==========================
                """.formatted(
                    students.size(),
                    passedCount,
                    highestMark,
                    averageMark,
                    searchMessage,
                    studentDetails
                );

        System.out.println(report);
    }
}
