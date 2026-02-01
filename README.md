# Todo Challenge

## Service Description and Assumptions

This service provides a simple Todo management API with support for task lifecycle
management and automatic status updates.

---

## Tech Stack

Multi-module **Java + Spring Boot** application.

- Java 21
- Gradle (Kotlin DSL)
- Spring Boot
- Actuator, Prometheus
- JOOQ
- H2 (in-memory)
- Docker (multi-stage build)

---

## Project Structure

```
.
├── build-logic  # Gradle convention plugins
├── model        # Domain model and DTOs
├── core         # Spring Boot application (API, services, persistence)
├── core-client  # Client library for interacting with the API
├── gradle       # Gradle wrapper & version catalog
└── Dockerfile
```

---

## Build the Project

### Full build (with tests)

```bash
./gradlew clean build
```

---

### Build Docker Image

The Docker image uses a **multi-stage build** and reuses the Gradle cache
to speed up rebuilds.

```bash
docker build -t todo-challenge .
```

### Run Docker Container

```bash
docker run --rm -p 8080:8080 todo-challenge
```

Swagger will be available at:

```
http://localhost:8080/swagger-ui.html
```

Prometheus metrics can be found at:

```
http://localhost:8080/actuator/prometheus
```

---

## Requirements

- Docker
- Gradle Wrapper (included)
- Java 21 (for local run)


### Made Assumptions

- A todo item can have one of the following statuses: NOT_DONE, DONE, PAST_DUE.
- Items with `dueDate = null` are never considered past due.
- An item becomes `PAST_DUE` automatically when the current time exceeds its due date.
- Status transition to `PAST_DUE` is handled asynchronously by a scheduled job.
- The scheduled job is idempotent and can be safely retried.
- Optimistic locking is used to prevent concurrent update conflicts.
- The system runs as a single service instance; distributed locking (ShedLock) is included
  to allow safe future horizontal scaling.
- Data persistence is in-memory (H2) and is reset on application restart.