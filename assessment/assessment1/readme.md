
## 1. Problem Statement

Develop a Java application to manage student academic records and generate performance analytics using modern Java features, including Functional Programming and the Streams API.

## 2. Approach

- Created a Student class with student ID, name, department, semester, and marks in three subjects.
- Added 10 student records.
- Used Collections to store and manage student information.
- Used Predicate and Streams API to filter students scoring above 75%.
- Calculated average marks using `mapToDouble()` and `average()`.
- Identified the highest-scoring student using Comparator.
- Grouped students department-wise using `Collectors.groupingBy()`.
- Sorted students based on total marks.
- Used Optional to handle unavailable student records.
- Generated department-wise performance reports.
- Used CompletableFuture to generate reports asynchronously.
- Applied lambda expressions, method references, and immutable collections.

## 3. Implementation

The application is implemented using three Java classes:

- **Student.java:** Stores student details and calculates total and average marks.
- **StudentService.java:** Implements student management, filtering, sorting, grouping, and performance analysis.
- **Main.java:** Creates student records, invokes functionalities, and displays the results.

## 4. Output and Testing Evidence

The application was compiled and executed successfully using Java 21.

Screenshots of the following outputs are included in the submission:

- Student records
- High-performing students
- Overall average marks
- Topper details
- Department-wise grouping
- Sorted student results
- Department-wise performance report

## 5. Learning Reflection

Through this assignment, I gained practical experience in Java Functional Programming and the Streams API. I learned how to process collections using Predicate, lambda expressions, method references, and Collectors. I also understood Optional for handling missing records and CompletableFuture for asynchronous operations. This assignment improved my understanding of modern Java features and object-oriented application development.