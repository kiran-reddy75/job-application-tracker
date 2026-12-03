package com.jobtracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "interview_rounds")
public class InterviewRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id")
    private JobApplication application;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoundType roundType;

    private LocalDate interviewDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoundOutcome outcome = RoundOutcome.PENDING;

    @Column(length = 2000)
    private String notes;

    protected InterviewRound() { }

    public InterviewRound(JobApplication application, RoundType roundType, LocalDate interviewDate) {
        this.application = application;
        this.roundType = roundType;
        this.interviewDate = interviewDate;
    }

    public Long getId() {
        return id;
    }

    public JobApplication getApplication() {
        return application;
    }

    public RoundType getRoundType() {
        return roundType;
    }

    public LocalDate getInterviewDate() {
        return interviewDate;
    }

    public RoundOutcome getOutcome() {
        return outcome;
    }

    public String getNotes() {
        return notes;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setOutcome(RoundOutcome outcome) {
        this.outcome = outcome;
    }

    public void setInterviewDate(LocalDate interviewDate) {
        this.interviewDate = interviewDate;
    }

    public void setRoundType(RoundType roundType) {
        this.roundType = roundType;
    }

    public void setApplication(JobApplication application) {
        this.application = application;
    }
}