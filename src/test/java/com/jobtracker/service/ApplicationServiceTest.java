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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApplicationServiceTest {

    @Mock
    JobApplicationRepository applications;
    @Mock
    CompanyRepository companies;
    @Mock
    StatusHistoryRepository history;
    @Mock
    InterviewRoundRepository rounds;

    @InjectMocks ApplicationService service;

    private Company company;

    @BeforeEach
    void setUp() {
        company = new Company("Acme Corp");
        ReflectionTestUtils.setField(company, "id", 1L);
    }

    private JobApplication applicationWith(Status status) {
        return new JobApplication(company, "Backend Developer", status, LocalDate.of(2026, 12, 1));
    }

    @Test
    void create_savesApplicationAndWritesInitialHistory() {
        when(companies.findById(1L)).thenReturn(Optional.of(company));
        when(applications.save(any(JobApplication.class))).thenAnswer(inv -> inv.getArgument(0));
        var request = new ApplicationRequest(1L, "Backend Developer", Status.APPLIED,
                LocalDate.of(2026, 12, 1), null, null);

        ApplicationResponse response = service.create(request);

        assertEquals("Acme Corp", response.companyName());
        assertEquals(Status.APPLIED, response.status());
        ArgumentCaptor<StatusHistory> captor = ArgumentCaptor.forClass(StatusHistory.class);
        verify(history).save(captor.capture());
        assertNull(captor.getValue().getOldStatus());
        assertEquals(Status.APPLIED, captor.getValue().getNewStatus());
    }

    @Test
    void create_throwsNotFound_whenCompanyMissing() {
        when(companies.findById(99L)).thenReturn(Optional.empty());
        var request = new ApplicationRequest(99L, "Backend Developer", Status.APPLIED,
                LocalDate.of(2026, 12, 1), null, null);

        assertThrows(ResourceNotFoundException.class, () -> service.create(request));

        verify(applications, never()).save(any());
    }

    @Test
    void updateStatus_writesHistory_whenStatusChanges() {
        when(applications.findById(5L)).thenReturn(Optional.of(applicationWith(Status.APPLIED)));

        ApplicationResponse response = service.updateStatus(5L, new StatusUpdateRequest(Status.INTERVIEW));

        assertEquals(Status.INTERVIEW, response.status());
        ArgumentCaptor<StatusHistory> captor = ArgumentCaptor.forClass(StatusHistory.class);
        verify(history).save(captor.capture());
        assertEquals(Status.APPLIED, captor.getValue().getOldStatus());
        assertEquals(Status.INTERVIEW, captor.getValue().getNewStatus());
    }

    @Test
    void updateStatus_writesNothing_whenStatusUnchanged() {
        when(applications.findById(5L)).thenReturn(Optional.of(applicationWith(Status.APPLIED)));

        service.updateStatus(5L, new StatusUpdateRequest(Status.APPLIED));

        verify(history, never()).save(any());
    }

    @Test
    void findById_throwsNotFound_whenMissing() {
        when(applications.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(7L));
    }

    @Test
    void findAll_usesStatusQuery_whenStatusGiven() {
        when(applications.findByStatus(Status.INTERVIEW))
                .thenReturn(List.of(applicationWith(Status.INTERVIEW)));

        List<ApplicationResponse> result = service.findAll(Status.INTERVIEW);

        assertEquals(1, result.size());
        verify(applications, never()).findAll();
    }

    @Test
    void delete_removesHistoryAndRoundsBeforeTheApplication() {
        JobApplication app = applicationWith(Status.APPLIED);
        when(applications.findById(5L)).thenReturn(Optional.of(app));

        service.delete(5L);

        InOrder inOrder = inOrder(history, rounds, applications);
        inOrder.verify(history).deleteByApplicationId(5L);
        inOrder.verify(rounds).deleteByApplicationId(5L);
        inOrder.verify(applications).delete(app);
    }
}