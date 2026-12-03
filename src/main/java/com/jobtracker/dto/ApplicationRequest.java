package com.jobtracker.dto;

import com.jobtracker.model.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ApplicationRequest(
        @NotNull Long companyId,
        @NotBlank @Size(max = 200) String role,
        @NotNull Status status,
        @NotNull @PastOrPresent LocalDate dateApplied,
        @Size(max = 500) String jobLink,
        @Size(max = 2000) String notes) { }