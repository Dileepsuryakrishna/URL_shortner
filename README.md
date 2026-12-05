# LinkVault - URL Shortener API

LinkVault creates short codes for HTTP or HTTPS URLs and redirects requests for those codes to their saved destinations. The API is built with Spring Boot and uses PostgreSQL for persistence.

## Technology stack

- Java 21
- Spring Boot 3.3.6
- Spring Web
- Spring Data JPA
- PostgreSQL
- Springdoc OpenAPI 3 / Swagger UI
- Maven Wrapper

## Prerequisites

- JDK 21
- PostgreSQL 16 (or a compatible PostgreSQL server)
- Docker Compose is optional if you prefer the included container setup

## Database configuration

The application reads the following environment variables. Defaults are provided in `src/main/resources/application.properties`.

| Variable | Default | Description |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/url_short` | JDBC URL for PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | `123` | Database password |

Create the `url_short` database, then override the defaults as appropriate for your local PostgreSQL installation. For example, in PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/url_short"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "<your-password>"
```

Hibernate is configured with `ddl-auto=update`; it updates the database schema from the mapped entity.

## Build and run

From the project root, using IntelliJ IDEA or VS Code:

1. Open the existing project folder.
2. Select/configure a JDK 21 installation.
3. Configure the datasource environment variables or update the corresponding property defaults.
4. Run `com.linkvault.LinkVaultApplication` from the IDE.

Alternatively, run from a terminal:

```bash
# macOS/Linux
./mvnw clean package
./mvnw spring-boot:run
```

```powershell
# Windows
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

The application listens on port `8080` by default. To run the included Docker Compose setup, set `POSTGRES_PASSWORD` in the environment and run:

```bash
docker compose up --build
```

Compose exposes the application on host port `8081` and PostgreSQL on host port `5433`.

## API reference

Base URL when running directly: `http://localhost:8080`

| Method | Path | Description | Success |
| --- | --- | --- | --- |
| `POST` | `/api/v1/urls` | Create a shortened URL | `201 Created`, JSON response |
| `GET` | `/{shortCode}` | Redirect to the original URL | `302 Found`, `Location` header |

### Create a short URL

```http
POST /api/v1/urls
Content-Type: application/json
```

Request:

```json
{
  "originalUrl": "https://example.com/articles/intro",
  "expireAt": "2030-01-01T12:00:00"
}
```

`originalUrl` must be a non-blank absolute HTTP or HTTPS URL. This is checked by the controller; there are no Bean Validation annotations on the request DTO. `expireAt` is optional, but the current implementation does not save or enforce it.

Example `201 Created` response:

```json
{
  "originalUrl": "https://example.com/articles/intro",
  "shortCode": "a1b2c3d4",
  "shortUrl": "http://localhost:8081/a1b2c3d4"
}
```

The response's `shortUrl` uses a fixed `http://localhost:8081/` base in the current controller, regardless of the incoming host or local application port.

Invalid or missing `originalUrl` values return `400 Bad Request` with an empty body.

### Redirect using a short code

```http
GET /a1b2c3d4
```

When the code exists, the API responds with `302 Found` and a `Location` header containing the original URL. The response body is empty. Unknown codes return `404 Not Found` with an empty body.

### Error behavior

| Situation | Status | Response body |
| --- | --- | --- |
| Missing, blank, malformed, or non-HTTP(S) `originalUrl` on create | `400 Bad Request` | Empty |
| Stored destination is invalid on redirect | `400 Bad Request` | Empty |
| Short code does not exist | `404 Not Found` | Empty |
| Unexpected server or database failure | `500 Internal Server Error` | No application-specific format is defined |

The project does not currently define a global exception handler or structured error response. URL expiration is not implemented, so expired URLs do not currently produce a distinct response. A malformed JSON request may be rejected by Spring's default request handling rather than the controller's empty 400 response.

## Testing with Postman

1. Start the application and create a request:
   - Method: `POST`
   - URL: `http://localhost:8080/api/v1/urls`
   - Header: `Content-Type: application/json`
   - Body: raw JSON, for example:

     ```json
     {
       "originalUrl": "https://example.com/postman"
     }
     ```

2. Copy `shortCode` from the `201 Created` response.
3. Send `GET http://localhost:8080/{shortCode}`. In Postman, disable automatic redirect following if you want to inspect the `302` response and its `Location` header.
4. Try an unknown code to inspect the empty `404` response.

## OpenAPI and Swagger UI

When running locally with the default port:

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

With the included Docker Compose port mapping, replace port `8080` with `8081`.

## Running tests

The controller unit tests use Mockito and do not connect to a database. The PostgreSQL repository test and application-context test run only when `LINKVAULT_TEST_DB_URL` is explicitly set to a JDBC URL whose database name is `linkvault_test`.

Create the dedicated test database manually; tests never create, drop, or reset it. For example, connect to your PostgreSQL server as an administrator and run:

```sql
CREATE DATABASE linkvault_test;
```

Then connect specifically to `linkvault_test` and apply the test schema script:

```powershell
psql -h localhost -p 5432 -U postgres -d linkvault_test -f src/test/resources/sql/linkvault_test_schema.sql
```

Set test-only connection variables in PowerShell and run the suite:

```powershell
$env:LINKVAULT_TEST_DB_URL = "jdbc:postgresql://localhost:5432/linkvault_test"
$env:LINKVAULT_TEST_DB_USERNAME = "postgres"
$env:LINKVAULT_TEST_DB_PASSWORD = "<test-database-password>"
.\mvnw.cmd clean test
```

The integration tests use `ddl-auto=validate`, disable SQL initialization, and run within rollback transactions. Without the explicit test URL, PostgreSQL integration/context tests are skipped; unit tests still run. Do not set `LINKVAULT_TEST_DB_URL` to a development or production database.

Some requested behaviors are not implemented and are characterized rather than assumed by the tests: duplicate originals create separate records, expiration is ignored, expired links still redirect, click counts do not exist, and the short URL base is hard-coded. The repository has no `findByOriginalUrl` or click-count update method.
