# Assignment & Submission Management System (ASMS)

A role-based full-stack web application for a school/college that lets **teachers** create and grade
assignments, **students** submit their work, and an **admin** manage the underlying users, classes,
subjects, and teacher-subject assignments.

Built as a submission for the OnnoRokom Projukti Assistant Software Engineer recruitment project.

## 1. Overview

- **Admin** manages users, classes/courses, subjects, and assigns teachers to subjects; can view all
  assignments and submissions.
- **Teacher** creates/updates/deletes assignments for the subjects they are assigned to, publishes or
  keeps them as drafts, views submissions, and grades them with marks and feedback.
- **Student** views published assignments for their own class, submits an answer, can update it before
  the deadline, and can see their status, marks, and feedback once graded.

## 2. Technology Stack

| Layer          | Technology |
|----------------|------------|
| Frontend       | Next.js 14 (App Router), React 18, TypeScript, Tailwind CSS, React Hook Form + Zod, Axios |
| Backend        | Spring Boot 3 (Java 21), Spring Security, Spring Data JPA, ModelMapper |
| Auth           | JWT (jjwt), role-based authorization via Spring Security |
| Database       | PostgreSQL 16, Flyway migrations |
| API docs       | springdoc-openapi (Swagger UI) |
| Testing        | JUnit 5, Mockito, MockMvc + H2 (in-memory) for integration tests |

> **Note on stack substitution:** the brief specifies ASP.NET Core for the backend. Per the brief's own
> allowance ("or equivalent technologies suitable for the project"), this submission uses **Spring Boot
> (Java)** instead, since that is the stack I am currently specializing in. The architecture, API design,
> and business rules follow the same requirements the brief lays out for the ASP.NET Core option.

## 3. Project Structure

```
asms/
├── backend/                 # Spring Boot REST API
│   ├── src/main/java/com/onnorokom/asms/
│   │   ├── config/          # Security, CORS, OpenAPI, ModelMapper config
│   │   ├── constant/        # APIRouteList - central route path constants
│   │   ├── controller/      # Thin REST controllers, delegate straight to service
│   │   ├── dto/              # Request/response DTOs (Lombok @Data)
│   │   ├── entity/           # JPA entities (+ entity/base/Auditable for timestamps)
│   │   ├── exception/         # Global handler + exception/domain custom exceptions
│   │   ├── helper/            # APIResponse<T> generic response envelope
│   │   ├── repository/        # Spring Data JPA repositories
│   │   ├── security/          # JWT filter, JwtService, principal
│   │   ├── service/           # Service interfaces
│   │   └── serviceImpl/       # Service implementations (business logic lives here)
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/    # Flyway SQL migrations (schema + seed data)
│   ├── src/test/java/...    # Unit + integration tests
│   └── pom.xml
├── frontend/                 # Next.js app
│   └── src/
│       ├── app/              # login, admin, teacher, student pages
│       ├── components/       # AppShell, RequireRole, StatusBadge
│       ├── context/          # AuthContext (JWT storage, login/logout)
│       ├── lib/               # Axios API client
│       └── types/             # Shared TS types matching backend DTOs
└── docker-compose.yml         # PostgreSQL for local development
```

Every controller endpoint returns a consistent envelope:
```json
{ "success": true, "code": 200, "message": "...", "data": { ... } }
```
Controllers are thin — they just delegate to the matching `Service` interface, which is implemented in `serviceImpl/` and returns `ResponseEntity<APIResponse<T>>` directly (matching the pattern requested for this codebase). Entities that need created/updated timestamps extend `entity/base/Auditable`.

## 4. Data Model

`users` (role: ADMIN/TEACHER/STUDENT, optional `class_id` for students) → `classes` → `subjects` →
`teacher_subject_assignments` (many-to-many between teachers and subjects) → `assignments` (belongs to a
subject/class/teacher, status DRAFT/PUBLISHED) → `submissions` (one per student per assignment, status
SUBMITTED/LATE/GRADED/RESUBMIT_REQUESTED, with marks + feedback once graded).

See `backend/src/main/resources/db/migration/V1__init_schema.sql` for the full schema with constraints
and indexes.

## 5. Key Business Rules (enforced server-side, covered by unit tests)

- A teacher can only create/manage assignments for subjects they are assigned to.
- A teacher can only view/grade submissions for their own assignments.
- A student only sees **published** assignments for **their own class**.
- A student can submit an assignment only once; further changes go through the "update answer" endpoint.
- A submission is automatically marked **LATE** if submitted after the deadline.
- A submission can no longer be edited by the student once it is **GRADED**, or once the deadline passes.
- Marks entered by a teacher cannot exceed the assignment's max marks.
- All of the above are enforced in the service layer (not just the UI) and independently by Spring
  Security role checks at the endpoint level.

## 6. Setup Instructions

### Prerequisites
- Java 21, Maven 3.9+
- Node.js 18+ and npm
- PostgreSQL 16 (or Docker, see below)

### 6.1 Database

The easiest way is Docker Compose (from the project root):

```bash
docker compose up -d
```

This starts PostgreSQL on `localhost:5432` with database `asms_db`, user `asms_user`, password
`asms_password` (matching the backend's defaults — see `backend/.env.example`).

Without Docker, create the database and user manually and adjust the environment variables to match.

**No manual table creation is needed** — Flyway runs automatically on startup and creates the schema
plus seed data (one class, two subjects, and the three demo accounts below).

### 6.2 Backend

```bash
cd backend
cp .env.example .env      # then edit values if needed
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. Swagger UI is available at
`http://localhost:8080/swagger-ui.html`.

> Spring Boot does not read `.env` files natively; either export the variables in `.env` into your shell
> before running (`export $(cat .env | xargs)` on macOS/Linux), or set them in your IDE's run
> configuration / your OS environment. Sensible defaults matching `docker-compose.yml` are already baked
> into `application.yml`, so `mvn spring-boot:run` works out of the box with the Docker database.

### 6.3 Frontend

```bash
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

The app starts on `http://localhost:3000` and expects the backend at `http://localhost:8080/api`
(configurable via `NEXT_PUBLIC_API_BASE_URL`).

### 6.4 Running Tests

```bash
cd backend
mvn test
```

Tests run against an in-memory H2 database (`src/test/resources/application-test.yml`) and do not
require PostgreSQL to be running.

## 7. Demo Credentials

Seeded automatically by the Flyway migration (`V2__seed_demo_data.sql`):

| Role    | Email              | Password      |
|---------|--------------------|---------------|
| Admin   | admin@asms.com     | Admin@123     |
| Teacher | teacher@asms.com   | Teacher@123   |
| Student | student@asms.com   | Student@123   |

The demo teacher is pre-assigned to Mathematics and Physics for "Class 10 - Section A", and the demo
student belongs to that same class, so you can log in as teacher, create/publish an assignment, then log
in as student to submit it, then back to teacher to grade it.

## 8. Assumptions

- A student belongs to exactly one class at a time; classes model both "school class" and "college
  course" use cases from the brief.
- A subject belongs to exactly one class (each class has its own subject list), matching how most
  school-level curricula are structured.
- "Assign teachers to subjects/classes" is modeled as a teacher-subject link (a subject already belongs
  to one class), rather than a separate teacher-class link.
- Admins are created directly in the database/seed data rather than through public self-registration,
  since the brief does not describe a signup flow — all accounts are provisioned by an admin (or the
  seed data) up front.
- "Change the submission status when necessary" (teacher responsibility) is implemented as a
  `RESUBMIT_REQUESTED` status a teacher can set in addition to grading.
- The audit-timestamp base class (`entity/base/Auditable`) tracks `createdAt`/`updatedAt` only. A
  fuller enterprise version of this pattern often also tracks organization/branch/insert-user/update-user
  for multi-tenant auditing — that's intentionally left out here since ASMS is single-school and has no
  authenticated "insert user" concept beyond the JWT principal already captured in business logic (e.g.
  which teacher owns an assignment).

## 9. Known Limitations

- No file/attachment upload — submissions are plain text answers, not file uploads.
- No email notifications for new assignments, grading, or approaching deadlines.
- No pagination on list endpoints; acceptable at the demo data scale but would need adding for
  production-scale data.
- Admin user management supports create/update/deactivate; a full password-reset flow is not
  implemented.
