package com.horizonhr.service;

import com.horizonhr.dto.DepartmentDTO;
import com.horizonhr.dto.QueryDemoResponse;
import com.horizonhr.entity.Department;
import com.horizonhr.repository.DepartmentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EntityManager entityManager;
    private final Statistics statistics;

    public DepartmentService(DepartmentRepository departmentRepository,
                             EntityManager entityManager,
                             EntityManagerFactory entityManagerFactory) {
        this.departmentRepository = departmentRepository;
        this.entityManager = entityManager;
        this.statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        this.statistics.setStatisticsEnabled(true);
    }

    @Transactional(readOnly = true)
    public QueryDemoResponse loadDepartmentsWithNPlusOne() {
        entityManager.clear();
        statistics.clear();

        List<Department> departments = departmentRepository.findAllWithoutFetchJoin();
        // Accessing lazy collection triggers 1 extra SELECT per department (N+1)
        List<DepartmentDTO> dtos = departments.stream()
                .map(DepartmentDTO::fromEntity)
                .toList();

        long sqlCount = statistics.getPrepareStatementCount();
        return new QueryDemoResponse(
                "N+1 Lazy Loading (1 query for departments + N queries for employees)",
                sqlCount,
                dtos.size(),
                dtos
        );
    }

    @Transactional(readOnly = true)
    public QueryDemoResponse loadDepartmentsWithFetchJoin() {
        entityManager.clear();
        statistics.clear();

        // Single query using LEFT JOIN FETCH loads departments and their employees together
        List<Department> departments = departmentRepository.findAllWithEmployees();
        List<DepartmentDTO> dtos = departments.stream()
                .map(DepartmentDTO::fromEntity)
                .toList();

        long sqlCount = statistics.getPrepareStatementCount();
        return new QueryDemoResponse(
                "LEFT JOIN FETCH (single query loads departments and employees)",
                sqlCount,
                dtos.size(),
                dtos
        );
    }
}
