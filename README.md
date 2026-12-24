# TaskFlow – Team Task Manager

Semester project for **Team Project – IT** (Vistula University).

TaskFlow is a web application for managing tasks in categories. Tasks have a priority, an optional due date and a status. The application detects overdue tasks, supports search and filtering, and shows statistics calculated with SQL queries on the database.

| | |
|---|---|
| **Live application** | **[https://REPLACE-WITH-PUBLIC-URL](https://taskflow.coffeedev.dev/)** |
| API documentation (Swagger UI) | https://REPLACE-WITH-PUBLIC-URL/swagger-ui.html |
| Repository | https://github.com/REPLACE-OWNER/taskflow |

## Team

| Student ID | Name | GitHub |
|---|---|---|
| 71536 | Vladyslav Khoroshun | [Vladyslav-Khoroshun-71536](https://github.com/Vladyslav-Khoroshun-71536) |
| 73705 | Mykhailo Liebiediev | [Wonkiest29](https://github.com/Wonkiest29) |

### Individual contributions

| Area | 71536 Vladyslav Khoroshun | 73705 Mykhailo Liebiediev |
|---|---|---|
| Backend base | | Original Task Manager REST API and PostgreSQL schema (previous assignment) |
| Domain extension | Priority, due date, overdue detection, category colours | Category update and delete with task detaching |
| Service layer and validation | Service layer, Bean Validation, unified error responses | Review |
| SQL and statistics | Native SQL statistics queries, filtering with specifications | Review |
| Frontend | Tasks, categories and statistics pages (HTML, CSS, JavaScript, fetch) | Review and testing |
| Tests | Unit, web layer and integration tests | Review |
| Deployment | | Docker, Docker Compose, server, subdomain, HTTPS |
| Documentation | README, API examples, architecture diagram | Screenshots of the deployed application |

All changes were merged through Pull Requests, see the repository's *Pull requests* tab.

## Features

- Create, edit, delete and complete tasks
- Priority (`LOW`, `MEDIUM`, `HIGH`), optional due date and description
- Categories with colours: create, rename, delete (tasks of a deleted category become uncategorized)
- Search by title or description; filter by category, status, priority and overdue
- Overdue detection (open task with a due date in the past)
- Statistics: totals, completion rate, tasks per category and per priority
- Validation with field-level error messages
- REST API documented with OpenAPI / Swagger UI

## Architecture

```mermaid
flowchart LR
    U[Browser<br>HTML / CSS / JavaScript] -- "fetch() JSON over HTTPS" --> C
    subgraph App[Spring Boot 3.5 · Java 21]
        C[REST controllers<br>/api/v1/tasks<br>/api/v1/categories<br>/api/v1/statistics] --> S[Services<br>validation · business rules]
        S --> R[Spring Data JPA repositories<br>specifications · native SQL]
        H[GlobalExceptionHandler] -.-> C
    end
    R -- JDBC --> D[(PostgreSQL 16)]
```

| Layer | Package | Responsibility |
|---|---|---|
| API | `*.api` | REST controllers, request/response records, validation annotations |
| Service | `*.service` | Business rules: overdue logic, category checks, transactions |
| Repository | `*.repository` | JPA repositories, dynamic filters (`TaskSpecifications`), native SQL statistics |
| Domain | `*.domain` | JPA entities `Task`, `Category`, enum `Priority` |
| Shared | `shared.*` | Error handling, CORS, clock configuration |

### Database schema

```mermaid
erDiagram
    CATEGORIES ||--o{ TASKS : contains
    CATEGORIES {
        bigint id PK
        varchar name UK
        varchar color
    }
    TASKS {
        bigint id PK
        varchar title
        varchar description
        boolean completed
        varchar priority
        date due_date
        bigint category_id FK
        timestamptz created_at
        timestamptz updated_at
    }
```

`tasks.category_id` uses `ON DELETE SET NULL`; the schema is in `src/main/resources/schema.sql`, demo data in `data.sql`.

## REST API

Base path: `/api/v1`. All bodies are JSON. Full interactive documentation: `/swagger-ui.html`.

| Method | Endpoint | Description | Success |
|---|---|---|---|
| GET | `/tasks?categoryId=&completed=&priority=&q=&overdue=` | List tasks with optional filters | 200 |
| GET | `/tasks/{id}` | Get one task | 200 |
| POST | `/tasks` | Create a task | 201 |
| PUT | `/tasks/{id}` | Replace a task | 200 |
| PATCH | `/tasks/{id}/status` | Mark as completed / open | 200 |
| DELETE | `/tasks/{id}` | Delete a task | 204 |
| GET | `/categories` | List categories with task counts | 200 |
| GET | `/categories/{id}` | Get one category | 200 |
| POST | `/categories` | Create a category | 201 |
| PUT | `/categories/{id}` | Update a category | 200 |
| DELETE | `/categories/{id}` | Delete a category, tasks become uncategorized | 204 |
| GET | `/statistics` | Summary statistics | 200 |

### Examples

**Create a task**

```http
POST /api/v1/tasks
Content-Type: application/json

{
  "title": "Prepare defence",
  "description": "Review REST API and tests",
  "priority": "HIGH",
  "dueDate": "2027-01-10",
  "categoryId": 1
}
```

```json
{
  "id": 5,
  "title": "Prepare defence",
  "description": "Review REST API and tests",
  "completed": false,
  "priority": "HIGH",
  "dueDate": "2027-01-10",
  "overdue": false,
  "categoryId": 1,
  "categoryName": "University",
  "categoryColor": "#2563eb",
  "createdAt": "2026-12-24T15:30:00Z",
  "updatedAt": "2026-12-24T15:30:00Z"
}
```

**Change status**

```http
PATCH /api/v1/tasks/5/status
Content-Type: application/json

{ "completed": true }
```

**Statistics**

```json
{
  "total": 4,
  "completed": 1,
  "open": 3,
  "overdue": 1,
  "completionRate": 25.0,
  "byPriority": { "LOW": 1, "MEDIUM": 1, "HIGH": 2 },
  "byCategory": [
    { "name": "University", "total": 2, "completed": 1 },
    { "name": "Work", "total": 1, "completed": 0 },
    { "name": "Personal", "total": 1, "completed": 0 }
  ]
}
```

**Validation error (400)**

```json
{
  "timestamp": "2026-12-24T15:31:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/tasks",
  "fieldErrors": { "title": "Title is required" }
}
```

Other errors: `404` unknown task or category, `409` duplicate category name, `400` unknown category id, malformed JSON or invalid enum value.

More ready-to-run requests: `requests.http` (IntelliJ HTTP client).

## SQL

Statistics use native SQL in `TaskRepository`:

```sql
SELECT COALESCE(c.name, 'Uncategorized') AS name,
       COUNT(t.id) AS total,
       COUNT(CASE WHEN t.completed THEN 1 END) AS completed
FROM tasks t
LEFT JOIN categories c ON c.id = t.category_id
GROUP BY c.name
ORDER BY total DESC, name ASC;
```

Filtering uses JPA Criteria specifications (`TaskSpecifications`), deleting a category uses a bulk JPQL update.

## Tests

```
./gradlew test
```

| Test class | Type | What it checks |
|---|---|---|
| `TaskServiceTest` | Unit (Mockito, fixed clock) | Unknown category rejected, trimming, overdue logic, deleting a missing task |
| `TaskControllerTest` | Web layer (`@WebMvcTest`) | 201 on create, 400 with field errors, invalid enum, 404, 204 on delete |
| `StatisticsIntegrationTest` | Integration (`@SpringBootTest`, H2 in PostgreSQL mode) | Native SQL statistics, search and overdue filters, deleting a category |
| `TaskflowApplicationTests` | Smoke | Application context starts |

Tests use an in-memory H2 database, so no PostgreSQL is needed to run them.

## Run locally

### Option A – Docker Compose (application + PostgreSQL)

```
cp .env.example .env
docker compose up -d --build
```

Open http://localhost:8082.

### Option B – without a database server (embedded H2)

```
gradlew.bat bootRun --args="--spring.profiles.active=local"
```

Open http://localhost:8080. The `local` profile uses an embedded H2 database stored in `build/localdb` with the same demo data. H2 is added only to `bootRun` and is not part of the production JAR.

### Option C – IntelliJ / Gradle with your own PostgreSQL

Requirements: JDK 21, PostgreSQL 14+.

```
createdb taskflow
set POSTGRES_USER=postgres
set POSTGRES_PASSWORD=your_password
gradlew.bat bootRun
```

Open http://localhost:8080. The schema and demo data are created automatically on startup.

| Variable | Default | Description |
|---|---|---|
| `POSTGRES_HOST` | `localhost` | Database host |
| `POSTGRES_PORT` | `5432` | Database port |
| `POSTGRES_DB` | `taskflow` | Database name |
| `POSTGRES_USER` | `taskflow` | Database user |
| `POSTGRES_PASSWORD` | empty | Database password |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:8080` | Allowed origins for `/api/**` |
| `PORT` | `8080` | HTTP port |

## Deployment

The application runs on the team server with Docker Compose (`docker-compose.yml`): one container with the Spring Boot application and one with PostgreSQL 16 with a persistent volume. A reverse proxy forwards the public subdomain with HTTPS to port `8082`. The containers use `restart: unless-stopped`, so the application stays available after a server restart.

## Screenshots

| Tasks | Statistics |
|---|---|
| ![Tasks](docs/screenshots/tasks.png) | ![Statistics](docs/screenshots/statistics.png) |
| ![Categories](docs/screenshots/categories.png) | ![Swagger](docs/screenshots/swagger.png) |

## Technologies

Java 21 · Spring Boot 3.5 (Web, Data JPA, Validation) · PostgreSQL 16 · springdoc-openapi · HTML, CSS, JavaScript (fetch API) · JUnit 5, Mockito, MockMvc, H2 · Gradle · Docker Compose
