# Configuration

Secrets and environment-specific values are read from environment variables. For local development, copy
`.env.example` to `.env` in the project root; the application loads it at start-up if it exists (via
`dotenv-java`), and `.env` is git-ignored. In Docker or CI, set real environment variables instead.

| Variable | Required | Description |
|---|---|---|
| `DB_URL` | No | JDBC URL. Defaults to `jdbc:postgresql://localhost:5432/conference_directory`. |
| `DB_USERNAME` | Yes | Database user |
| `DB_PASSWORD` | Yes | Database password |
| `JWT_SECRET` | Yes | Secret used to sign JWTs. Use a long random value. |
| `EMAIL_USERNAME` | Yes | SMTP account used to send e-mails |
| `EMAIL_PASSWORD` | Yes | SMTP password (for Gmail, an app password) |

Other settings in `src/main/resources/application.properties`:

| Property | Default | Notes |
|---|---|---|
| `jwt.token.validity` | `18000000` | Token lifetime in milliseconds (5 hours) |
| `spring.mail.host` / `port` | `smtp.gmail.com` / `587` | Change for another SMTP provider |
| `spring.jpa.hibernate.ddl-auto` | `update` | Creates and updates the schema automatically |

SQL and Spring Security logging are set to `DEBUG`/`TRACE` for development. Lower them before running
anywhere shared, because bind-parameter logging prints request values.

## SonarQube

The `sonar.*` properties in `pom.xml` point at a local SonarQube server (`http://localhost:9000`). With a server
running, analyse the project with:

```bash
./mvnw clean verify sonar:sonar -Dsonar.token=<your token>
```
