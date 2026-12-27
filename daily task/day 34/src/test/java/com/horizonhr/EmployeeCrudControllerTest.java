package com.horizonhr;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.horizonhr.dto.EmployeeRequestDTO;
import com.horizonhr.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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
class EmployeeCrudControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
    }

    @Test
    void createReturns201WithLocationHeaderAndDtoBody() throws Exception {
        EmployeeRequestDTO req = new EmployeeRequestDTO(
                "Aarav Sharma", "AARAV.SHARMA@HORIZONHR.COM", "Engineering", "EMPLOYEE", LocalDate.of(2024, 5, 1)
        );

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/employees/")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("aarav.sharma@horizonhr.com"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void getAllAndGetByIdWork() throws Exception {
        long id = createEmployee("Priya Nair", "priya.nair@horizonhr.com", "HR", "HR");

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/employees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Priya Nair"));
    }

    @Test
    void getMissingEmployeeReturns404StructuredError() throws Exception {
        mockMvc.perform(get("/api/employees/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/employees/9999"))
                .andExpect(jsonPath("$.message").value(containsString("9999")));
    }

    @Test
    void invalidPayloadReturns400WithFieldErrors() throws Exception {
        EmployeeRequestDTO invalid = new EmployeeRequestDTO(
                "A", "bad-email", "", "INTERN", LocalDate.now().plusDays(10)
        );

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.department").exists())
                .andExpect(jsonPath("$.fieldErrors.role").exists())
                .andExpect(jsonPath("$.fieldErrors.joiningDate").exists());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"joiningDate\": \"not-a-date\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Malformed JSON")));
    }

    @Test
    void duplicateEmailOnCreateReturns409() throws Exception {
        createEmployee("Karthik Menon", "karthik@horizonhr.com", "Engineering", "MANAGER");

        EmployeeRequestDTO duplicate = new EmployeeRequestDTO(
                "Karthik Clone", "KARTHIK@horizonhr.com", "Finance", "EMPLOYEE", LocalDate.of(2024, 6, 1)
        );

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void updateAllowsKeepingSameEmailAndRejectsOtherEmployeesEmail() throws Exception {
        long firstId = createEmployee("Meera Krishnan", "meera@horizonhr.com", "Finance", "EMPLOYEE");
        createEmployee("Vikram Rao", "vikram@horizonhr.com", "Operations", "MANAGER");

        EmployeeRequestDTO sameEmailUpdate = new EmployeeRequestDTO(
                "Meera K", "meera@horizonhr.com", "Finance", "MANAGER", LocalDate.of(2023, 8, 1)
        );
        mockMvc.perform(put("/api/employees/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sameEmailUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Meera K"))
                .andExpect(jsonPath("$.role").value("MANAGER"));

        EmployeeRequestDTO collidingEmailUpdate = new EmployeeRequestDTO(
                "Meera K", "vikram@horizonhr.com", "Finance", "MANAGER", LocalDate.of(2023, 8, 1)
        );
        mockMvc.perform(put("/api/employees/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(collidingEmailUpdate)))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteReturns204AndSubsequentGetReturns404() throws Exception {
        long id = createEmployee("Ananya Iyer", "ananya@horizonhr.com", "Admin", "ADMIN");

        mockMvc.perform(delete("/api/employees/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/employees/{id}", id))
                .andExpect(status().isNotFound());
    }

    private long createEmployee(String name, String email, String department, String role) throws Exception {
        EmployeeRequestDTO req = new EmployeeRequestDTO(name, email, department, role, LocalDate.of(2024, 1, 10));
        String body = mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }
}
