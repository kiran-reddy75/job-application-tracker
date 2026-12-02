package com.jobtracker.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String website;
    private String location;

    @OneToMany(mappedBy = "company")
    private List<JobApplication> applications = new ArrayList<>();

    protected Company() { }          // required by JPA

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setApplications(List<JobApplication> applications) {
        this.applications = applications;
    }

    public Long getId() {
        return id;
    }

    public List<JobApplication> getApplications() {
        return applications;
    }

    public String getLocation() {
        return location;
    }

    public String getWebsite() {
        return website;
    }

    public String getName() {
        return name;
    }

    public Company(String name) {
        this.name = name;

    }
}
