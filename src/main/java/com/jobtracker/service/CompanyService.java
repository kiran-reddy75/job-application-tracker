package com.jobtracker.service;

import com.jobtracker.dto.CompanyRequest;
import com.jobtracker.dto.CompanyResponse;
import com.jobtracker.model.Company;
import com.jobtracker.repository.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CompanyService {

    private final CompanyRepository companies;

    public CompanyService(CompanyRepository companies) {
        this.companies = companies;
    }

    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        Company company = new Company(request.name());
        company.setWebsite(request.website());
        company.setLocation(request.location());
        return toResponse(companies.save(company));
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> findAll() {
        return companies.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse findById(Long id) {
        Company company = companies.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Company not found: " + id));
        return toResponse(company);
    }

    private CompanyResponse toResponse(Company company) {
        return new CompanyResponse(company.getId(), company.getName(),
                company.getWebsite(), company.getLocation());
    }
}