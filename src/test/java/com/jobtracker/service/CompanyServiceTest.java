package com.jobtracker.service;

import com.jobtracker.dto.CompanyRequest;
import com.jobtracker.dto.CompanyResponse;
import com.jobtracker.exception.ResourceNotFoundException;
import com.jobtracker.model.Company;
import com.jobtracker.repository.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    CompanyRepository companies;

    @InjectMocks
    CompanyService service;

    @Test
    void create_savesCompanyAndReturnsResponse() {
        when(companies.save(any(Company.class))).thenAnswer(invocation -> {
            Company saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        var request = new CompanyRequest("Acme Corp", "https://acme.example", "New York");

        CompanyResponse response = service.create(request);

        assertEquals(1L, response.id());
        assertEquals("Acme Corp", response.name());
        assertEquals("https://acme.example", response.website());
        assertEquals("New York", response.location());

        ArgumentCaptor<Company> captor = ArgumentCaptor.forClass(Company.class);
        verify(companies).save(captor.capture());
        assertEquals("Acme Corp", captor.getValue().getName());
        assertEquals("https://acme.example", captor.getValue().getWebsite());
        assertEquals("New York", captor.getValue().getLocation());
    }

    @Test
    void findAll_returnsCompanyResponses() {
        Company company = company(1L, "Acme Corp", "https://acme.example", "New York");
        when(companies.findAll()).thenReturn(List.of(company));

        List<CompanyResponse> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals(new CompanyResponse(1L, "Acme Corp", "https://acme.example", "New York"),
                result.get(0));
        verify(companies).findAll();
    }

    @Test
    void findById_returnsCompanyResponse() {
        Company company = company(1L, "Acme Corp", "https://acme.example", "New York");
        when(companies.findById(1L)).thenReturn(Optional.of(company));

        CompanyResponse response = service.findById(1L);

        assertEquals(new CompanyResponse(1L, "Acme Corp", "https://acme.example", "New York"),
                response);
        verify(companies).findById(1L);
    }

    @Test
    void findById_throwsNotFound_whenMissing() {
        when(companies.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    private Company company(Long id, String name, String website, String location) {
        Company company = new Company(name);
        company.setId(id);
        company.setWebsite(website);
        company.setLocation(location);
        return company;
    }
}