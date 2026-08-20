# Database Design & Flyway Migrations Specification

## 1. Overview
The database engine is **MySQL 8.0+** using the `InnoDB` storage engine with `utf8mb4` character set and `utf8mb4_unicode_ci` collation. Schema evolution is managed deterministically via **Flyway** migrations located under `backend/src/main/resources/db/migration/`.

Database Name: `orphan_db`

---

## 2. Table Catalog & Schema Definition

### 1. `roles`
Stores role-based access levels (`ROLE_ADMIN`, `ROLE_STAFF`).

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `AUTO_INCREMENT, PRIMARY KEY` | Role ID |
| `name` | `VARCHAR(50)` | `NOT NULL, UNIQUE` | Role identifier |
| `description` | `VARCHAR(255)` | `NULL` | Role purpose description |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Creation timestamp |

### 2. `users`
System accounts for staff and administrators.

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `AUTO_INCREMENT, PRIMARY KEY` | User ID |
| `username` | `VARCHAR(50)` | `NOT NULL, UNIQUE` | Login username |
| `email` | `VARCHAR(100)` | `NOT NULL, UNIQUE` | User email address |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` | BCrypt password hash |
| `full_name` | `VARCHAR(100)` | `NOT NULL` | User full name |
| `phone` | `VARCHAR(20)` | `NULL` | Phone number |
| `role_id` | `INT` | `NOT NULL, FK -> roles(id)` | User role reference |
| `is_active` | `BOOLEAN` | `NOT NULL, DEFAULT TRUE` | Active account flag |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Timestamp created |
| `updated_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE` | Timestamp updated |

### 3. `children`
Core entity storing child information under institutional care.

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `AUTO_INCREMENT, PRIMARY KEY` | Internal ID |
| `child_code` | `VARCHAR(30)` | `NOT NULL, UNIQUE` | Unique code (e.g. OMS-2026-0001) |
| `first_name` | `VARCHAR(50)` | `NOT NULL` | First name |
| `middle_name` | `VARCHAR(50)` | `NULL` | Middle name |
| `last_name` | `VARCHAR(50)` | `NOT NULL` | Last name |
| `date_of_birth` | `DATE` | `NOT NULL` | Date of birth (used for age calculation) |
| `gender` | `VARCHAR(20)` | `NOT NULL` | Gender (`MALE`, `FEMALE`, `OTHER`) |
| `admission_date` | `DATE` | `NOT NULL` | Date of admission to facility |
| `status` | `VARCHAR(30)` | `NOT NULL, DEFAULT 'ACTIVE'` | `ACTIVE`, `ADOPTED`, `FOSTERED`, `TRANSFERRED`, `REUNITED`, `ARCHIVED` |
| `blood_group` | `VARCHAR(10)` | `NULL` | Blood group |
| `background_story` | `TEXT` | `NULL` | Background history / case summary |
| `emergency_contact_name` | `VARCHAR(100)` | `NULL` | Emergency contact name |
| `emergency_contact_phone`| `VARCHAR(20)` | `NULL` | Emergency contact phone |
| `is_deleted` | `BOOLEAN` | `NOT NULL, DEFAULT FALSE` | Soft delete flag |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Creation timestamp |
| `updated_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE` | Modification timestamp |

### 4. `guardians`
Guardians and caregivers associated with a child.

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `AUTO_INCREMENT, PRIMARY KEY` | Guardian ID |
| `child_id` | `BIGINT` | `NOT NULL, FK -> children(id)` | Child foreign key |
| `full_name` | `VARCHAR(100)` | `NOT NULL` | Guardian full name |
| `relationship` | `VARCHAR(50)` | `NOT NULL` | Relationship (e.g. Legal Guardian, Aunt, Foster) |
| `phone` | `VARCHAR(20)` | `NULL` | Phone number |
| `email` | `VARCHAR(100)` | `NULL` | Email |
| `identity_number`| `VARCHAR(50)` | `NULL` | National ID / Document number |
| `address` | `TEXT` | `NULL` | Residential address |
| `is_primary` | `BOOLEAN` | `NOT NULL, DEFAULT FALSE` | Primary contact flag |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Creation timestamp |
| `updated_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE` | Modification timestamp |

### 5. `education_records`
Academic progression tracking.

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `AUTO_INCREMENT, PRIMARY KEY` | Record ID |
| `child_id` | `BIGINT` | `NOT NULL, FK -> children(id)` | Child foreign key |
| `institution_name` | `VARCHAR(150)` | `NOT NULL` | School / Institution name |
| `grade_level` | `VARCHAR(50)` | `NOT NULL` | Grade / Standard |
| `academic_year` | `VARCHAR(20)` | `NOT NULL` | Academic year (e.g. 2025-2026) |
| `performance_summary`| `TEXT` | `NULL` | Academic performance remarks |
| `enrollment_status` | `VARCHAR(30)` | `NOT NULL, DEFAULT 'ENROLLED'` | `ENROLLED`, `COMPLETED`, `TRANSFERRED`, `DROPPED_OUT` |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Creation timestamp |
| `updated_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE` | Modification timestamp |

### 6. `health_records`
Medical checkups, vaccinations, and physical growth tracking.

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `AUTO_INCREMENT, PRIMARY KEY` | Record ID |
| `child_id` | `BIGINT` | `NOT NULL, FK -> children(id)` | Child foreign key |
| `checkup_date` | `DATE` | `NOT NULL` | Date of checkup |
| `height_cm` | `DECIMAL(5,2)` | `NULL` | Height in cm |
| `weight_kg` | `DECIMAL(5,2)` | `NULL` | Weight in kg |
| `allergies` | `TEXT` | `NULL` | Allergies list |
| `chronic_conditions` | `TEXT` | `NULL` | Chronic medical conditions |
| `vaccinations` | `TEXT` | `NULL` | Vaccination history |
| `doctor_notes` | `TEXT` | `NULL` | Physician remarks |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Creation timestamp |
| `updated_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE` | Modification timestamp |

### 7. `case_notes`
Confidential staff case and behavioural notes.

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `AUTO_INCREMENT, PRIMARY KEY` | Note ID |
| `child_id` | `BIGINT` | `NOT NULL, FK -> children(id)` | Child foreign key |
| `author_id` | `BIGINT` | `NOT NULL, FK -> users(id)` | Staff member author |
| `category` | `VARCHAR(50)` | `NOT NULL` | `BEHAVIORAL`, `MEDICAL`, `ACADEMIC`, `GENERAL`, `COUNSELLING` |
| `note_content` | `TEXT` | `NOT NULL` | Case note narrative |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Timestamp created |

### 8. `child_documents`
Document metadata for attached records (Birth Certificate, Court Orders).

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `AUTO_INCREMENT, PRIMARY KEY` | Document ID |
| `child_id` | `BIGINT` | `NOT NULL, FK -> children(id)` | Child foreign key |
| `document_type` | `VARCHAR(50)` | `NOT NULL` | `BIRTH_CERTIFICATE`, `MEDICAL_REPORT`, `COURT_ORDER`, `ID_PROOF`, `OTHER` |
| `document_name` | `VARCHAR(150)` | `NOT NULL` | Display name |
| `file_path` | `VARCHAR(255)` | `NOT NULL` | Storage file reference |
| `file_type` | `VARCHAR(50)` | `NULL` | MIME type |
| `file_size_bytes`| `BIGINT` | `NULL` | File size |
| `uploaded_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Upload timestamp |

### 9. `audit_logs`
Immutable security and event log.

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `AUTO_INCREMENT, PRIMARY KEY` | Log ID |
| `user_id` | `BIGINT` | `NULL, FK -> users(id)` | User who triggered the action |
| `username` | `VARCHAR(50)` | `NOT NULL` | Username snapshot |
| `action` | `VARCHAR(50)` | `NOT NULL` | Audit action enum |
| `resource_type` | `VARCHAR(50)` | `NULL` | Target entity type |
| `resource_id` | `VARCHAR(50)` | `NULL` | Target entity ID |
| `ip_address` | `VARCHAR(45)` | `NULL` | Client IP address |
| `details` | `TEXT` | `NULL` | Contextual event details |
| `timestamp` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Event timestamp |

---

## 3. Flyway Migration Strategy

| Migration | File | Description |
| :--- | :--- | :--- |
| **V1** | `V1__create_initial_schema.sql` | Creates all 9 tables with foreign keys, indexes, timestamps, and constraints |
| **V2** | `V2__seed_initial_roles.sql` | Seeds initial system roles (`ROLE_ADMIN`, `ROLE_STAFF`) |

---

## 4. Soft-Deletion & Compliance
Child records are preserved with `is_deleted = TRUE` and status `ARCHIVED` rather than physically dropped. Hibernate `@SQLRestriction("is_deleted = false")` guarantees that standard JPA queries automatically filter out archived records while preserving referential integrity for audit and historical reporting.
