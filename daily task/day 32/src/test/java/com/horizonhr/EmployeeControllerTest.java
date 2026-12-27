package com.horizonhr;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.horizonhr.dto.EmployeeRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createGetUpdateDeleteEmployeeLifecycle() throws Exception {
        EmployeeRequest createReq = new EmployeeRequest(
                "HHR-100", "Divya Menon", "divya.menon@horizonhr.com",
                "Engineering", "EMPLOYEE", LocalDate.of(2025, 1, 15), true
        );

        String responseBody = mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/employees/")))
                .andExpect(jsonPath("$.employeeCode").value("HHR-100"))
                .andExpect(jsonPath("$.email").value("divya.menon@horizonhr.com"))
                .andReturn().getResponse().getContentAsString();

        Long createdId = objectMapper.readTree(responseBody).get("id").asLong();

        mockMvc.perform(get("/api/employees/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Divya Menon"));

        EmployeeRequest updateReq = new EmployeeRequest(
                "HHR-100", "Divya K Menon", "divya.menon@horizonhr.com",
                "Human Resources", "HR", LocalDate.of(2025, 1, 15), true
        );

        mockMvc.perform(put("/api/employees/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Divya K Menon"))
                .andExpect(jsonPath("$.department").value("Human Resources"));

        mockMvc.perform(delete("/api/employees/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/employees/{id}", createdId))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchAndCustomQueryEndpointsReturnExpectedResults() throws Exception {
        mockMvc.perform(get("/api/employees/search").param("name", "sharma"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].employeeCode").value("HHR-001"));

        mockMvc.perform(get("/api/employees/active").param("department", "Engineering"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/employees/department-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void duplicateEmailReturnsConflict() throws Exception {
        EmployeeRequest duplicate = new EmployeeRequest(
                "HHR-200", "Duplicate User", "aarav.sharma@horizonhr.com",
                "Engineering", "EMPLOYEE", LocalDate.of(2025, 1, 10), true
        );

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void invalidPayloadReturnsBadRequest() throws Exception {
        EmployeeRequest invalid = new EmployeeRequest(
                "", "A", "not-an-email", "", "INVALID_ROLE", LocalDate.now().plusDays(5), true
        );

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.role").exists());
    }
}
