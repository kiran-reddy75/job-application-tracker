package com.jobtracker.controller;

import com.jobtracker.dto.CompanyRequest;
import com.jobtracker.dto.CompanyResponse;
import com.jobtracker.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {
    private final CompanyService service;

    public CompanyController(CompanyService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CompanyResponse> create(@Valid @RequestBody CompanyRequest request) {
        CompanyResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/companies/" + created.id()))
                .body(created);
    }

    @GetMapping
    public List<CompanyResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CompanyResponse get(@PathVariable Long id) {
        return service.findById(id);
    }
}