# Architecture

The Conference Management System is a single Spring Boot application exposing a stateless REST API backed by
PostgreSQL, with SMTP for e-mail.

```mermaid
flowchart LR
    Client["Client / Swagger UI"] -- "HTTPS + JWT" --> API["Spring Boot API"]
    API --> DB[("PostgreSQL")]
    API -- "async" --> SMTP["SMTP server"]
```

## Roles

| Role | Can do |
|---|---|
| **Super Admin** | Manage admins and the authorities each admin has. |
| **Admin** | Manage candidates, client admins and conferences; approve opt-in registrations. |
| **Client Admin** | View the conferences they own. |
| **Candidate** | Browse conferences, register for them, and manage their own profile. |

## Domain model

```mermaid
erDiagram
    USER }o--o{ AUTHORITY : has
    USER ||--o{ CONFERENCE : "owns (client admin)"
    USER }o--o{ CONFERENCE : "participates in (candidate)"
    USER ||--o{ CANDIDATE_CONFERENCE : "requests (candidate)"
    CONFERENCE ||--o{ CANDIDATE_CONFERENCE : "receives requests"
    USER ||--o{ CANDIDATE_CONFERENCE : "approves (admin)"
```

- A **conference** has a title, description, mode (`ONLINE`, `OFFLINE`, `HYBRID`), start and end times, an
  opt-in flag and an owning client admin.
- A **candidate conference** record is an approval request for an opt-in conference: who asked, which
  conference, whether it's approved, by which admin and when.
- **Authorities** are fine-grained permissions attached to users in addition to their role.

## Registration workflow

```mermaid
flowchart TD
    A["Candidate: POST /candidate/register/{id}"] --> B{"Conference opt-in?"}
    B -- "No (open)" --> C["Candidate added to participants immediately"]
    B -- "Yes" --> D["Approval request created<br/>(duplicates rejected)"]
    D --> E["Admin: GET /admin/candidates/approvals"]
    E --> F["Admin: POST /admin/candidates/approve"]
    F --> G["Request marked approved (admin, timestamp)<br/>candidate added to participants"]
    G --> H["Confirmation e-mail sent"]
```

## Security model

- `POST /auth/login` issues a JWT, valid for 5 hours by default. Passwords are stored as BCrypt hashes.
- A JWT filter validates the token on every request and loads the user's role and authorities. Sessions are
  stateless.
- Endpoints use **two-layer checks** with `@PreAuthorize`: a role check (`hasRole('ADMIN')`) combined with an
  authority check (`hasAnyAuthority('ALL_ADMIN_ACCESS', 'APPROVE_CANDIDATE')`). A super admin can create an
  admin who can, for example, view candidates but not delete them.
- Role and authority names are defined once in `constants/AuthorityConstant`.
- CORS is configured centrally in `config/CorsConfig`.

## Cross-cutting concerns (Spring AOP)

| Aspect | Advice | Purpose |
|---|---|---|
| `PerformanceAspect` | `@Around` every service method | Measures and logs execution time |
| `LoggingAspect` | `@Before` candidate retrieval | Logs which user (and authorities) accessed candidate data |
| `ValidationAspect` | `@Before` adding an admin or a candidate | Rejects empty usernames and passwords shorter than 6 characters |

## Testing

`AdminServiceImplTest` and `SuperAdminServiceImplTest` contain 67 unit tests written with JUnit 5 and Mockito
(`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`). Repositories and collaborators are mocked,
so the tests run without a database. SonarQube settings are in `pom.xml`.
