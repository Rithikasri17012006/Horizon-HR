public class student {
    
}

public class Student {

    int studentId;
    String name;
    int marks;

    
    
    public Student(int studentId, String name, int marks) {
        this.studentId = studentId;
        this.name = name;
        this.marks = marks;
    }


    public void displayDetails() {
        System.out.println("Student ID: " + studentId);
        System.out.println("Student Name: " + name);
        System.out.println("Marks: " + marks);
    }
     // NEW FEATURE
    public void displayResult() {
        if (marks >= 50) {
           System.out.println("Result: STUDENT PASSED");
        } else {
            System.out.println("Result: FAIL");
        }
    }
    public static void main(String[] args) {

        Student student = new Student(101, "Arun", 85);

        System.out.println("STUDENT RECORD");
        student.displayDetails();
    }
}
