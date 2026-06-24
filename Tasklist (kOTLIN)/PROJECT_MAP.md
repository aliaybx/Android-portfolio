# Tasklist (Kotlin) — PROJECT MAP

## TECH_STACK
| Component | Version | Rationale |
|---|---|---|
| Kotlin | **2.4.0** | Latest stable (Jun 3, 2026). `kotlin("jvm")` + `kotlin("plugin.serialization")` plugins. |
| Gradle | **9.5.1** | Max version fully supported by KGP 2.4.0. Kotlin DSL build scripts. |
| Java | **25.0.1** (LTS) | JVM toolchain. |
| Javalin | **7.2.2** | REST framework. Lightweight, Jetty 12-based. |
| kotlinx-serialization-json | **1.11.0** | JSON serialization. Custom `JsonMapper` bridge to Javalin. |
| clikt | **5.1.0** | CLI startup args (`--port`, `--host`). Supersedes deprecated kotlinx-cli. |
| Logback | **1.5.13** | SLF4J implementation. Async appender + rolling file + console. |
| SLF4J | **2.0.16** | Logging facade. |
| JUnit 5 + kotlin.test | — | Test framework. |
| javalin-testtools | **7.2.2** | Integration test utilities (HTTP client in-process). |

### Dependency coordinates
```kotlin
plugins {
    kotlin("jvm") version "2.4.0"
    kotlin("plugin.serialization") version "2.4.0"
    application
}
dependencies {
    implementation("io.javalin:javalin:7.2.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    implementation("com.github.ajalt.clikt:clikt:5.1.0")
    implementation("ch.qos.logback:logback-classic:1.5.13")
    implementation("org.slf4j:slf4j-api:2.0.16")
    testImplementation(kotlin("test"))
    testImplementation("io.javalin:javalin-testtools:7.2.2")
}
```

## ARCHITECTURE

```
src/
├── main/
│   ├── kotlin/com/tasklist/
│   │   ├── Main.kt                     # clikt command + Javalin server startup
│   │   ├── api/
│   │   │   ├── KotlinxJsonMapper.kt    # Custom JsonMapper (kotlinx.serialization bridge)
│   │   │   └── TaskController.kt       # Route handlers + request DTOs
│   │   ├── core/
│   │   │   └── Logging.kt              # Logger factory (inline reified)
│   │   └── domain/
│   │       ├── Task.kt                 # @Serializable data class
│   │       ├── TaskRepository.kt       # Interface
│   │       └── InMemoryTaskRepository.kt # ConcurrentHashMap impl
│   └── resources/
│       └── logback.xml                 # Async + console + rolling file
└── test/
    └── kotlin/com/tasklist/
        ├── InMemoryTaskRepositoryTest.kt  # Unit tests (10)
        └── TasklistIntegrationTest.kt      # Integration tests via javalin-testtools (10)
```

### Domain model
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

### API endpoints
| Method | Path | Body | Response |
|---|---|---|---|
| GET | `/api/tasks` | — | `List<Task>` (200) |
| POST | `/api/tasks` | `CreateTaskRequest` | `Task` (201) |
| GET | `/api/tasks/{id}` | — | `Task` (200) / 404 |
| PUT | `/api/tasks/{id}` | `UpdateTaskRequest` | `Task` (200) / 404 |
| DELETE | `/api/tasks/{id}` | — | 204 / 404 |

## SYSTEM_FLOW
```
Client ──HTTP──▶ Javalin ──▶ TaskController
                   │                │
                   │  KotlinxJson   ▼
                   │  JsonMapper    TaskRepository (ConcurrentHashMap)
                   │                │
                   └── JSON ────────┘
```
- All serialization through `KotlinxJsonMapper` — a custom `io.javalin.json.JsonMapper` using `kotlinx.serialization.encodeToString/decodeFromString`.
- Requests deserialized via `fromJsonString` using `serializer(Type)` for proper type resolution.
- Responses serialized via `toJsonString` with fallback for `EmptyList` and generic containers.
- Storage: `ConcurrentHashMap<String, Task>` inside `InMemoryTaskRepository`. No persistence (in-memory only).

## SAFE LOGGING
- **Facade**: SLF4J 2.0.16
- **Backend**: Logback 1.5.13 with `AsyncAppender` (non-blocking).
- **Appenders**: Console (stdout) + Rolling file (`logs/tasklist.log`, 7-day rotation).
- **Levels**: INFO (request start/end), ERROR (unhandled exceptions).
- **Format**: `[2026-06-21T14:00:00] [INFO ] [c.tasklist.Main] GET /api/tasks -> 200 (12ms)`

## ORPHANS & PENDING
- [x] Gradle wrapper (9.5.1) — configured, distribution cached.
- [x] Unit tests — `InMemoryTaskRepository` (7 tests) passing.
- [x] Integration tests — `TasklistIntegrationTest` (10 tests) passing via `javalin-testtools`.
- [x] Error handling — 400 for blank title, 404 for missing resources.
- [ ] Health check endpoint (`GET /api/health`) — low priority, not in scope.
- [ ] Rate limiting / input validation beyond blank title check — low priority.
- [ ] OpenAPI / Swagger docs — not in scope.

## Milestone Status

| # | Milestone | Status | Verification |
|---|---|---|---|
| M1 | Project scaffold | ✅ DONE | `./gradlew build` passes |
| M2 | Domain + Repository | ✅ DONE | 7 unit tests pass |
| M3 | JsonMapper bridge | ✅ DONE | Serialization round-trip verified |
| M4 | REST API routes | ✅ DONE | All 5 endpoints respond correctly |
| M5 | Startup + CLI | ✅ DONE | `--port`, `--host` via clikt |
| M6 | Logging | ✅ DONE | Async appender, INFO/ERROR levels |
| M7 | Integration tests | ✅ DONE | 10 tests cover all CRUD + error paths |
