-- ============================================================================
-- V1__baseline.sql
--
-- This is NOT a new schema. It is a faithful reproduction of what
-- spring.jpa.hibernate.ddl-auto=update has already been creating from the
-- current JPA entities (jjcet.attendance.entity.*), captured by reading
-- every @Table/@Column/@JoinColumn/@UniqueConstraint annotation directly.
--
-- Purpose: give Flyway a known-good starting point. On an existing dev
-- database (tables already created by Hibernate), Flyway's
-- baseline-on-migrate will mark this version as already applied without
-- re-running it. On a brand-new database, running this script produces
-- the exact same schema Hibernate would have created.
--
-- ddl-auto is switched to `validate` from this point on (see
-- application.properties) — Hibernate will only check the schema matches
-- the entities, never modify it. All future changes go through numbered
-- Flyway migrations (V2, V3, ...).
-- ============================================================================

CREATE TABLE departments (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_name   VARCHAR(50) NOT NULL UNIQUE,
    department_code   VARCHAR(10),
    active            BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE batches (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_name     VARCHAR(50) NOT NULL UNIQUE,
    department_id  BIGINT REFERENCES departments(id),
    start_year     INT,
    end_year       INT,
    active         BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE sections (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    section_name  VARCHAR(255) NOT NULL,
    department_id BIGINT NOT NULL REFERENCES departments(id),
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP NOT NULL,
    updated_at    TIMESTAMP NOT NULL,
    CONSTRAINT uk_section_name_dept UNIQUE (section_name, department_id)
);

CREATE TABLE users (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name             VARCHAR(255) NOT NULL,
    user_id               VARCHAR(100) NOT NULL UNIQUE,
    password              VARCHAR(255) NOT NULL,
    role                  VARCHAR(20) NOT NULL,          -- ADMIN, TEACHER (Java enum jjcet.attendance.entity.Role)
    email                 VARCHAR(100),
    active                BOOLEAN NOT NULL DEFAULT TRUE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    lockout_time          TIMESTAMP,
    created_at            TIMESTAMP NOT NULL,
    updated_at            TIMESTAMP NOT NULL
);
CREATE INDEX idx_user_id ON users(user_id);

CREATE TABLE teachers (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT NOT NULL UNIQUE REFERENCES users(id),
    employee_id  VARCHAR(50) NOT NULL UNIQUE,
    department_id BIGINT REFERENCES departments(id),
    full_name    VARCHAR(100),
    email        VARCHAR(100),
    access_type  VARCHAR(50),
    designation  VARCHAR(100),
    active       BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_teacher_employee ON teachers(employee_id);

CREATE TABLE students (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name           VARCHAR(255) NOT NULL,
    hosteller              BOOLEAN NOT NULL DEFAULT FALSE,
    register_number        VARCHAR(50) NOT NULL UNIQUE,
    gender                 VARCHAR(10),
    department_id          BIGINT NOT NULL REFERENCES departments(id),
    academic_year          INT NOT NULL,
    batch_id               BIGINT NOT NULL REFERENCES batches(id),
    section_id             BIGINT REFERENCES sections(id),
    evening_class_enabled  BOOLEAN NOT NULL DEFAULT FALSE,
    active                 BOOLEAN NOT NULL DEFAULT TRUE,
    created_at             TIMESTAMP NOT NULL,
    updated_at             TIMESTAMP NOT NULL,
    CONSTRAINT uk_student_register UNIQUE (register_number)
);
CREATE INDEX idx_register_number ON students(register_number);
CREATE INDEX idx_student_dept ON students(department_id);
CREATE INDEX idx_student_batch ON students(batch_id);

CREATE TABLE attendance (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    attendance_date  DATE NOT NULL,
    session          VARCHAR(20) NOT NULL,     -- Java enum jjcet.attendance.entity.Session: FN, AN, EN
    status           VARCHAR(20) NOT NULL,     -- Java enum jjcet.attendance.entity.Status: P, A, OD
    student_id       BIGINT NOT NULL REFERENCES students(id),
    teacher_id       BIGINT NOT NULL REFERENCES teachers(id),
    department_id    BIGINT REFERENCES departments(id),   -- write-once snapshot in practice (see AttendanceService)
    batch_id         BIGINT REFERENCES batches(id),        -- write-once snapshot in practice (see AttendanceService)
    created_date     DATE NOT NULL,
    CONSTRAINT uk_attendance_student_date_session UNIQUE (student_id, attendance_date, session),
    CONSTRAINT chk_session_status CHECK (session IN ('FN','AN','EN') AND status IN ('P','A','OD'))
);
CREATE INDEX idx_student_date ON attendance(student_id, attendance_date);
CREATE INDEX idx_teacher ON attendance(teacher_id);
CREATE INDEX idx_attendance_date ON attendance(attendance_date);
CREATE INDEX idx_attendance_session ON attendance(session);

CREATE TABLE attendance_unlocks (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    date          DATE NOT NULL,
    session       VARCHAR(20) NOT NULL,
    unlocked      BOOLEAN NOT NULL DEFAULT TRUE,
    updated_by    VARCHAR(100),
    updated_time  TIMESTAMP,
    reason        VARCHAR(500),
    teacher_id    BIGINT,
    expiry_time   TIMESTAMP,
    CONSTRAINT uk_attendance_unlock_date_session UNIQUE (date, session)
);

CREATE TABLE attendance_sessions (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id   VARCHAR(255) NOT NULL UNIQUE,
    subject_id   BIGINT,
    teacher_id   BIGINT NOT NULL,
    start_time   TIMESTAMP NOT NULL,
    end_time     TIMESTAMP,
    status       VARCHAR(20) NOT NULL,   -- ACTIVE, COMPLETED, CANCELLED
    session_name VARCHAR(20),            -- FN, AN, EN
    is_active    BOOLEAN
);
CREATE INDEX idx_session_status ON attendance_sessions(status);
CREATE INDEX idx_session_teacher ON attendance_sessions(teacher_id);

CREATE TABLE audit_logs (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_email   VARCHAR(150) NOT NULL,
    user_id      VARCHAR(100),
    action       VARCHAR(200) NOT NULL,
    timestamp    TIMESTAMP NOT NULL,
    ip_address   VARCHAR(45),
    role         VARCHAR(50),
    entity_name  VARCHAR(200),
    device_type  VARCHAR(20)
);

CREATE TABLE csv_imports (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_hash          VARCHAR(64) NOT NULL,
    imported_by        VARCHAR(100) NOT NULL,
    status             VARCHAR(20) NOT NULL,
    total_rows         INT NOT NULL DEFAULT 0,
    new_students       INT NOT NULL DEFAULT 0,
    updated_students   INT NOT NULL DEFAULT 0,
    unchanged_students INT NOT NULL DEFAULT 0,
    new_departments    INT NOT NULL DEFAULT 0,
    new_batches        INT NOT NULL DEFAULT 0,
    error_rows         INT NOT NULL DEFAULT 0,
    created_at         TIMESTAMP NOT NULL,
    completed_at       TIMESTAMP
);
