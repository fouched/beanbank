# Bean Bank

Bean Bank is a reference implementation of a modern banking platform built as a **Modular Monolith** using Spring Boot and Spring Modulith.

The project demonstrates how to build a production-oriented application using clear module boundaries, event-driven collaboration between slices, database migrations per module and JWT-based security.

The goal is not to showcase every Spring feature, but rather to provide a pragmatic architecture that remains simple, maintainable, and easy to evolve.

---

## Architectural Principles

Apex follows a number of deliberate design decisions:
- Modular Monolith instead of Microservices
- Spring Modulith for module boundaries and documentation
- MyBatis for explicit SQL and data access
- JPA for standard CRUD operations
- Flyway for database migrations
- JWT authentication with RSA signing
- Role-based tokens with database-backed permission resolution
- PostgreSQL as the primary datastore
- Domain events for module collaboration
- Slice-oriented architecture rather than technical layers

The project favors simplicity and maintainability over framework complexity.

---

## Modules

The application is organized into business-focused modules:

| Module | Responsibility |
|----------|----------------|
| Security | Authentication, authorization, JWT handling, permissions |
| User | Customer and user management |
| Account | Bank account management |
| Transaction | Money movement and transaction processing |
| Notification | Notification handling and event consumers |

Each module owns:

- Its code
- Its database migrations
- Its internal implementation details
- Its published events and public API

---

## Technology Stack

- Java 25
- Spring Boot 4
- Spring Modulith
- Spring Security 7
- MyBatis
- JPA
- Flyway
- PostgreSQL
- JWT / Nimbus JOSE
- Caffeine Cache
- Maven

---

## Project Structure

```text
src/main/java/com/apex/beanbank
├── account
├── notification
├── security
├── transaction
├── user
└── common

src/main/resources/db/migration
├── __root
├── account
├── notification
├── security
├── transaction
└── user
```

Database migrations are organized per module and executed through Spring Modulith's Flyway integration.

---

## Security Model

Apex uses stateless JWT authentication.

JWTs contain:

- User identifier
- Email address
- Roles

JWTs intentionally do **not** contain individual permissions.

Permissions are resolved from the database and cached using Caffeine. This keeps token size stable as the permission model evolves.

Example:

```text
ROLE_ADMIN
    ↓
Permission Registry
    ↓
user.read
user.create
account.read
account.create
...
```

---

## Running Locally

### Prerequisites

- Java 25+
- PostgreSQL
- Maven

### Generate Development JWT Keys

Before starting the application, generate local RSA signing keys:

```bash
./scripts/generate-dev-keys.sh
```

This creates:

```text
src/main/resources/certs/private.pem
src/main/resources/certs/public.pem
```

The application will not start without these keys.

### Start PostgreSQL

A `compose.yml` is provided. 

Alternatively, ensure PostgreSQL is running and that the configured database exists - see `docker\postgres\init\01-schemas.sql`

### Run the Application

```bash
./mvnw spring-boot:run
```

Or from your IDE:

```text
BeanbankApplication
```

Flyway migrations will execute automatically during startup.

Additional once-off setup up scripts are excluded from migrations by design. 

Please see SETUP.md 

<b>Note:</b> Must be run after initial migrations are applied on application startup.</b>

---

## Modulith Documentation

Module boundaries can be validated and documented using the included Modulith tests.

The generated documentation includes:

- Module dependency diagrams
- PlantUML diagrams
- Module canvases

Generated output is written under:

```text
target/spring-modulith-docs
```

---

## Learning Goals

This repository serves as:

- A Spring Boot reference implementation
- A Spring Modulith learning project
- An example of slice-oriented architecture
- A pragmatic alternative to premature microservices
- A showcase of when a SQL first approach should be used

---

## Systems complicate themselves. We don't have to.

Have fun!