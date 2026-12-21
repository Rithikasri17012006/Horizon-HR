
package com.example.securitydemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiController {

    // ADMIN role endpoints

    @GetMapping("/api/admin/dashboard")
    public String adminDashboard() {
        return "Welcome Admin! You can access the admin dashboard.";
    }

    @GetMapping("/api/admin/users")
    public String viewUsers() {
        return "Admin can view all users.";
    }

    // STUDENT role endpoints

    @GetMapping("/api/student/profile")
    public String studentProfile() {
        return "Welcome Student! This is your profile.";
    }

    @GetMapping("/api/student/courses")
    public String studentCourses() {
        return "Student can view enrolled courses.";
    }
}
