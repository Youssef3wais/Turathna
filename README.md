# Turathna

Turathna is a heritage, cultural discovery, publishing, and travel microservice
platform. It provides a REST API for discovering Egyptian heritage places,
reading and managing source-cited posts, submitting and moderating publisher
content, recording visits, and creating travel programs.

## Table of contents

- [Architecture](#architecture)
- [Technology stack](#technology-stack)
- [Repository layout](#repository-layout)
- [Prerequisites](#prerequisites)
- [Quick start](#quick-start)
- [Local demo data](#local-demo-data)
- [Service ports and databases](#service-ports-and-databases)
- [API gateway](#api-gateway)
- [Authentication and authorization](#authentication-and-authorization)
- [HTTP API overview](#http-api-overview)
- [Messaging and approved publishing](#messaging-and-approved-publishing)
- [Configuration](#configuration)
- [Running tests](#running-tests)
- [Development workflows](#development-workflows)
- [Troubleshooting](#troubleshooting)

## Architecture

```text
Browser / API client
        |
        v
 API Gateway (:8080)
  |      |       |       |
  |      |       |       +--> Publishing & Moderation (:8084)
  |      |       +-----------> Visit & Travel (:8083)
  |      +------------------> Content & Discovery (:8082)
  +--------------------------> Authentication (:8081)
                                      |
                                      v
                                PostgreSQL :5433
                     identity / discovery / travel / moderation
                                      |
                                      v
                                  RabbitMQ :5672
                         approved post event exchange
```

The API gateway is the normal public entry point. It validates JWTs and routes
requests to the appropriate service. Backend services have independent
PostgreSQL databases and share the same JWT secret for service-to-service
authentication.

After a moderator approves a submission, the publishing service stores an
outbox event transactionally, dispatches it through RabbitMQ, and the content
discovery service consumes the event and creates the published post.

## Technology stack

- Java 25
- Spring Boot 4.2.0
- Spring Cloud Gateway MVC
- Spring Data JPA / Hibernate
- Spring Security
- JWT with JJWT 0.13
- PostgreSQL 17
- RabbitMQ 4 with the management plugin
- Maven Wrapper
- JUnit 5 and Spring test support

## Repository layout

```text
Turathna/
|-- api-gateway/                       JWT validation and reverse routing
|-- authentication-service/             Registration, login, and token validation
|-- content-discovery-service/          Places, posts, and source citations
|-- publishing-moderation-service/      Submission, review, outbox, and approval events
|-- visit-travel-service/               Visit history and travel programs
|-- database/demo-data.sql              Idempotent local demo seed
|-- init-scripts/init-databases.sql     Creates the four PostgreSQL databases
|-- docker-compose.yml                  PostgreSQL and RabbitMQ infrastructure
`-- postman/                            Postman collections, environments, and specs
```

## Prerequisites

Install the following before starting locally:

- Java 25 and `java`/`javac` on `PATH`
- Docker Desktop or Docker Engine with Docker Compose
- PowerShell, Bash, or another shell capable of running Maven Wrapper
- Optional: Postman or an HTTP client such as `curl`

Docker exposes PostgreSQL on host port `5433` and RabbitMQ on ports `5672` and
`15672`. These host ports are intentionally different from the services'
container defaults.

## Quick start

### 1. Start infrastructure

From the repository root:

```powershell
docker compose up -d postgres rabbitmq
```

Expected:

- PostgreSQL: `localhost:5433`
- RabbitMQ AMQP: `localhost:5672`
- RabbitMQ management UI: `http://localhost:15672`

The management UI credentials are `guest` / `guest`.

RabbitMQ and PostgreSQL are ready to receive connections once their containers
are running. Wait briefly if a service is started immediately after the
containers.

### 2. Start the backend services

Open five terminals in the repository root. Maven Wrapper scripts must be run
from each service directory.

**Windows PowerShell**

```powershell
cd authentication-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd content-discovery-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd visit-travel-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd publishing-moderation-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd api-gateway
.\mvnw.cmd spring-boot:run
```

**macOS/Linux**

```bash
cd authentication-service && ./mvnw spring-boot:run
cd content-discovery-service && ./mvnw spring-boot:run
cd visit-travel-service && ./mvnw spring-boot:run
cd publishing-moderation-service && ./mvnw spring-boot:run
cd api-gateway && ./mvnw spring-boot:run
```

Start the service dependencies before the API gateway: Authentication,
Content & Discovery, Visit & Travel, and Publishing & Moderation on ports
`8081` through `8084`, then the gateway on `8080`.

Hibernate `ddl-auto=update` creates or updates the service tables while
the services start.

### 3. Verify the platform

```powershell
curl.exe http://localhost:8080/actuator/health
curl.exe http://localhost:8080/api/places
```

The public places request should be reachable without a JWT. It may return an
empty page before demo data is seeded.

### 4. Stop the stack

Stop each Spring service with `Ctrl+C`.

```powershell
docker compose down
```

Use `docker compose down -v` only if all local PostgreSQL and RabbitMQ data
should also be deleted.

## Local demo data

Start the services once so Hibernate creates the database tables. Then seed
the local databases from the repository root:

```powershell
Get-Content -Raw .\database\demo-data.sql |
  docker exec -i turathna-postgres psql -U turathna_user -d postgres
```

The seed script:

- creates three identity accounts: one `ADMIN` account and two `PUBLISHER`
  accounts
- creates Giza, Karnak, and Citadel of Qaitbay places
- adds published posts and UNESCO source citations
- creates two pending publisher submissions and their citations
- adds publisher visit history
- creates a Cairo and Giza travel program

The script is idempotent. Re-running it updates the demo identity passwords,
does not duplicate existing places, posts, citations, submissions, or travel
records, and preserves independently created records.

Demo login emails:

| Role | Email |
| --- | --- |
| Admin | `admin@turathna.test` |
| Publisher | `publisher1@turathna.test` |
| Publisher | `publisher2@turathna.test` |

The passwords are defined only as bcrypt hashes in `database/demo-data.sql`;
register a new account or obtain the corresponding local credentials from your
project environment before using the demo accounts.

## Service ports and databases

| Component | Host port | Database or broker | Responsibility |
| --- | ---: | --- | --- |
| API Gateway | 8080 | - | JWT validation, routing, CORS |
| Authentication | 8081 | `identity_db` | Registration, login, token validation |
| Content & Discovery | 8082 | `discovery_db` | Places, posts, citations |
| Visit & Travel | 8083 | `travel_db` | Visits and travel programs |
| Publishing & Moderation | 8084 | `moderation_db` | Submissions and moderation |
| PostgreSQL | 5433 | Four databases | Persistent application data |
| RabbitMQ AMQP | 5672 | Broker | Approved post events |
| RabbitMQ Management | 15672 | Broker UI | Queues, exchanges, bindings |

The databases are created by `init-scripts/init-databases.sql`:

- `identity_db`
- `discovery_db`
- `travel_db`
- `moderation_db`

## API gateway

Send public client traffic to `http://localhost:8080`.

| Gateway path | Destination |
| --- | --- |
| `/auth/**` | Authentication service on port 8081 |
| `/api/places/**`, `/api/posts/**`, `/api/citations/**` | Content & Discovery on port 8082 |
| `/api/visits/**`, `/api/travel-programs/**` | Visit & Travel on port 8083 |
| `/api/submissions/**`, `/api/moderation/**` | Publishing & Moderation on port 8084 |

The gateway permits unauthenticated access to registration, login, token
validation, health checks, CORS preflight requests, and public discovery
`GET` operations. It requires a valid JWT for all other requests.

For discovery mutations and moderation paths, the gateway requires the
`ADMIN` role. Travel and publisher submissions require authentication but do
not use the current gateway role rules to independently restrict all methods.

The gateway removes client-supplied `X-User-Id` headers and adds the verified
JWT user ID for trusted downstream identity. Travel routes also replace the
`userId` query parameter with the verified ID.

## Authentication and authorization

Register:

```powershell
curl.exe -X POST http://localhost:8080/auth/register `
  -H "Content-Type: application/json" `
  -d '{\"username\":\"Amina\",\"email\":\"amina@example.com\",\"password\":\"password123\"}'
```

Register validation requires a nonblank username, valid email, and password of
at least eight characters.

Login:

```powershell
curl.exe -X POST http://localhost:8080/auth/login `
  -H "Content-Type: application/json" `
  -d '{\"email\":\"amina@example.com\",\"password\":\"password123\"}'
```

The response contains `userId`, `username`, `email`, `role`, and `token`.
Send the token with protected requests:

```http
Authorization: Bearer <token>
```

Validate a token:

```powershell
curl.exe "http://localhost:8080/auth/validate?token=<token>"
```

The default JWT is valid for 24 hours. Authentication, gateway, visit/travel,
and publishing services must share the exact same `JWT_SECRET`.

## HTTP API overview

Pagination endpoints accept Spring-style `page`, `size`, and `sort` parameters.
Unless stated otherwise, APIs return JSON.

### Authentication

| Method | Gateway path | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Public | Register a user |
| `POST` | `/auth/login` | Public | Obtain a JWT |
| `GET` | `/auth/validate` | Public | Validate a JWT |

### Places

| Method | Gateway path | Access | Purpose |
| --- | --- | --- | --- |
| `GET` | `/api/places` | Public | List places |
| `GET` | `/api/places/{id}` | Public | Get a place |
| `GET` | `/api/places/title/{title}` | Public | Get a place by title |
| `GET` | `/api/places/search?query=...` | Public | Search places |
| `POST` | `/api/places/create` | Admin | Create a place |
| `PUT` | `/api/places/{id}` | Admin | Update a place |
| `DELETE` | `/api/places/{id}` | Admin | Delete a place |

### Posts and citations

| Method | Gateway path | Access | Purpose |
| --- | --- | --- | --- |
| `GET` | `/api/posts` | Public | List posts |
| `GET` | `/api/posts/{id}` | Public | Get a post |
| `GET` | `/api/posts/place/{placeId}` | Public | List posts for a place |
| `POST` | `/api/posts/create` | Admin | Create a post |
| `PUT` | `/api/posts/{id}` | Admin | Update a post |
| `DELETE` | `/api/posts/{id}` | Admin | Delete a post |
| `GET` | `/api/citations/{id}` | Public | Get a citation |
| `GET` | `/api/posts/{postId}/citations` | Public | List citations for a post |
| `POST` | `/api/posts/{postId}/citations/create` | Admin | Create a citation |
| `PUT` | `/api/citations/{id}` | Admin | Update a citation |
| `DELETE` | `/api/citations/{id}` | Admin | Delete a citation |

Example place payload:

```json
{
  "title": "Museum Example",
  "description": "A representative heritage place.",
  "location": "Cairo, Egypt"
}
```

Example citation payload:

```json
{
  "referenceText": "Official heritage source",
  "url": "https://example.org/source"
}
```

### Publisher submissions

| Method | Gateway path | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/submissions` | Authenticated | Create a submission |
| `GET` | `/api/submissions/me` | Authenticated | List own submissions |
| `GET` | `/api/submissions/me/{id}` | Authenticated | Get one own submission |

Example submission:

```json
{
  "title": "A historic place",
  "body": "A source-cited visitor account.",
  "placeId": 5,
  "citations": [
    {
      "referenceText": "Official source",
      "url": "https://example.org/source"
    }
  ]
}
```

### Moderation

| Method | Gateway path | Access | Purpose |
| --- | --- | --- | --- |
| `GET` | `/api/moderation/pending` | Admin | List pending submissions |
| `GET` | `/api/moderation/submissions/{id}` | Admin | Get a submission |
| `PATCH` | `/api/moderation/submissions/{id}/approve` | Admin | Approve a submission |
| `PATCH` | `/api/moderation/submissions/{id}/reject` | Admin | Reject a submission |
| `DELETE` | `/api/moderation/published/posts/{postId}` | Admin | Remove a published post |
| `DELETE` | `/api/moderation/published/places/{placeId}` | Admin | Remove a published place |

An optional review payload is:

```json
{
  "reviewNote": "Verified against the supplied source."
}
```

### Visits and travel programs

| Method | Gateway path | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/visits` | Authenticated | Mark a place as visited |
| `GET` | `/api/visits/history` | Authenticated | Get visit history |
| `POST` | `/api/travel-programs` | Authenticated | Create a travel program |
| `GET` | `/api/travel-programs` | Authenticated | List travel programs |
| `GET` | `/api/travel-programs/my` | Authenticated | List programs created by the caller |
| `GET` | `/api/travel-programs/{id}` | Authenticated | Get a travel program |

The gateway replaces travel `userId` query parameters with the user ID from
the verified JWT. Example visit payload:

```json
{
  "placeId": 1
}
```

Example travel-program payload:

```json
{
  "title": "Cairo and Giza Heritage",
  "description": "A sample cultural itinerary.",
  "placeIds": [1, 3]
}
```

## Messaging and approved publishing

The publishing and discovery services both configure:

- Exchange: `turathna.posts.exchange`
- Routing key: `post.approved`
- Queue: `discovery.post-approved.queue`
- Dead-letter exchange: `turathna.posts.dlx`
- Dead-letter queue: `discovery.post-approved.dlq`

On approval:

1. Publishing & Moderation validates the review and transactionally creates an
   outbox event.
2. The scheduled outbox dispatcher publishes pending events every five seconds.
3. RabbitMQ routes the approved-post event to the discovery queue.
4. Content & Discovery consumes the event and persists the published post.
5. Successfully published events are marked complete. Failed delivery remains
   available for retry or routing to the dead-letter queue.

For local inspection, open `http://localhost:15672` and sign in with
`guest` / `guest`.

## Configuration

Spring property defaults are suitable for local development. Environment
variables can override deployment-specific values.

### Shared JWT

Set the same value everywhere:

```text
JWT_SECRET=<long-random-secret>
```

Never use the source default as a production secret.

### API gateway

| Environment variable | Default | Purpose |
| --- | --- | --- |
| `JWT_SECRET` | Development secret | JWT signature verification |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated browser origins |
| `AUTH_SERVICE_URL` | `http://localhost:8081` | Authentication upstream |
| `CONTENT_DISCOVERY_URL` | `http://localhost:8082` | Discovery upstream |
| `VISIT_TRAVEL_URL` | `http://localhost:8083` | Travel upstream |
| `PUBLISHING_URL` | `http://localhost:8084` | Publishing upstream |

The gateway property file also exposes the legacy
`turathna.services.*` names internally.

### Authentication

| Property or environment variable | Default |
| --- | --- |
| `server.port` | `8081` |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5433/identity_db` |
| `JWT_SECRET` | Shared development secret |
| `jwt.expiration-ms` | `86400000` (24 hours) |

### Content & Discovery

| Property | Default |
| --- | --- |
| `server.port` | `8082` |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5433/discovery_db` |
| RabbitMQ host | `localhost:5672` |
| RabbitMQ credentials | `guest` / `guest` |

### Visit & Travel

| Property or environment variable | Default |
| --- | --- |
| `server.port` | `8083` |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5433/travel_db` |
| `JWT_SECRET` | Shared development secret |
| `services.content-discovery.base-url` | `http://localhost:8082` |

### Publishing & Moderation

| Property or environment variable | Default |
| --- | --- |
| `server.port` | `8084` |
| `DB_URL` | `jdbc:postgresql://localhost:5433/moderation_db` |
| `DB_USERNAME` / `DB_PASSWORD` | `turathna_user` / `turathna_password` |
| `RABBITMQ_HOST` / `RABBITMQ_PORT` | `localhost` / `5672` |
| `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` | `guest` / `guest` |
| `CONTENT_DISCOVERY_URL` | `http://localhost:8082` |
| `outbox.dispatch-delay-ms` | `5000` |

## Running tests

Run tests for one service:

**Windows PowerShell**

```powershell
cd api-gateway
.\mvnw.cmd test
```

**macOS/Linux**

```bash
cd api-gateway && ./mvnw test
```

Repeat for the remaining services or package them from the repository root
where supported:

```powershell
Get-ChildItem -Directory |
  Where-Object { Test-Path (Join-Path $_.FullName "pom.xml") } |
  ForEach-Object {
    Push-Location $_.FullName
    if ($IsWindows) { .\mvnw.cmd test } else { ./mvnw test }
    Pop-Location
  }
```

The test suites cover authentication, JWT filtering, gateway routing and
security, discovery controllers and services, publishing moderation, outbox
messaging, visits, travel programs, and application context startup.

Test reports are written to each service's `target/surefire-reports`
directory.

## Development workflows

### Package a service

```powershell
cd authentication-service
.\mvnw.cmd clean package
```

The executable JAR is written to `target/`.

### Run a service JAR

```powershell
java -jar target\authentication-service-0.0.1-SNAPSHOT.jar
```

Replace the JAR name with the selected service artifact.

### View infrastructure state

```powershell
docker compose ps
docker compose logs -f postgres
docker compose logs -f rabbitmq
```

### Reset local infrastructure

```powershell
docker compose down -v
docker compose up -d postgres rabbitmq
```

Resetting removes all PostgreSQL databases and RabbitMQ state. Recreate the
empty databases and then restart the Spring services before reseeding.

## Troubleshooting

### PostgreSQL is unavailable

Check container health and logs:

```powershell
docker compose ps
docker compose logs postgres
```

Verify that port `5433` is not already in use and that the database credentials
match `docker-compose.yml`.

### Database names are missing

The init script runs only when the PostgreSQL volume is first initialized.
If it did not run on an existing volume, recreate the infrastructure with
`docker compose down -v`, then start PostgreSQL again.

### A service cannot reach RabbitMQ

Confirm that RabbitMQ is running and listening on `5672`:

```powershell
docker compose ps rabbitmq
docker compose logs rabbitmq
```

Open the management UI and verify that
`turathna.posts.exchange`,
`discovery.post-approved.queue`, and their binding exist after both messaging
services start.

### JWT requests are unauthorized

For protected requests:

1. Log in through `/auth/login`.
2. Copy the returned `token`.
3. Send `Authorization: Bearer <token>`.
4. Confirm `JWT_SECRET` is identical across Authentication, Gateway,
   Visit & Travel, and Publishing & Moderation.

The gateway returns `401` for missing or invalid authentication and `403`
for authenticated users who lack the required role.

### Gateway route cannot reach a backend

Check the service host variables in
`api-gateway/src/main/resources/application.properties`, then verify that the
target Spring service is running on its configured port.
