package com.jobtracker.repository;

import com.jobtracker.model.InterviewRound;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {
    List<InterviewRound> findByApplicationId(Long applicationId);
    void deleteByApplicationId(Long applicationId);
}