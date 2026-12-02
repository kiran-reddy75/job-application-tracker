package com.jobtracker.model;

import java.time.LocalDate;

public record JobApplication(
        long id,
        String company,
        String role,
        Status status,
        LocalDate dateApplied) {
}
