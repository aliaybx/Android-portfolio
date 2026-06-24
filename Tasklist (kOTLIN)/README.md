# Tasklist REST API

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.0-blueviolet?logo=kotlin)
![Javalin](https://img.shields.io/badge/Framework-Javalin%207.2-blue)
![REST](https://img.shields.io/badge/API-RESTful-green)
![JSON](https://img.shields.io/badge/Serialization-kotlinx--json-orange)
![Testing](https://img.shields.io/badge/Testing-JUnit%205-yellow)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)

A lightweight, production-ready **Task Management REST API** built with **Kotlin**, **Javalin 7**, and **kotlinx-serialization**. Features full CRUD operations, in-memory storage, structured logging, and comprehensive integration tests.

---

## Overview

Tasklist is a backend REST API that provides a complete task management system. It demonstrates **server-side Kotlin development**, **RESTful API design**, **JSON serialization**, **dependency management with Gradle**, and **integration testing**. The API serves as a clean example of how to build a production-quality HTTP service using Kotlin's modern ecosystem.

---

## Features

- **Full CRUD Operations** — Create, Read, Update, and Delete tasks via REST endpoints
- **In-Memory Storage** — Thread-safe task storage using `ConcurrentHashMap`
- **Input Validation** — Validates required fields (title must not be blank)
- **Proper HTTP Status Codes** — 200 OK, 201 Created, 204 No Content, 400 Bad Request, 404 Not Found
- **Structured Logging** — SLF4J + Logback with async appender and rolling file rotation
- **CLI Configuration** — Configurable port and host via `--port` and `--host` flags (powered by Clikt)
- **Custom JSON Serialization** — `kotlinx-serialization` bridge to Javalin's `JsonMapper`
- **Comprehensive Testing** — 7 unit tests + 10 integration tests covering all endpoints and error paths

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Kotlin 2.4.0** | Primary language with `kotlin("jvm")` plugin |
| **Javalin 7.2.2** | Lightweight REST framework (Jetty 12-based) |
| **kotlinx-serialization-json 1.11.0** | JSON serialization/deserialization |
| **Clikt 5.1.0** | CLI argument parsing (`--port`, `--host`) |
| **Logback 1.5.13** | Logging backend with async appender + rolling file |
| **SLF4J 2.0.16** | Logging facade |
| **JUnit 5 + javalin-testtools** | Unit and integration testing |
| **Gradle 9.5.1** | Build system with Kotlin DSL |

---

## Architecture

```
src/
├── main/kotlin/com/tasklist/
│   ├── Main.kt                          # Clikt command + Javalin server startup
│   ├── api/
│   │   ├── KotlinxJsonMapper.kt         # Custom JsonMapper bridge
│   │   └── TaskController.kt            # Route handlers + request DTOs
│   ├── core/
│   │   └── Logging.kt                   # Logger factory (inline reified)
│   └── domain/
│       ├── Task.kt                      # @Serializable data class
│       ├── TaskRepository.kt            # Interface
│       └── InMemoryTaskRepository.kt    # ConcurrentHashMap implementation
│   └── resources/
│       └── logback.xml                  # Async + console + rolling file
└── test/kotlin/com/tasklist/
    ├── InMemoryTaskRepositoryTest.kt    # 7 unit tests
    └── TasklistIntegrationTest.kt       # 10 integration tests
```

### API Endpoints

| Method | Path | Body | Response |
|---|---|---|---|
| `GET` | `/api/tasks` | — | `200 OK` → `List<Task>` |
| `POST` | `/api/tasks` | `CreateTaskRequest` | `201 Created` → `Task` |
| `GET` | `/api/tasks/{id}` | — | `200 OK` → `Task` / `404 Not Found` |
| `PUT` | `/api/tasks/{id}` | `UpdateTaskRequest` | `200 OK` → `Task` / `404 Not Found` |
| `DELETE` | `/api/tasks/{id}` | — | `204 No Content` / `404 Not Found` |

### Domain Model

```kotlin
@Serializable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val completed: Boolean = false,
    val createdAt: String = Instant.now().toString(),
    val updatedAt: String? = null,
)
```

### Data Flow

```
Client ──HTTP──▶ Javalin ──▶ TaskController
                    │              │
                    │  KotlinxJson │
                    │  JsonMapper  ▼
                    │              TaskRepository
                    │              (ConcurrentHashMap)
                    │              │
                    └── JSON ──────┘
```

---

## What I Learned

- **Server-Side Kotlin** — Building a production HTTP service entirely in Kotlin
- **Javalin Framework** — Routing, middleware, exception handling, and response mapping
- **Custom JsonMapper** — Bridging `kotlinx.serialization` to Javalin's serialization interface for proper type resolution
- **RESTful API Design** — Proper HTTP methods, status codes, and resource URL conventions
- **Dependency Injection Without Frameworks** — Manual constructor injection for clean, testable code
- **Integration Testing** — Using `javalin-testtools` to test full HTTP request/response cycles in-process
- **Structured Logging** — Async appender configuration with rolling file policy for production readiness
- **CLI with Clikt** — Type-safe command-line argument parsing

---

## Installation

### Prerequisites
- JDK 17+
- Gradle 9.5+ (or use the included wrapper)

### Build & Run

```bash
# Clone the repository
git clone https://github.com/aliaybx/tasklist.git

# Build the project
./gradlew build

# Run the server (default: http://localhost:7000)
./gradlew run

# Run with custom port and host
./gradlew run --args="--port 8080 --host 0.0.0.0"
```

### Test

```bash
# Run all tests
./gradlew test
```

### API Usage Examples

```bash
# Create a task
curl -X POST http://localhost:7000/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Learn Kotlin", "description": "Complete the Kotlin course"}'

# Get all tasks
curl http://localhost:7000/api/tasks

# Get a specific task
curl http://localhost:7000/api/tasks/<task-id>

# Update a task
curl -X PUT http://localhost:7000/api/tasks/<task-id> \
  -H "Content-Type: application/json" \
  -d '{"title": "Learn Kotlin Advanced", "completed": true}'

# Delete a task
curl -X DELETE http://localhost:7000/api/tasks/<task-id>
```

---

## Future Improvements

- [ ] **Persistent Storage** — Add PostgreSQL or SQLite backend via Exposed or Room
- [ ] **Authentication** — JWT-based user authentication and authorization
- [ ] **Pagination** — Support `page` and `limit` query parameters for large datasets
- [ ] **OpenAPI/Swagger** — Auto-generated API documentation
- [ ] **Docker Support** — Containerized deployment with Dockerfile
- [ ] **Rate Limiting** — Protect against abuse with rate limiting middleware
- [ ] **Health Check** — `GET /api/health` endpoint for monitoring
- [ ] **CORS Support** — Enable cross-origin requests for web clients

---

## License

This project is available under the MIT License. See [LICENSE](LICENSE) for details.

---

## Author

**Ali Aybx** — Junior Android/Kotlin Developer  
[GitHub](https://github.com/aliaybx) • [LinkedIn](https://www.linkedin.com/in/ali-ayoub-233632369/)