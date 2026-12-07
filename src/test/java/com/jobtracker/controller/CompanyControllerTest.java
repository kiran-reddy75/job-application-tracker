package com.jobtracker.controller;

import com.jobtracker.config.SecurityConfig;
import com.jobtracker.dto.CompanyResponse;
import com.jobtracker.exception.ResourceNotFoundException;
import com.jobtracker.security.JwtService;
import com.jobtracker.service.CompanyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CompanyController.class)
@Import(SecurityConfig.class)
class CompanyControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean CompanyService service;
    @MockitoBean JwtService jwtService;
    @MockitoBean UserDetailsService userDetailsService;

    private CompanyResponse acme(long id) {
        return new CompanyResponse(id, "Acme Corp", "https://acme.example", "Hyderabad");
    }

    @Test
    @WithMockUser
    void list_returns200AndJson() throws Exception {
        when(service.findAll()).thenReturn(List.of(acme(1)));

        mockMvc.perform(get("/api/companies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Acme Corp"));
    }

    @Test
    void list_returns401_withoutLogin() throws Exception {
        mockMvc.perform(get("/api/companies"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void get_returns200_whenFound() throws Exception {
        when(service.findById(1L)).thenReturn(acme(1));

        mockMvc.perform(get("/api/companies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Hyderabad"));
    }

    @Test
    @WithMockUser
    void get_returns404_whenMissing() throws Exception {
        when(service.findById(9999L))
                .thenThrow(new ResourceNotFoundException("Company not found: 9999"));

        mockMvc.perform(get("/api/companies/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Company not found: 9999"));
    }

    @Test
    @WithMockUser
    void create_returns201AndLocationHeader() throws Exception {
        when(service.create(any())).thenReturn(acme(7));

        mockMvc.perform(post("/api/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Acme Corp\",\"location\":\"Hyderabad\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/companies/7"))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    @WithMockUser
    void create_returns400_whenNameBlank() throws Exception {
        mockMvc.perform(post("/api/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verify(service, never()).create(any());
    }

    @Test
    @WithMockUser
    void create_returns400_whenNameTooLong() throws Exception {
        String body = "{\"name\":\"" + "x".repeat(201) + "\"}";

        mockMvc.perform(post("/api/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @WithMockUser
    void create_returns409_whenNameAlreadyExists() throws Exception {
        when(service.create(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));

        mockMvc.perform(post("/api/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Acme Corp\"}"))
                .andExpect(status().isConflict());
    }
}