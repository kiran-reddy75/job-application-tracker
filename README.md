# Job Application Tracker

A Spring Boot REST API for tracking job applications: which companies you applied to, where each application stands, and the full history of status changes.

I built this to get back up to speed on modern Java and Spring while job hunting, and it's also the tool I use to track my own applications.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.1 (Spring MVC, Spring Data JPA) |
| ORM | Hibernate |
| Database | PostgreSQL 17, run in Docker |
| Build | Maven (wrapper included) |
| Tooling | Docker Compose, Postman, IntelliJ IDEA |

## Features

- Create, list and view companies
- Full CRUD for job applications, with filtering by status (`?status=INTERVIEW`)
- Status history: every status change is recorded with the old status, the new status and a timestamp
- Data model for interview rounds
- Request and response DTOs, so database entities are never exposed directly
- N+1 query problem found in the SQL log and fixed with an entity graph

## Architecture

```
Client (Postman)
      |
 Controller   HTTP only: URLs, JSON, status codes
      |
  Service     business rules, transactions
      |
 Repository   Spring Data JPA queries
      |
 PostgreSQL
```

Package layout:

```
com.jobtracker
├── controller   REST endpoints
├── service      business logic
├── repository   database access
├── model        JPA entities and enums
└── dto          request and response records
```

## Data model

```
companies 1 ──< applications 1 ──< interview_rounds
                     1
                     └──< status_history
```

| Table | Holds |
| --- | --- |
| companies | name, website, location |
| applications | company, role, status, date applied, job link, notes |
| interview_rounds | round type, date, outcome, notes |
| status_history | old status, new status, changed at |

## Getting started

Requirements: JDK 21 and Docker Desktop.

```bash
git clone https://github.com/kiran-reddy75/job-application-tracker.git
cd job-application-tracker
docker compose up -d
./mvnw spring-boot:run        # on Windows: .\mvnw spring-boot:run
```

The API runs on `http://localhost:8080`. Check it with `GET /health`.

The database credentials in `application.properties` are for local development only.

## API

| Method | Path | Description |
| --- | --- | --- |
| GET | `/health` | Health check |
| POST | `/api/companies` | Create a company |
| GET | `/api/companies` | List companies |
| GET | `/api/companies/{id}` | Get one company |
| POST | `/api/applications` | Create an application |
| GET | `/api/applications` | List applications, optional `?status=` filter |
| GET | `/api/applications/{id}` | Get one application |
| PUT | `/api/applications/{id}` | Replace an application |
| PATCH | `/api/applications/{id}/status` | Change only the status (writes a history row) |
| DELETE | `/api/applications/{id}` | Delete an application |

## Roadmap

- [x] Companies and applications API
- [x] PostgreSQL with JPA and Docker Compose
- [x] Status history
- [ ] Input validation and a global exception handler
- [ ] JWT authentication
- [ ] Unit, slice and integration tests (JUnit 5, Mockito, Testcontainers)
- [ ] OpenAPI / Swagger documentation
- [ ] Dockerfile for the application
- [ ] Deployment