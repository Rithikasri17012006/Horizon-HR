package com.student.assignment4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudentTest {

    @Test
    void shouldPassWhenMarksAreAboveForty() {
        Student student = new Student(101, "Arun", 75);

        assertTrue(student.hasPassed());
    }

    @Test
    void shouldFailWhenMarksAreBelowForty() {
        Student student = new Student(102, "Priya", 30);

        assertFalse(student.hasPassed());
    }

    @Test
    void shouldPassWhenMarksAreExactlyForty() {
        Student student = new Student(103, "Kumar", 40);

        assertTrue(student.hasPassed());
    }
}
