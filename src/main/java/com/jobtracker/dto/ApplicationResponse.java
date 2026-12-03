package com.jobtracker.dto;

import com.jobtracker.model.Status;

import java.time.LocalDate;

public record ApplicationResponse(Long id, Long companyId, String companyName, String role,
                                  Status status, LocalDate dateApplied, String jobLink, String notes) { }