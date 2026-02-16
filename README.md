# TaskFlow MVP - Spring Boot Full-Stack Project

TaskFlow MVP is a realistic startup-style **Task Manager** project for placements and portfolio demos.
It includes a production-style Spring Boot backend, JWT auth with role-based access, PostgreSQL persistence,
file uploads, and a lightweight frontend to consume APIs.

## Tech Stack
- **Backend:** Java 17, Spring Boot 3, Spring Security, Spring Data JPA, Hibernate Validation
- **Database:** PostgreSQL
- **Authentication:** JWT (signup/login), roles: `ROLE_USER`, `ROLE_ADMIN`
- **Frontend:** Simple HTML/CSS/Vanilla JS client (`src/main/resources/static/index.html`)
- **Build Tool:** Maven

## Project Structure (Clean Layered Architecture)
```
src/main/java/com/startup/taskmanager
├── config        # security/web config, seed data
├── controller    # REST controllers
├── dto           # request/response objects
├── entity        # JPA entities
├── exception     # global exception handling
├── repository    # data access layer
├── security      # JWT + rate-limit filters
├── service       # business interfaces
├── service/impl  # service implementations
└── util          # mappers/helpers
```

## Core Features
- JWT authentication: signup/login
- Role-based authorization (`USER`, `ADMIN`)
- CRUD APIs for tasks
- Pagination and search
- Validation and standardized error handling
- Admin APIs for user status and global task list
- File upload for task attachments
- Basic in-memory rate limiting (100 req/min per IP)
- Seed data for quick demo

## Local Setup (Step-by-Step)
### 1) Prerequisites
- Java **17+**
- Maven **3.9+**
- PostgreSQL **14+**

### 2) Create database
```sql
CREATE DATABASE task_manager;
```

### 3) Configure environment
Copy `.env.example` and set values in your shell/IDE env configuration:
```bash
export DB_URL=jdbc:postgresql://localhost:5432/task_manager
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=ZXhhbXBsZWV4YW1wbGVleGFtcGxlZXhhbXBsZWV4YW1wbGUxMjM0NTY3ODkw
export JWT_EXPIRATION_MS=86400000
```

### 4) Build and run
```bash
mvn clean spring-boot:run
```
App runs at: `http://localhost:8080`

### 5) Open frontend
Visit `http://localhost:8080/` and test signup/login/tasks.

## Seed Data
On first run:
- Admin user: `admin@taskflow.dev / Admin@123`
- User: `riya@taskflow.dev / User@1234`
- 2 sample tasks auto-created

## API Endpoints
### Auth
- `POST /api/auth/signup`
- `POST /api/auth/login`

### User Task APIs (JWT required)
- `POST /api/tasks` (multipart: `task` JSON + optional `file`)
- `PUT /api/tasks/{id}`
- `GET /api/tasks/{id}`
- `GET /api/tasks?page=0&size=10&status=TODO&q=keyword`
- `DELETE /api/tasks/{id}`

### Admin APIs (`ROLE_ADMIN`)
- `GET /api/admin/users?page=0&size=10&q=riya`
- `PATCH /api/admin/users/{id}/status`
- `GET /api/admin/tasks?page=0&size=10&q=api`

## Database Schema
- SQL schema file: `docs/schema.sql`
- Runtime tables managed by Hibernate (`spring.jpa.hibernate.ddl-auto=update`)

## Postman
Collection is available at:
- `postman/task-manager-mvp.postman_collection.json`

## Interview Explanation (How to discuss this project)
### Why this architecture?
- **Controller layer** keeps HTTP concerns separate from business logic.
- **Service layer** owns use-cases (auth, task lifecycle, admin operations).
- **Repository layer** abstracts persistence and keeps code testable.
- **DTOs** avoid exposing entities directly and keep API contracts stable.
- **Global exception handler** ensures predictable API error format.

### Key endpoint walkthrough
1. **Signup (`POST /api/auth/signup`)**
   - Validates request
   - Hashes password using BCrypt
   - Stores user with `ROLE_USER`
   - Returns JWT token for immediate use

2. **Create task (`POST /api/tasks`)**
   - JWT filter authenticates token
   - Controller accepts multipart (`task` + optional file)
   - Service checks current user, saves task + attachment path
   - Returns created task response DTO

3. **Admin user management (`PATCH /api/admin/users/{id}/status`)**
   - Endpoint protected by role-based security
   - Admin toggles user active/inactive state
   - Disabled users can no longer authenticate

## Future Improvements (2 ideas)
1. Replace in-memory rate limiting with Redis-based distributed rate limiting for multi-instance deployments.
2. Add unit/integration tests (service + controller slice tests) and CI pipeline for automated quality checks.
