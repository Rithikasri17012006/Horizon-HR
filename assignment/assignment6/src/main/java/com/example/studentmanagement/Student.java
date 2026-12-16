
package com.example.studentmanagement;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String department;
    private Integer semester;

    public Student() {}

    public Student(String name, String email, String department, Integer semester) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.semester = semester;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public Integer getSemester() { return semester; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setDepartment(String department) { this.department = department; }
    public void setSemester(Integer semester) { this.semester = semester; }
}
