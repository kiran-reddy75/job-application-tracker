package com.jobtracker;

import com.jayway.jsonpath.JsonPath;
import com.jobtracker.model.Status;
import com.jobtracker.model.StatusHistory;
import com.jobtracker.repository.StatusHistoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "app.admin.username=testadmin",
        "app.admin.password=test-password-123",
        "app.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "app.jwt.expiration-minutes=5",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApplicationFlowIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired StatusHistoryRepository history;

    private String login() throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"testadmin\",\"password\":\"test-password-123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private long idOf(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    @Test
    void fullApplicationLifecycle() throws Exception {
        String auth = "Bearer " + login();

        // create a company
        MvcResult company = mockMvc.perform(post("/api/companies")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Acme Corp\",\"location\":\"Hyderabad\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long companyId = idOf(company);

        // create an application for it
        MvcResult created = mockMvc.perform(post("/api/applications")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "companyId": %d, "role": "Backend Developer",
                                  "status": "APPLIED", "dateApplied": "2026-12-01" }
                                """.formatted(companyId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyName").value("Acme Corp"))
                .andReturn();
        long applicationId = idOf(created);

        // change its status
        mockMvc.perform(patch("/api/applications/" + applicationId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INTERVIEW\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEW"));

        // filtering finds it
        mockMvc.perform(get("/api/applications?status=INTERVIEW")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("Backend Developer"));

        // the audit trail in the real database has two rows, in order
        List<StatusHistory> rows = history.findByApplicationIdOrderByChangedAtAsc(applicationId);
        assertEquals(2, rows.size());
        assertNull(rows.get(0).getOldStatus());
        assertEquals(Status.APPLIED, rows.get(0).getNewStatus());
        assertEquals(Status.APPLIED, rows.get(1).getOldStatus());
        assertEquals(Status.INTERVIEW, rows.get(1).getNewStatus());

        // delete it, then it is gone along with its history
        mockMvc.perform(delete("/api/applications/" + applicationId)
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/applications/" + applicationId)
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNotFound());
        assertTrue(history.findByApplicationIdOrderByChangedAtAsc(applicationId).isEmpty());
    }

    @Test
    void protectedEndpoint_returns401_withoutToken() throws Exception {
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_returns401_forWrongPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"testadmin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void health_isOpen() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk());
    }

    @Test
    void duplicateCompanyName_returns409() throws Exception {
        String auth = "Bearer " + login();
        String body = "{\"name\":\"Duplicate Inc\"}";

        mockMvc.perform(post("/api/companies")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/companies")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void apiDocs_areReachableWithoutLogin() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Job Application Tracker API"));
    }
}