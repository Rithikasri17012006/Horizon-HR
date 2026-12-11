
package com.horizonhr.repository;

import com.horizonhr.entity.EmployeeEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void shouldSaveAndFindEmployee() {

        EmployeeEntity employee = new EmployeeEntity(
                "TST999",
                "Test Employee",
                "test999@example.com",
                "Testing",
                null,
                "EMPLOYEE"
        );

        employeeRepository.save(employee);

        assertTrue(employeeRepository.existsById("TST999"));

        EmployeeEntity saved = employeeRepository
                .findById("TST999")
                .orElseThrow();

        assertEquals("Test Employee", saved.getName());
        assertEquals("test999@example.com", saved.getEmail());
    }
}
