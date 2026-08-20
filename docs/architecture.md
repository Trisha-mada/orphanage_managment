# Orphan Management System — System Architecture & Specification

## 1. Executive Summary & Objective

The **Orphan Management System (OMS)** is a modern, enterprise-grade, secure, and production-ready web application designed for child care institutions and orphanages. The primary goal is to securely manage sensitive records of children under institutional care, streamline caregiver and guardian tracking, record education and health progress, maintain strict audit logs, and enforce granular role-based access control (RBAC).

This document serves as the foundational architectural blueprint for the system, constructed from scratch using a modern decoupled architecture: **Spring Boot 3.x (Java 21)** RESTful backend, **React + TypeScript + Vite** frontend, and **MySQL 8** with **Flyway** database migrations.

---

## 2. System Architecture Overview

The system follows a decoupled, multi-tiered architecture adhering to clean architecture and domain-driven design principles.

```mermaid
graph TD
    subgraph Client Layer
        A[React + TypeScript + Vite SPA]
        A -->|HTTPS / JSON REST API| B[Axios HTTP Client]
    end

    subgraph Security & API Gateway Layer
        B --> C[Spring Security 6 Filter Chain]
        C --> D[JWT Authentication Filter]
        C --> E[CORS & Rate Limiting Filter]
    end

    subgraph Application & Business Layer
        D --> F[REST Controllers]
        F --> G[Global Exception Handler @ControllerAdvice]
        F --> H[Service Layer & Business Logic]
        H --> I[Audit Event Publisher / AOP Logger]
        H --> J[DTO Mappers / MapStruct]
    end

    subgraph Persistence & Data Layer
        H --> K[Spring Data JPA Repositories]
        K --> L[Hibernate ORM / Connection Pool HikariCP]
        L --> M[(MySQL 8 Database)]
        N[Flyway Migration Engine] --> M
    end
```

### Key Architectural Tenets
1. **Separation of Concerns:** Business logic resides strictly within the Service layer. Controllers handle only request routing, validation trigger, and DTO transformation.
2. **DTO Encapsulation:** JPA Entities are never directly exposed to the API consumer. Request and Response DTOs isolate internal database schema from external API contracts.
3. **Defense in Depth (Security):**
   - Stateless JWT tokens with configured expirations.
   - Passwords hashed using **BCrypt** (strength factor 12).
   - Role-Based Access Control (`ROLE_ADMIN`, `ROLE_STAFF`) enforced at both endpoint and method (`@PreAuthorize`) levels.
   - Comprehensive sanitization and server-side validation using Jakarta Bean Validation (`@Valid`, `@NotNull`, `@Size`, etc.).
   - Explicit CORS policy restricting origins, methods, and headers.
4. **Data Privacy & Soft Deletion:**
   - Children records and critical audit trails are never hard-deleted by default. A soft-delete/archival mechanism (`is_deleted`, `status = ARCHIVED`) ensures historical integrity and compliance.
   - Sensitive details (e.g. medical specifics, personal history) are scoped strictly to authorized roles.
5. **Traceability & Audit Logging:**
   - Every state-modifying action (Create, Update, Archive, Status Change, Authentication Attempt) generates an immutable entry in the `audit_logs` table.

---

## 3. Technology Stack & Environment

| Component | Technology | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Java | 21 LTS | High-performance, modern LTS Java runtime |
| **Framework** | Spring Boot | 3.3.x / 3.4.x | Modern enterprise framework with embedded Tomcat |
| **Security** | Spring Security + jjwt | 6.x / 0.12.x | Stateless JWT authentication, RBAC, method security |
| **Persistence** | Spring Data JPA (Hibernate) | 6.x | Normalized relational mapping, query generation |
| **Database** | MySQL Server / H2 (Local) | 8.0+ / 2.x | Relational storage (MySQL for dev/prod, H2 for zero-config local) |
| **Migrations** | Flyway | 10.x | Deterministic, version-controlled database schema evolution |
| **Validation** | Jakarta Bean Validation | Hibernate Validator | Declarative API payload validation |
| **Utilities** | Project Lombok | Latest | Boilerplate reduction for DTOs and models |
| **Frontend Framework** | React | 18+ / 19 | Declarative component-based UI |
| **Language (Frontend)**| TypeScript | 5.x | Static typing, interface contracts matching backend DTOs |
| **Build Tool (UI)** | Vite | 6.x | Lightning-fast HMR and optimized production bundles |
| **Routing** | React Router | v6 / v7 | Client-side routing with protected route guards |
| **HTTP Client** | Axios | 1.x | Configured interceptors for JWT token injection and 401 handling |
| **Styling** | Modern CSS / Vanilla CSS | - | Responsive, clean, accessible UI |
| **Testing** | JUnit 5, Mockito, Spring Boot Test | - | Automated unit, integration, and repository testing |

---

## 4. Directory & Project Structure

```text
D:\orphan-management-system\
│
├── backend\                               # Spring Boot 3 + Java 21 Application
│   ├── mvnw                               # Maven wrapper script (Unix)
│   ├── mvnw.cmd                           # Maven wrapper script (Windows)
│   ├── run-local.ps1                      # 1-Click Localhost Runner (PowerShell)
│   ├── run-local.cmd                      # 1-Click Localhost Runner (CMD)
│   ├── .mvn\
│   │   └── wrapper\
│   │       ├── maven-wrapper.jar
│   │       └── maven-wrapper.properties
│   ├── pom.xml                            # Backend dependencies & build plugins
│   ├── src\
│   │   ├── main\
│   │   │   ├── java\
│   │   │   │   └── com\
│   │   │   │       └── orphanmanagement\
│   │   │   │           ├── OrphanManagementApplication.java
│   │   │   │           ├── config\        # SecurityConfig, CorsConfig
│   │   │   │           ├── controller\    # HealthController, etc.
│   │   │   │           ├── dto\           # Request & Response DTO records/classes
│   │   │   │           ├── entity\        # JPA Entities (User, Role, Child, Guardian, etc.)
│   │   │   │           ├── exception\     # ResourceNotFoundException, GlobalExceptionHandler
│   │   │   │           ├── repository\    # Spring Data JPA interfaces
│   │   │   │           └── service\       # Service interfaces and implementations
│   │   │   └── resources\
│   │   │       ├── application.yml        # Main config with environment variable bindings
│   │   │       ├── application-dev.yml    # MySQL localhost development config
│   │   │       ├── application-local.yml  # Zero-dependency H2 localhost config
│   │   │       └── db\
│   │   │           └── migration\         # Flyway SQL migrations
│   │   │               ├── V1__create_initial_schema.sql
│   │   │               └── V2__seed_initial_roles.sql
│   │   └── test\                          # Unit & integration tests
│   │       └── java\com\orphanmanagement\
│   │           ├── OrphanManagementApplicationTests.java
│   │           └── repository\
│
├── docs\                                  # Project Documentation
│   ├── architecture.md
│   └── database.md
│
├── .env.example                           # Localhost environment configuration template
├── .gitignore                             # Git ignore rules
└── README.md                              # Project overview & quickstart
```

---

## 5. Normalized Database Design

The database schema is fully normalized (3NF) to maintain data consistency, prevent anomalies, and ensure scalability.

```mermaid
erDiagram
    USERS ||--o{ AUDIT_LOGS : "triggers"
    USERS }|--|| ROLES : "has"
    CHILDREN ||--o{ GUARDIANS : "has"
    CHILDREN ||--o{ EDUCATION_RECORDS : "tracks"
    CHILDREN ||--o{ HEALTH_RECORDS : "records"
    CHILDREN ||--o{ CHILD_DOCUMENTS : "stores"
    CHILDREN ||--o{ CASE_NOTES : "contains"
    USERS ||--o{ CASE_NOTES : "authors"

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar full_name
        varchar phone
        varchar role
        boolean is_active
        datetime created_at
        datetime updated_at
    }

    ROLES {
        int id PK
        varchar name UK
        varchar description
    }

    CHILDREN {
        bigint id PK
        varchar child_code UK
        varchar first_name
        varchar middle_name
        varchar last_name
        date date_of_birth
        varchar gender
        date admission_date
        varchar status
        varchar blood_group
        text background_story
        varchar emergency_contact_name
        varchar emergency_contact_phone
        boolean is_deleted
        datetime created_at
        datetime updated_at
    }

    GUARDIANS {
        bigint id PK
        bigint child_id FK
        varchar full_name
        varchar relationship
        varchar phone
        varchar email
        varchar identity_number
        text address
        boolean is_primary
        datetime created_at
        datetime updated_at
    }

    EDUCATION_RECORDS {
        bigint id PK
        bigint child_id FK
        varchar institution_name
        varchar grade_level
        varchar academic_year
        varchar performance_summary
        varchar enrollment_status
        datetime created_at
        datetime updated_at
    }

    HEALTH_RECORDS {
        bigint id PK
        bigint child_id FK
        date checkup_date
        decimal height_cm
        decimal weight_kg
        text allergies
        text chronic_conditions
        text vaccinations
        text doctor_notes
        datetime created_at
        datetime updated_at
    }

    CHILD_DOCUMENTS {
        bigint id PK
        bigint child_id FK
        varchar document_type
        varchar document_name
        varchar file_path
        varchar file_type
        bigint file_size_bytes
        datetime uploaded_at
    }

    CASE_NOTES {
        bigint id PK
        bigint child_id FK
        bigint author_id FK
        varchar category
        text note_content
        datetime created_at
    }

    AUDIT_LOGS {
        bigint id PK
        bigint user_id FK
        varchar username
        varchar action
        varchar resource_type
        varchar resource_id
        varchar ip_address
        text details
        datetime timestamp
    }
```

### Entity Details

1. **`users` Table:**
   - Stores system accounts for staff and administrators.
   - Enforces unique username and email constraints.
   - Uses `password_hash` with BCrypt.
   - Supports active/inactive account status.

2. **`children` Table:**
   - Core entity. Unique `child_code` (e.g., `OMS-2026-0001`) for public/reporting identification.
   - Stores standard demographic data (`first_name`, `middle_name`, `last_name`, `date_of_birth`, `gender`, `blood_group`).
   - Uses `date_of_birth` (Age is derived dynamically).
   - `status` enum: `ACTIVE`, `ADOPTED`, `FOSTERED`, `TRANSFERRED`, `REUNITED`, `ARCHIVED`.
   - `is_deleted` soft-deletion flag with audit history preservation.

3. **`guardians` Table:**
   - Records biological, legal, or temporary foster guardians linked to a child.
   - Captures contact, address, and verification details.

4. **`education_records` Table:**
   - Academic tracking (institution, grade/standard, year, status, attendance/progress remarks).

5. **`health_records` Table:**
   - General health, growth metrics (height, weight, BMI calculation), allergies, vaccination history, and medical checkups.

6. **`child_documents` Table:**
   - Metadata for official files (Birth Certificate, Court Orders, Medical Reports, ID Proofs).

7. **`case_notes` Table:**
   - Behavioral, counselling, and administrative notes recorded by staff with author attribution.

8. **`audit_logs` Table:**
   - Immutable security log capturing user, timestamp, IP, action (`LOGIN`, `CHILD_CREATED`, `CHILD_UPDATED`, `CHILD_ARCHIVED`, `USER_UPDATED`), and non-sensitive payload metadata.

---

## 6. REST API Architecture

All endpoints follow RESTful conventions under the `/api/v1` namespace. Standard JSON request/response payloads with unified error structures.

### Standard Response Envelope & Error Format

**Success Response (Paginated):**
```json
{
  "success": true,
  "data": [ ... ],
  "pagination": {
    "page": 0,
    "size": 10,
    "totalElements": 48,
    "totalPages": 5,
    "last": false
  },
  "timestamp": "2026-08-17T19:55:00Z"
}
```

**Standard Error Response:**
```json
{
  "success": false,
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "Validation failed on input fields",
  "validationErrors": {
    "firstName": "First name is required",
    "dateOfBirth": "Date of birth must be a past date"
  },
  "path": "/api/v1/children",
  "timestamp": "2026-08-17T19:55:00Z"
}
```

### Core API Endpoints

#### Authentication & Profile (`/api/v1/auth`)
- `POST /api/v1/auth/login` — Authenticate user, return JWT + User summary.
- `POST /api/v1/auth/register` — Register initial admin or staff (Admin only).
- `GET /api/v1/auth/me` — Get current logged-in user profile & permissions.
- `POST /api/v1/auth/logout` — Client-side token invalidation / audit logging.

#### User Management (`/api/v1/users`) — *ADMIN Only*
- `GET /api/v1/users` — List users (paginated, searchable).
- `POST /api/v1/users` — Create staff user account.
- `GET /api/v1/users/{id}` — Get user details.
- `PUT /api/v1/users/{id}` — Update user details / role.
- `PATCH /api/v1/users/{id}/status` — Activate / Deactivate user account.
- `POST /api/v1/users/{id}/reset-password` — Admin password reset.

#### Child Management (`/api/v1/children`) — *ADMIN & STAFF*
- `GET /api/v1/children` — Search and filter children (params: `query`, `gender`, `status`, `page`, `size`, `sort`).
- `POST /api/v1/children` — Register new child record (`@Valid ChildCreateRequest`).
- `GET /api/v1/children/{id}` — Get full child profile.
- `PUT /api/v1/children/{id}` — Update child profile.
- `DELETE /api/v1/children/{id}` — Soft delete / archive child record (*ADMIN Only*).
- `PATCH /api/v1/children/{id}/status` — Update status (e.g. Active -> Reunited/Adopted).

#### Child Sub-Modules (`/api/v1/children/{childId}/...`)
- `GET / POST / PUT /api/v1/children/{childId}/guardians` — Manage guardians.
- `GET / POST / PUT /api/v1/children/{childId}/education` — Manage education history.
- `GET / POST / PUT /api/v1/children/{childId}/health` — Manage medical checkups & health.
- `GET / POST /api/v1/children/{childId}/notes` — Add & view case notes.
- `GET / POST / DELETE /api/v1/children/{childId}/documents` — Document metadata & upload.

#### Dashboard & Analytics (`/api/v1/dashboard`)
- `GET /api/v1/dashboard/stats` — High-level statistics (total children, active admissions this month, gender distribution, status distribution).
- `GET /api/v1/dashboard/recent-admissions` — Recent non-sensitive admission summaries.

#### Audit Logs (`/api/v1/audit-logs`) — *ADMIN Only*
- `GET /api/v1/audit-logs` — Paginated audit log search (filter by user, action, date range).

---

## 7. Frontend Architecture (React + TypeScript + Vite)

### Architecture Principles
- **Clean Component Hierarchy:** Separation of Presentational components (Buttons, Inputs, Cards, Tables) and Container / Page components.
- **State Management:** React Context (`AuthContext`, `NotificationContext`) for application-wide authentication and alert states; local component state for forms and modals.
- **Axios HTTP Layer:**
  - Request Interceptor: Automatically attaches Bearer JWT token from storage.
  - Response Interceptor: Catches `401 Unauthorized` / `403 Forbidden`, invalidates session, redirects to `/login` with friendly toast notification.
- **Route Protection:**
  - `ProtectedRoute`: Verifies user authentication.
  - `RoleGuard`: Restricts Admin-only routes (e.g. `/users`, `/audit-logs`) from Staff users with automatic redirection.
- **Resilience & UX:** Every view implements explicit `LoadingSpinner`, `ErrorMessage` (with retry), and `EmptyState` views.

---

## 8. Security & Privacy Architecture

1. **Authentication:**
   - JSON Web Token (HMAC-SHA256 / HS384 / HS512) containing subject (username), user ID, and role claims.
   - Configurable token expiration (default: 24 hours in dev, configurable via `JWT_EXPIRATION_MS`).
2. **Password Security:**
   - Strong BCrypt password encoding with random salt per password.
3. **Role-Based Authorization:**
   - Method security enabled with `@EnableMethodSecurity`.
   - Admin routes guarded with `@PreAuthorize("hasRole('ADMIN')")`.
   - Staff routes guarded with `@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")`.
4. **CORS Policy:**
   - Whitelist specific frontend origin (e.g. `http://localhost:5173`, `http://localhost:3000`).
   - Disallow wildcard `*` with credentials enabled.
5. **Secrets Management:**
   - Zero hardcoded passwords, tokens, or connection strings in codebase.
   - Loaded via system environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`).
   - `.env.example` provided for developer onboarding.

---

## 9. Phased Implementation Roadmap

```mermaid
gantt
    title Orphan Management System Implementation Roadmap
    dateFormat  YYYY-MM-DD
    section Phase 1-3: Core Setup
    Tool & Environment Verification       :done, 2026-08-17, 1d
    Architecture Design & Planning        :done, 2026-08-17, 1d
    Maven / Spring Boot Backend Skeleton  :active, 2026-08-18, 1d
    Flyway Migrations & MySQL Setup       :2026-08-18, 1d
    section Phase 4-5: Backend Services
    JWT Authentication & RBAC             :2026-08-19, 1d
    Child & Sub-module Management CRUD    :2026-08-19, 2d
    Search, Filter & Dashboard APIs       :2026-08-20, 1d
    Audit Logging & Global Exceptions     :2026-08-21, 1d
    section Phase 6-8: Frontend UI
    Vite + React + TS Skeleton & Design   :2026-08-21, 1d
    Auth Flow & Protected Routing         :2026-08-22, 1d
    Child Management & Detail Views       :2026-08-22, 2d
    Dashboard, Search & Reports UI        :2026-08-23, 1d
    User Management & Audit UI            :2026-08-24, 1d
    section Phase 9-12: Quality & Deployment
    Automated Testing (Unit/Integration)  :2026-08-24, 1d
    Security Review & Edge Case Handling  :2026-08-25, 1d
    Docker & Docker Compose Packaging     :2026-08-25, 1d
    Documentation & Verification Gate     :2026-08-26, 1d
```

---

## 10. Verification & Quality Gate Checklist

Before declaring any milestone complete, the following gates must be met:
- [x] Backend compiles cleanly with zero compilation warnings/errors (`mvn clean compile` or `./mvnw clean compile`).
- [x] Automated tests pass (`mvn test` or `./mvnw test`).
- [x] Database migrations execute cleanly on schema.
- [x] Localhost startup scripts run and serve health check endpoints.
- [x] No secrets committed to source control.

