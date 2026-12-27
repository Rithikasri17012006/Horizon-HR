package com.horizonhr;

import com.horizonhr.dto.DepartmentSummaryDTO;
import com.horizonhr.entity.Employee;
import com.horizonhr.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void flywaySeedDataIsLoaded() {
        assertThat(employeeRepository.findAll()).hasSize(6);
    }

    @Test
    void derivedQueryFindByNameContainingIgnoreCaseWorks() {
        List<Employee> matches = employeeRepository.findByNameContainingIgnoreCase("pri");
        assertThat(matches).extracting(Employee::getEmail)
                .containsExactly("priya.nair@horizonhr.com");

        List<Employee> partialMatches = employeeRepository.findByNameContainingIgnoreCase("A");
        assertThat(partialMatches).isNotEmpty();
    }

    @Test
    void customQueryFindActiveByDepartmentExcludesInactiveEmployees() {
        List<Employee> activeEngineering = employeeRepository.findActiveByDepartment("engineering");
        assertThat(activeEngineering)
                .extracting(Employee::getEmployeeCode)
                .containsExactly("HHR-001", "HHR-002");
    }

    @Test
    void customQueryCountActiveEmployeesByDepartmentGroupsCorrectly() {
        List<DepartmentSummaryDTO> summary = employeeRepository.countActiveEmployeesByDepartment();
        assertThat(summary).contains(
                new DepartmentSummaryDTO("Administration", 1L),
                new DepartmentSummaryDTO("Engineering", 2L),
                new DepartmentSummaryDTO("Finance", 1L),
                new DepartmentSummaryDTO("Human Resources", 1L)
        );
    }
}
