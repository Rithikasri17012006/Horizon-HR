
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Consumer;

class Student {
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

public class Assignment1 {

    public static void main(String[] args) {

        // Store at least 10 students in a collection
        List<Student> students = Arrays.asList(
            new Student(101, "vani", 85),
            new Student(102, "kalai", 45),
            new Student(103, "harsha", 67),
            new Student(104, "preethika", 39),
            new Student(105, "priyanka", 90),
            new Student(106, "rithika", 50),
            new Student(107, "hashmitha", 72),
            new Student(108, "jushya", 30),
            new Student(109, "harish", 55),
            new Student(110, "kaviya", 48)
        );

        // Predicate: Check whether marks are 50 or above
        Predicate<Student> passed = student ->
                student.getMarks() >= 50;

        // Function: Convert student details into a display string
        Function<Student, String> display = student ->
                "ID: " + student.getStudentId()
                + ", Name: " + student.getName()
                + ", Marks: " + student.getMarks();

        // Consumer: Print the display string
        Consumer<String> printer = result ->
                System.out.println(result);

        // Filter, convert and print
        students.stream()
                .filter(passed)
                .map(display)
                .forEach(printer);
    }
}
