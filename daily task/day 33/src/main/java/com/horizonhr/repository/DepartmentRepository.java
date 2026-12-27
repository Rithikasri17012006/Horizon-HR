package com.horizonhr.repository;

import com.horizonhr.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // Triggers lazy loading of employees per department (N+1 queries when iterating)
    @Query("SELECT d FROM Department d ORDER BY d.name ASC")
    List<Department> findAllWithoutFetchJoin();

    // Fixes N+1 by loading departments and employees in a single JOIN FETCH query
    @Query("SELECT DISTINCT d FROM Department d LEFT JOIN FETCH d.employees ORDER BY d.name ASC")
    List<Department> findAllWithEmployees();
}
