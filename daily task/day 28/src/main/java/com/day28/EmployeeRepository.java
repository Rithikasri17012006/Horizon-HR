
package com.day28;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository
        extends JpaRepository<EmployeeEntity, String> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndEmployeeIdNot(String email, String employeeId);

    @Query("""
        SELECT e FROM EmployeeEntity e
        WHERE (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))
        AND (:department IS NULL OR LOWER(e.department) = LOWER(:department))
        AND (:role IS NULL OR e.role = :role)
        ORDER BY e.employeeId
        """)
    List<EmployeeEntity> search(
            @Param("name") String name,
            @Param("department") String department,
            @Param("role") String role
    );
}
