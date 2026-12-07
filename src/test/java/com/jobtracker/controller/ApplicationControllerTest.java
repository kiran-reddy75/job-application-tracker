package com.jobtracker.controller;

import com.jobtracker.config.SecurityConfig;
import com.jobtracker.dto.ApplicationResponse;
import com.jobtracker.exception.ResourceNotFoundException;
import com.jobtracker.model.Status;
import com.jobtracker.security.JwtService;
import com.jobtracker.service.ApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApplicationController.class)
@Import(SecurityConfig.class)
public class ApplicationControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean ApplicationService service;
    @MockitoBean JwtService jwtService;
    @MockitoBean UserDetailsService userDetailsService;

    private static final String VALID_BODY = """
            {
              "companyId": 1,
              "role": "Backend Developer",
              "status": "APPLIED",
              "dateApplied": "2026-12-01"
            }
            """;

    private ApplicationResponse sampleResponse(long id) {
        return new ApplicationResponse(id, 1L, "Acme Corp", "Backend Developer",
                Status.APPLIED, LocalDate.of(2026, 12, 1), null, null);
    }

    @Test
    @WithMockUser
    void list_returns200AndJson_whenLoggedIn() throws Exception {
        when(service.findAll(null)).thenReturn(List.of(sampleResponse(1)));

        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].companyName").value("Acme Corp"));
    }

    @Test
    void list_returns401_withoutLogin() throws Exception {
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void create_returns201AndLocationHeader() throws Exception {
        when(service.create(any())).thenReturn(sampleResponse(10));

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/applications/10"))
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @WithMockUser
    void create_returns400WithFieldErrors_whenRoleMissing() throws Exception {
        String body = """
                { "companyId": 1, "status": "APPLIED", "dateApplied": "2026-12-01" }
                """;

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.role").exists());

        verify(service, never()).create(any());
    }

    @Test
    @WithMockUser
    void create_returns400_whenStatusIsNotAKnownValue() throws Exception {
        String body = VALID_BODY.replace("APPLIED", "BANANA");

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void get_returns404_whenApplicationMissing() throws Exception {
        when(service.findById(9999L))
                .thenThrow(new ResourceNotFoundException("Application not found: 9999"));

        mockMvc.perform(get("/api/applications/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Application not found: 9999"));
    }

    @Test
    @WithMockUser
    void updateStatus_returns200() throws Exception {
        when(service.updateStatus(any(), any())).thenReturn(sampleResponse(5));

        mockMvc.perform(patch("/api/applications/5/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"INTERVIEW\" }"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/applications/5"))
                .andExpect(status().isNoContent());

        verify(service).delete(5L);
    }

}