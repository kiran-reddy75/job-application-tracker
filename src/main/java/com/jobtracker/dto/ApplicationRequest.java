package com.jobtracker.dto;

import com.jobtracker.model.Status;

import java.time.LocalDate;

public record ApplicationRequest(Long companyId, String role, Status status,
                                 LocalDate dateApplied, String jobLink, String notes) { }