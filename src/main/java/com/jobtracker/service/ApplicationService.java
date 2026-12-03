package com.jobtracker.service;

import com.jobtracker.dto.ApplicationRequest;
import com.jobtracker.dto.ApplicationResponse;
import com.jobtracker.dto.StatusUpdateRequest;
import com.jobtracker.exception.ResourceNotFoundException;
import com.jobtracker.model.Company;
import com.jobtracker.model.JobApplication;
import com.jobtracker.model.Status;
import com.jobtracker.model.StatusHistory;
import com.jobtracker.repository.CompanyRepository;
import com.jobtracker.repository.InterviewRoundRepository;
import com.jobtracker.repository.JobApplicationRepository;
import com.jobtracker.repository.StatusHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApplicationService {

    private final JobApplicationRepository applications;
    private final CompanyRepository companies;
    private final StatusHistoryRepository history;
    private final InterviewRoundRepository rounds;

    public ApplicationService(JobApplicationRepository applications, CompanyRepository companies,
                              StatusHistoryRepository history, InterviewRoundRepository rounds) {
        this.applications = applications;
        this.companies = companies;
        this.history = history;
        this.rounds = rounds;
    }

    @Transactional
    public ApplicationResponse create(ApplicationRequest request) {
        Company company = findCompany(request.companyId());
        JobApplication app = new JobApplication(company, request.role(), request.status(), request.dateApplied());
        app.setJobLink(request.jobLink());
        app.setNotes(request.notes());
        JobApplication saved = applications.save(app);
        history.save(new StatusHistory(saved, null, saved.getStatus()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> findAll(Status status) {
        List<JobApplication> result = (status == null)
                ? applications.findAll()
                : applications.findByStatus(status);
        return result.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse findById(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public ApplicationResponse update(Long id, ApplicationRequest request) {
        JobApplication app = find(id);
        Status oldStatus = app.getStatus();
        app.setCompany(findCompany(request.companyId()));
        app.setRole(request.role());
        app.setStatus(request.status());
        app.setDateApplied(request.dateApplied());
        app.setJobLink(request.jobLink());
        app.setNotes(request.notes());
        if (oldStatus != app.getStatus()) {
            history.save(new StatusHistory(app, oldStatus, app.getStatus()));
        }
        return toResponse(app);
    }

    @Transactional
    public ApplicationResponse updateStatus(Long id, StatusUpdateRequest request) {
        JobApplication app = find(id);
        Status oldStatus = app.getStatus();
        if (oldStatus != request.status()) {
            app.setStatus(request.status());
            history.save(new StatusHistory(app, oldStatus, request.status()));
        }
        return toResponse(app);
    }

    @Transactional
    public void delete(Long id) {
        JobApplication app = find(id);
        history.deleteByApplicationId(id);
        rounds.deleteByApplicationId(id);
        applications.delete(app);
    }

    private JobApplication find(Long id) {
        return applications.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
    }

    private Company findCompany(Long id) {
        return companies.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
    }

    private ApplicationResponse toResponse(JobApplication a) {
        return new ApplicationResponse(a.getId(), a.getCompany().getId(), a.getCompany().getName(),
                a.getRole(), a.getStatus(), a.getDateApplied(), a.getJobLink(), a.getNotes());
    }
}