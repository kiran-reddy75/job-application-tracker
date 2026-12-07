![CI](https://github.com/kiran-reddy75/job-application-tracker/actions/workflows/ci.yml/badge.svg)
# Job Application Tracker

A Spring Boot REST API for tracking job applications: which companies you applied to, where each application stands, and the full history of status changes.

I built this to get back up to speed on modern Java and Spring while job hunting.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.1 (Spring MVC, Spring Data JPA) |
| ORM | Hibernate |
| Database | PostgreSQL 17, run in Docker |
| Build | Maven (wrapper included) |
| Tooling | Docker Compose, Postman, IntelliJ IDEA |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Mockito, MockMvc, Testcontainers |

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
 JWT filter        verifies the Bearer token
      |
 Controller        HTTP only: URLs, JSON, status codes
      |
  Service          business rules, transactions
      |
 Repository        Spring Data JPA queries
      |
 PostgreSQL
```

Package layout:

```
com.jobtracker
├── config       security configuration and the startup admin-user seeder
├── controller   REST endpoints (applications, companies, auth, health)
├── dto          request and response records
├── exception    custom exceptions and the global error handler
├── model        JPA entities and enums
├── repository   Spring Data JPA repositories
├── security     JWT creation and validation, request filter, user lookup
└── service      business logic and transactions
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
| users   |(stand-alone, used only for login)|

## Getting started

Requirements: JDK 21 and Docker Desktop.

```bash
git clone https://github.com/kiran-reddy75/job-application-tracker.git
cd job-application-tracker
```

### Option 1: Docker (recommended)

Requirements: Docker Desktop.

1. Copy `.env.example` to `.env` and fill in the values. Generate the JWT secret with:

   ```powershell
   $b = New-Object byte[] 32; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
   ```

2. Start everything:

   ```bash
   docker compose up --build
   ```

3. Open `http://localhost:8080/swagger-ui.html`, log in through `POST /api/auth/login`, and click **Authorize**.


### Option 2: run locally

The database credentials in `application.properties` are for local development only.

Set these environment variables first (they are not stored in the repo):

| Variable | Purpose |
| --- | --- |
| `APP_ADMIN_PASSWORD` | Password for the single admin user (required) |
| `APP_ADMIN_USERNAME` | Admin username (optional, default `admin`) |
| `APP_JWT_SECRET` | Base64 key for signing tokens, at least 32 random bytes (required) |

Generate a secret in PowerShell:

```powershell
$b = New-Object byte[] 32; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

Then:

```bash
docker compose up -d
./mvnw spring-boot:run        # Windows: .\mvnw spring-boot:run
```
The API runs on `http://localhost:8080`. Check it with `GET /health`.

## Running the tests
41 automated tests: unit, web layer and Test containers integration

```bash
./mvnw test        # Windows: .\mvnw test
```
![tests-passing.png](docs/images/tests-passing.png)

Docker Desktop must be running: the integration test starts a real PostgreSQL container with Testcontainers. No environment variables are needed for tests.

| Level | Tools | What it covers |
| --- | --- | --- |
| Unit | JUnit 5, Mockito | `ApplicationService` rules, such as writing history only when the status changes |
| Web layer | `@WebMvcTest`, MockMvc | Status codes, validation errors, 401 without a login |
| Integration | `@SpringBootTest`, Testcontainers | Login, create, update, filter and delete against a real PostgreSQL |

## API
Every endpoint except /health and /api/auth/login needs a Bearer token."

Interactive API docs: http://localhost:8080/swagger-ui.html (log in via POST /api/auth/login, then use Authorize).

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
| POST | `/api/auth/login` | Log in and receive a JWT |

## Authentication

- JWT authentication with BCrypt-hashed passwords; secrets come from environment variables
- Bean validation on all request bodies, with per-field error messages
- Centralised error handling using RFC 7807 problem details (400, 401, 404)

All `/api/**` endpoints except `/api/auth/**` require a JWT. Log in to get one:

```http
POST /api/auth/login
Content-Type: application/json

{ "username": "admin", "password": "<your password>" }
```

Response: `{ "token": "eyJ..." }`. Send it on every request as `Authorization: Bearer <token>`. Tokens expire after 60 minutes. Passwords are stored as BCrypt hashes, and the app is stateless: no sessions or cookies.

Errors use the RFC 7807 problem-details format: 400 for validation failures (with a per-field `errors` map), 401 without a valid token, 404 for missing records.

## Demo

![Swagger UI](docs/images/swagger-ui.png)

![Creating an application](docs/images/create-application.png)

## Roadmap

- [x] Companies and applications API
- [x] PostgreSQL with JPA and Docker Compose
- [x] Status history
- [x] Input validation and a global exception handler
- [x] JWT authentication
- [x] Unit, slice and integration tests (JUnit 5, Mockito, Testcontainers)
- [x] OpenAPI / Swagger documentation
- [x] Dockerfile for the application
- [ ] Deployment

## Design decisions

| Decision | Why |
| --- | --- |
| Layered architecture (controller, service, repository) | Each layer has one job, and the business rules can be tested without a web server or database |
| DTOs as Java records instead of returning entities | Avoids infinite JSON loops between company and application, hides database details and keeps the API stable |
| Status history in its own table | The current status stays on the application for fast filtering, while every change is kept as an audit trail |
| Stateless JWT authentication | No server-side sessions. Trade-off: tokens cannot be revoked before they expire, so expiry is kept short |
| BCrypt password hashing | Salted and deliberately slow, so stored passwords are hard to crack |
| Secrets from environment variables | Nothing sensitive is in the repository |
| `@EntityGraph` on list queries | The SQL log showed an N+1 query problem (one query per company); a join fetch reduced it to one query |
| Testcontainers instead of H2 | Tests run against a real PostgreSQL, so they behave like production |
| 409 for duplicate data | Found by a test: a duplicate company name returned 500, and now returns 409 Conflict |