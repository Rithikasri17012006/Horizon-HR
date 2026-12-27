package com.horizonhr;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.horizonhr.dto.LeaveEligibilityRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LeaveEligibilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void tierEndpointReturnsExpectedTierForBoundaryValue() throws Exception {
        mockMvc.perform(get("/api/leave-eligibility/tier").param("attendancePercentage", "75"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attendancePercentage").value(75))
                .andExpect(jsonPath("$.tier").value("ELIGIBLE"));
    }

    @Test
    void tierEndpointReturns400ForOutOfRangeAttendance() throws Exception {
        mockMvc.perform(get("/api/leave-eligibility/tier").param("attendancePercentage", "105"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("between 0 and 100")));
    }

    @Test
    void evaluateEndpointApprovesEligibleEmployee() throws Exception {
        LeaveEligibilityRequest req = new LeaveEligibilityRequest("HHR-001", 4);

        mockMvc.perform(post("/api/leave-eligibility/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value("HHR-001"))
                .andExpect(jsonPath("$.tier").value("ELIGIBLE"))
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.remainingBalanceIfApproved").value(11));
    }

    @Test
    void evaluateEndpointReturns404ForUnknownEmployee() throws Exception {
        LeaveEligibilityRequest req = new LeaveEligibilityRequest("HHR-404", 2);

        mockMvc.perform(post("/api/leave-eligibility/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("HHR-404")));
    }

    @Test
    void evaluateEndpointReturns400ForValidationError() throws Exception {
        LeaveEligibilityRequest invalid = new LeaveEligibilityRequest("", 0);

        mockMvc.perform(post("/api/leave-eligibility/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.employeeId").exists())
                .andExpect(jsonPath("$.fieldErrors.requestedDays").exists());
    }
}
