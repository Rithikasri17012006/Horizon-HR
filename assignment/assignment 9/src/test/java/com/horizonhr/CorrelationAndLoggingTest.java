package com.horizonhr;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.horizonhr.dto.EmployeeOnboardingRequest;
import com.horizonhr.dto.LoginRequest;
import com.horizonhr.logging.CorrelationIdFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class CorrelationAndLoggingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void incomingCorrelationIdIsEchoedAndLogged(CapturedOutput output) throws Exception {
        String cid = "req-hhr-12345";

        mockMvc.perform(get("/api/onboarding/employees/HHR-001")
                        .header(CorrelationIdFilter.CORRELATION_HEADER, cid))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_HEADER, cid))
                .andExpect(jsonPath("$.employeeCode").value("HHR-001"));

        assertThat(output.getOut()).contains("[cid=" + cid + "]");
        assertThat(output.getOut()).contains("Employee retrieved: employeeCode=HHR-001");
    }

    @Test
    void missingCorrelationIdGeneratesUuidAndUnsafeHeaderIsReplaced(CapturedOutput output) throws Exception {
        MvcResult generated = mockMvc.perform(get("/api/onboarding/employees/HHR-001"))
                .andExpect(status().isOk())
                .andReturn();
        String autoCid = generated.getResponse().getHeader(CorrelationIdFilter.CORRELATION_HEADER);
        assertThat(autoCid).isNotBlank().hasSizeGreaterThanOrEqualTo(32);

        String injected = "bad\r\nforged-log-line";
        MvcResult replaced = mockMvc.perform(get("/api/onboarding/employees/HHR-001")
                        .header(CorrelationIdFilter.CORRELATION_HEADER, injected))
                .andExpect(status().isOk())
                .andReturn();
        String safeCid = replaced.getResponse().getHeader(CorrelationIdFilter.CORRELATION_HEADER);
        assertThat(safeCid).isNotEqualTo(injected).matches("^[A-Za-z0-9_-]{1,64}$");
        assertThat(output.getOut()).contains("WARN").contains("failed format check");
    }

    @Test
    void validationFailureLogsWarnWithoutLeakingPasswordOrPii(CapturedOutput output) throws Exception {
        String secret = "SuperSecret!Pass123";
        String email = "invalid-email-sample";
        EmployeeOnboardingRequest invalid = new EmployeeOnboardingRequest(
                "BAD-CODE", "A", email, "", "INTERN", secret
        );

        mockMvc.perform(post("/api/onboarding/employees")
                        .header(CorrelationIdFilter.CORRELATION_HEADER, "req-val-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.correlationId").value("req-val-01"))
                .andExpect(jsonPath("$.fieldErrors.employeeCode").exists());

        String logs = output.getOut();
        assertThat(logs).contains("WARN").contains("[cid=req-val-01]").contains("Validation failed for fields=");
        assertThat(logs).doesNotContain(secret);
        assertThat(logs).doesNotContain(email);
    }

    @Test
    void onboardAndLoginRedactPasswordTokenAndFullEmail(CapturedOutput output) throws Exception {
        String rawPassword = "MySensitivePassword#2026";
        String rawEmail = "priya.nair@horizonhr.com";

        EmployeeOnboardingRequest onboard = new EmployeeOnboardingRequest(
                "HHR-205", "Priya Nair", rawEmail, "Human Resources", "HR", rawPassword
        );
        mockMvc.perform(post("/api/onboarding/employees")
                        .header(CorrelationIdFilter.CORRELATION_HEADER, "req-onb-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(onboard)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeCode").value("HHR-205"));

        LoginRequest login = new LoginRequest(rawEmail, rawPassword);
        MvcResult loginResult = mockMvc.perform(post("/api/onboarding/login")
                        .header(CorrelationIdFilter.CORRELATION_HEADER, "req-login-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        String issuedToken = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("token").asText();

        String logs = output.getOut();
        assertThat(logs).contains("[cid=req-onb-01]").contains("p***@horizonhr.com");
        assertThat(logs).contains("[cid=req-login-01]").contains("token=[REDACTED]");
        assertThat(logs).doesNotContain(rawPassword);
        assertThat(logs).doesNotContain(issuedToken);
        assertThat(logs).doesNotContain(rawEmail);
        assertThat(logs).doesNotContain("Priya Nair");
    }

    @Test
    void serviceFailureLogsErrorWithCorrelationIdAndHidesStackTrace(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/api/onboarding/employees/HHR-001")
                        .param("simulateFailure", "true")
                        .header(CorrelationIdFilter.CORRELATION_HEADER, "req-err-99"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.correlationId").value("req-err-99"))
                .andExpect(jsonPath("$.message").value("Service temporarily unavailable. Quote correlationId to support."));

        assertThat(output.getOut())
                .contains("ERROR")
                .contains("[cid=req-err-99]")
                .contains("Service failure encountered");
    }

    @Test
    void actuatorHealthEndpointReportsUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
