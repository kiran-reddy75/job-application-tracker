package com.jobtracker;

import com.jobtracker.model.JobApplication;
import com.jobtracker.model.Status;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args){
        List<JobApplication> applications = List.of(
                new JobApplication(1, "Acme Corp", "Backend Developer", Status.APPLIED, LocalDate.of(2026,11,20)),
                new JobApplication(2, "Globex", "Java Engineer", Status.INTERVIEW, LocalDate.of(2026, 11, 22)),
                new JobApplication(3, "Initech", "Spring Developer", Status.REJECTED, LocalDate.of(2026, 11, 25)),
                new JobApplication(4, "Umbrella", "Backend Engineer", Status.INTERVIEW, LocalDate.of(2026, 11, 28)),
                new JobApplication(5, "Hooli", "Platform Developer", Status.SCREENING, LocalDate.of(2026, 12, 1))
        );

        applications.forEach(System.out::println);

        System.out.println("Interviews: " + filterByStatus(applications, Status.INTERVIEW));
        System.out.println("Counts: " + countByStatus(applications));
        System.out.println(findByCompany(applications, "Globex"));
        System.out.println(findByCompany(applications, "Nowhere Inc"));
        System.out.println(describe(Status.OFFER));
        System.out.println("Newest first: " + sortNewestFirst(applications));
    }

    static List<JobApplication> filterByStatus(List<JobApplication> apps, Status status) {
        return apps.stream()
                .filter(app -> app.status() == status)
                .toList();
    }

    static Map<Status, Long> countByStatus(List<JobApplication> apps) {
        return apps.stream()
                .collect(Collectors.groupingBy(JobApplication::status, Collectors.counting()));

    }

    static Optional<JobApplication> findByCompany(List<JobApplication> apps, String company) {
        return apps.stream()
                .filter(app -> app.company().equalsIgnoreCase(company))
                .findFirst();
    }

    static String describe(Status status) {

        return switch (status) {
            case APPLIED -> "You have applied for the job.";
            case SCREENING -> "Your application is being screened.";
            case INTERVIEW -> "You have an interview scheduled.";
            case OFFER -> "You have received a job offer!";
            case REJECTED -> "Your application has been rejected.";
            case WITHDRAWN -> "You have withdrawn your application.";
        };
    }

    static List<JobApplication> sortNewestFirst(List<JobApplication> apps) {
        return apps.stream()
                .sorted(Comparator.comparing(JobApplication::dateApplied).reversed())
                .toList();
    }
}
