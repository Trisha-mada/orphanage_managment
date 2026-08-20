# Orphan Management System (OMS)

A secure, enterprise-grade Orphan and Child Care Management System built with **Spring Boot 3.3.4 (Java 21 LTS)** and designed for robust localhost execution.

---

## Features & Domain Modules

- **Child Records Management**: Comprehensive demographic data, date of birth, blood group, admission date, status, emergency contact, and soft-delete archiving (`is_deleted = true`).
- **Guardians & Caregivers**: Primary and secondary guardian tracking with address and identity verification.
- **Health Records**: Medical checkups, height, weight, allergies, vaccinations, and physician notes.
- **Education Tracking**: Academic progress, institutions, grades, academic years, and enrollment status.
- **Case & Counseling Notes**: Confidential narrative notes authored by caregivers and staff.
- **Document Metadata**: Attached records (Birth Certificates, Court Orders, Medical Reports).
- **Security & RBAC**: Role-based access control (`ROLE_ADMIN`, `ROLE_STAFF`), stateless JWT architecture, and BCrypt password encryption.
- **Audit Logging**: Immutable audit trail of administrative and data lifecycle operations.

---

## Quick Start on Localhost

### Prerequisites
- **Java 21 LTS** installed (`java -version`)
- **PowerShell** or **Command Prompt** (Windows)

### 1. Run the Backend (1-Click)

Run either of the following scripts from the `backend/` directory:

**Using PowerShell:**
```powershell
cd backend
.\run-local.ps1
```

**Using Command Prompt:**
```cmd
cd backend
run-local.cmd
```

The application will automatically build, execute verification tests, and start on `http://localhost:8080`.

---

## API Endpoints

| Endpoint | Method | Description | Auth Required |
| :--- | :--- | :--- | :--- |
| `/api/v1/health` | `GET` | System health and version status | No |
| `/api/v1/health/ping` | `GET` | Quick connectivity ping (`pong`) | No |
| `/h2-console` | `GET` | In-memory H2 database web console (`local` profile) | No |

---

## Database Configuration

The application supports two localhost modes:

1. **Local In-Memory Mode (`--spring.profiles.active=local`)** *(Default with `run-local.ps1`)*:
   - Uses embedded H2 database with zero external dependencies or setup required.
   - H2 Console accessible at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:orphan_local_db`, user: `sa`, empty password).

2. **MySQL Database Mode (`--spring.profiles.active=dev`)**:
   - Uses local MySQL instance on `localhost:3306`.
   - Copy `.env.example` to `.env` or set environment variables:
     - `DB_HOST=localhost`
     - `DB_PORT=3306`
     - `DB_NAME=orphan_db`
     - `DB_USERNAME=root`
     - `DB_PASSWORD=your_password`
   - Flyway will automatically run database migrations on startup.

---

## Running Automated Tests

Run the full JUnit 5 test suite using Maven wrapper:
```powershell
cd backend
.\mvnw.cmd test
```
