# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Development Commands

```bash
# Build
./gradlew clean build

# Run locally (start infra first)
docker-compose up -d
./gradlew bootRun

# Development with auto-reload (two terminals)
./gradlew build --continuous
./gradlew bootRun

# Linting
./gradlew ktlintCheck          # Check violations
./gradlew ktlintFormat         # Auto-fix

# Testing
./gradlew test                 # All tests
./gradlew :web:test            # Single module (web, core, infra:jpa, etc.)
./gradlew :web:test --tests "com.huspy.template.web.controllers.AgentControllerIntegrationTest" # Single test class

# Architecture verification
./gradlew verifyLayerCommunication   # Enforce layer dependency rules

# Coverage
./gradlew jacocoRootReport    # Aggregated report at application/build/reports/jacoco/
```

**Required env vars for private dependencies:** `GIT_USERNAME` and `GIT_PASSWORD` (GitHub PAT).

## Architecture

This is a **Kotlin Spring Boot 3** microservice template using **clean architecture** with strict layer isolation.

### Module Structure

```
application/  → Spring Boot entry point, config, metrics. Depends on all other modules.
web/          → REST controllers, request/response DTOs, validation, exception handling.
core/         → Pure domain logic: entities, use cases, gateway interfaces, DTOs. No framework deps.
infra/jpa/    → JPA entities, Spring Data repositories, gateway implementations, Flyway migrations.
infra/clock/  → Clock bean abstraction.
```

### Layer Dependency Rules (enforced by `verifyLayerCommunication` task)

- **core** → must NOT depend on infra, web, or application
- **infra** → must NOT depend on web or application
- **web** → must NOT depend on application

### Key Patterns

- **Gateway pattern**: `core` defines interfaces (e.g., `AgentGateway`), `infra/jpa` implements them (e.g., `JpaAgentGateway`)
- **Use cases**: Business logic lives in `core/.../usecases/` as Spring services injected into controllers
- **Domain exceptions**: Sealed class `DomainException` (Conflict, NotFound, Forbidden, etc.) mapped to HTTP status codes by `GlobalExceptionHandler`
- **Result type**: Infrastructure operations return `Result<T>` for safe error propagation
- **Test fixtures**: Shared via Gradle `testFixtures` source set in each module (e.g., `core/src/testFixtures/`), consumed as `testImplementation(testFixtures(projects.core))`
- **ObjectMapper** belongs only in web/infra layers, never in core

### Testing

- Integration tests use `AbstractIntegrationTest` base class with Testcontainers (PostgreSQL), MockMvc, and `@ActiveProfiles("test")`
- Test data generated via fixture classes using DataFaker
- Tests organized with `@Nested` inner classes
- MockK for mocking, AssertJ for assertions

### API

- All endpoints prefixed with `/api`
- Swagger UI at `/swagger-ui/index.html` (enabled in local profile)
- Pagination via `PaginatedResult<T>` wrapper

## Conventions

- **Commit messages**: Conventional Commits format — `feat(TICKET): description`, `fix(TICKET): description`, `chore: description`
- **Kotlin style**: ktlint enforced, 4-space indent, 120 char line length, no star imports
- **Database migrations**: Flyway in `infra/jpa/src/main/resources/db/migration/`, schema managed by Flyway (not Hibernate ddl-auto)
- **Kafka topics**: Must be declared in `docker-compose.yml` for local development
- **JPA entities**: Must be regular classes, NOT data classes. Override `equals`/`hashCode` using only the entity ID, and override `toString` without including child entities to avoid cyclic dependencies
- **Domain exceptions**: Must inherit `RuntimeException` (not `Exception`) so that Spring `@Transactional` rollback works correctly in Kotlin
- **@Transactional**: Place on use case/service methods, not on gateway methods. Use `@Transactional(readOnly = true)` for read-only use cases to improve performance. Must only be called by external callers — never from one method to another within the same class (Spring proxies won't intercept internal calls). Exception: for batch processing, place `@Transactional` on the called method within the use case to avoid filling the Persistence Context
- **Optimistic locking**: Add `@Version` field to entities that are frequently updated. Do not add `@Version` to read-only/append-only entities
- **Projections**: Prefer interface-based projections over fetching whole entities for read-only queries to avoid unnecessary data loading and JPA overhead

## Tech Stack

Kotlin 2.1.20, Java 21, Spring Boot 3.4.10, PostgreSQL 18, Flyway, Kafka (Confluent 7.9.1), Testcontainers, JUnit 5, MockK, AssertJ, ktlint
