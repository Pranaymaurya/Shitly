# Shitly URL Shortener

Shitly is a Spring Boot URL-shortening service with JWT authentication, PostgreSQL persistence, Redis-backed caching, and Kafka-based click event processing.

## Features

- Register, log in, refresh, and log out users
- Create, list, search, update, activate/deactivate, and delete short URLs
- Resolve short codes and redirect to their original URLs
- Track URL click activity and expose analytics
- Protect authenticated endpoints with JWT bearer authentication
- Store refresh tokens in secure, HTTP-only cookies

## Tech Stack

- Java 17
- Spring Boot 4.2
- Spring Web MVC, Security, Validation, and Data JPA
- PostgreSQL
- Redis
- Apache Kafka
- Maven
- Auth0 Java JWT

## Project Structure

```text
src/main/java/com/shitly/shit/
├── Controller/   REST API endpoints
├── Dto/          Request and response models
├── Model/        JPA entities
├── Repository/   Spring Data repositories
├── Security/     JWT and Spring Security configuration
├── Service/      Application and integration services
└── Utility/      Shared utilities
```

## Prerequisites

- JDK 17+
- Maven 3.9+ (or the included Maven wrapper)
- PostgreSQL
- Redis
- Apache Kafka
- Docker/Docker Compose (optional, for Kafka)

## Configuration

The default configuration is in `src/main/resources/application.yml`.

| Setting | Default | Environment override |
|---|---|---|
| Application port | `5000` | `SERVER_PORT` |
| PostgreSQL URL | `jdbc:postgresql://localhost:5432/shit` | `SPRING_DATASOURCE_URL` |
| PostgreSQL username | `postgres` | `SPRING_DATASOURCE_USERNAME` |
| PostgreSQL password | configured locally | `SPRING_DATASOURCE_PASSWORD` |
| Redis host | `localhost` | `SPRING_DATA_REDIS_HOST` |
| Redis port | `6379` | `SPRING_DATA_REDIS_PORT` |
| Kafka brokers | `localhost:9092` | `SPRING_KAFKA_BOOTSTRAP_SERVERS` |
| JWT secret | development fallback | `JWT_SECRET` |
| JWT issuer | `shit-api` | `JWT_ISSUER` |
| Access-token lifetime | `900000` ms | `JWT_ACCESS_EXPIRATION` |
| Refresh-token lifetime | `604800000` ms | `REFRESH_EXPIRATION` |
| Refresh cookie secure flag | `false` | `COOKIE_SECURE` |

Use a sufficiently strong, private `JWT_SECRET` outside local development.

## Running Locally

1. Create a PostgreSQL database named `shit`, or set `SPRING_DATASOURCE_URL` to another database.

2. Start Redis and Kafka. Kafka can be started with the Compose file included in the resources directory:

   ```powershell
   docker compose -f src/main/resources/docker-compose.yml up -d
   ```

3. Set any required overrides and run the application:

   ```powershell
   $env:SPRING_DATASOURCE_PASSWORD="your-password"
   $env:JWT_SECRET="replace-with-a-long-random-secret"
   .\mvnw.cmd spring-boot:run
   ```

   On Linux/macOS:

   ```bash
   export SPRING_DATASOURCE_PASSWORD="your-password"
   export JWT_SECRET="replace-with-a-long-random-secret"
   ./mvnw spring-boot:run
   ```

The API will be available at `http://localhost:5000`.

## Running Tests

On Windows:

```powershell
.\mvnw.cmd test
```

On Linux/macOS:

```bash
./mvnw test
```

## API Overview

### Authentication

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register and receive an access token |
| `POST` | `/api/auth/login` | Public | Authenticate and receive an access token |
| `POST` | `/api/auth/refresh` | Refresh cookie | Issue a new access token |
| `POST` | `/api/auth/logout` | Public | Clear the refresh token |
| `GET` | `/api/auth/me` | Authenticated | Get the current username |

### URLs

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `POST` | `/api/url` | Authenticated | Create a short URL |
| `GET` | `/api/url` | Authenticated | List the current user's URLs |
| `GET` | `/api/url/search?url=<original-url>` | Authenticated | Search by original URL |
| `GET` | `/api/url/{urlId}` | Authenticated | Get a URL |
| `PUT` | `/api/url/{urlId}` | Authenticated | Update a URL |
| `PATCH` | `/api/url/{urlId}/active` | Authenticated | Enable or disable a URL |
| `DELETE` | `/api/url/{urlId}` | Authenticated | Delete a URL |
| `GET` | `/api/url/{urlId}/analytics` | Authenticated | View URL analytics |
| `GET` | `/api/url/redirect/{shortCode}` | Public | Resolve and redirect |

### Users

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `GET` | `/api/user/me` | Authenticated | Get the current user |
| `GET` | `/api/user/{id}` | Authenticated; same user only | Get a user by ID |

Send authenticated requests with:

```text
Authorization: Bearer <access-token>
```

## Build

Create a runnable JAR:

```powershell
.\mvnw.cmd clean package
```

The JAR will be generated in `target/` and can be run with:

```powershell
java -jar target/shit-0.0.1-SNAPSHOT.jar
```
