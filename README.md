# Conference Management System

A Spring Boot REST API for running conferences: admins create conferences and accounts, candidates register
for them, and opt-in conferences go through an approval workflow. Access control combines **roles** with
**fine-grained authorities**, so each admin can be given exactly the permissions they need.

> Built as a training project during my internship at **Coditas** (2025) and shared with permission.

## Features

- **Four roles:** Super Admin, Admin, Client Admin and Candidate.
- **Role plus authority checks:** every endpoint requires a role *and* a specific permission (for example
  `ADD_CANDIDATE` or `APPROVE_CANDIDATE`), enforced with Spring Security method security.
- **Conference management:** online, offline or hybrid conferences, each owned by a client admin.
- **Two registration modes:** *open* conferences accept candidates immediately; *opt-in* conferences create an
  approval request that an admin must approve.
- **E-mail notifications** for new-account credentials, profile updates and approved registrations, sent
  asynchronously over SMTP.
- **Cross-cutting concerns with Spring AOP:** method-timing, logging and input-validation aspects keep that
  code out of the services.
- **Stateless JWT authentication** with BCrypt-hashed passwords.
- **Unit tests:** 65 JUnit 5 and Mockito tests for the admin and super-admin services, with SonarQube
  configuration for code-quality analysis.
- **API documentation** with Swagger UI (springdoc-openapi).

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.4 (Web, Data JPA, Security, Validation, Mail, AOP) |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Database | PostgreSQL, Hibernate |
| Testing and quality | JUnit 5, Mockito, SonarQube |
| Docs | springdoc-openapi (Swagger UI) |
| Build | Maven |

## Getting started

### Prerequisites

- Java 17+
- PostgreSQL 14+
- An SMTP account (for example Gmail with an app password)

### Run locally

```bash
git clone https://github.com/anshthapliyal/conference-system.git
cd conference-system

# 1. Create a database
createdb conference_directory

# 2. Configure environment variables (see docs/configuration.md)
cp .env.example .env        # then fill in the values

# 3. Start the API on http://localhost:8080
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

The schema is created automatically on first start. Swagger UI is then available at
**http://localhost:8080/swagger-ui.html**.

### Run the tests

```bash
./mvnw test -Dtest='*ServiceImplTest'
```

The service tests use Mockito and need no database.

## Documentation

| Document | Contents |
|---|---|
| [Architecture](docs/architecture.md) | Domain model, registration workflow, security model and AOP aspects |
| [API reference](docs/api.md) | Endpoints with their roles and authorities |
| [Configuration](docs/configuration.md) | Environment variables |

## Project structure

```
src/main/java/com/ansh/ConferenceManagementSystem
├── aspect/       Logging, performance and validation aspects (Spring AOP)
├── config/       Security, CORS, Swagger, ModelMapper and .env loading
├── constants/    Role and authority names
├── controller/   REST controllers, one per role
├── dto/          Request and response objects
├── entity/       JPA entities
├── enums/        Conference mode, conference type and role types
├── exception/    Custom exceptions and global handler
├── repository/   Spring Data JPA repositories
├── security/     JWT filter, helper and entry point
└── service/      Business logic
```
