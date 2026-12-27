package com.horizonhr.repository;

import com.horizonhr.dto.DepartmentSummaryDTO;
import com.horizonhr.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Derived query adapted from findByAuthorContainingIgnoreCase
    List<Employee> findByNameContainingIgnoreCase(String name);

    List<Employee> findByDepartmentIgnoreCase(String department);

    List<Employee> findByRoleIgnoreCase(String role);

    Optional<Employee> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);

    // Custom JPQL query: active employees in a given department sorted alphabetically
    @Query("SELECT e FROM Employee e WHERE LOWER(e.department) = LOWER(:department) AND e.active = true ORDER BY e.name ASC")
    List<Employee> findActiveByDepartment(@Param("department") String department);

    // Custom JPQL aggregate query: active headcount grouped by department
    @Query("SELECT new com.horizonhr.dto.DepartmentSummaryDTO(e.department, COUNT(e)) " +
           "FROM Employee e WHERE e.active = true GROUP BY e.department ORDER BY e.department ASC")
    List<DepartmentSummaryDTO> countActiveEmployeesByDepartment();
}
