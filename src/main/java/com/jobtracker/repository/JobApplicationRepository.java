package com.jobtracker.repository;

import com.jobtracker.model.JobApplication;
import com.jobtracker.model.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    @Override
    @EntityGraph(attributePaths = "company")
    List<JobApplication> findAll();

    @EntityGraph(attributePaths = "company")
    List<JobApplication> findByStatus(Status status);
}
