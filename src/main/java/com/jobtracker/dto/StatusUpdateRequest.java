package com.jobtracker.dto;

import com.jobtracker.model.Status;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull Status status) { }