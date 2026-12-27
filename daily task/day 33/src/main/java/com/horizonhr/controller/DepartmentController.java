package com.horizonhr.controller;

import com.horizonhr.dto.QueryDemoResponse;
import com.horizonhr.service.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping("/n-plus-one-demo")
    public ResponseEntity<QueryDemoResponse> getDepartmentsWithNPlusOne() {
        return ResponseEntity.ok(departmentService.loadDepartmentsWithNPlusOne());
    }

    @GetMapping("/fetch-join")
    public ResponseEntity<QueryDemoResponse> getDepartmentsWithFetchJoin() {
        return ResponseEntity.ok(departmentService.loadDepartmentsWithFetchJoin());
    }
}
