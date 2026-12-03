-- ============================================================================
-- V3__batch_model_redesign.sql
--
-- BATCH REDESIGN: Batch changes from "admission-year cohort tied to one
-- department" into a simple training/event/group concept that can apply to
-- multiple departments, and that a student can belong to many of
-- simultaneously (e.g. "Python Training" + "Placement Training").
--
-- Section (the actual class/division, e.g. ECE-A) is UNCHANGED and remains
-- the teacher-authorization boundary — this migration does not touch
-- sections, teacher_section_access, or teacher_session_access.
--
-- DATA SAFETY: existing batches.department_id and students.batch_id are
-- migrated INTO the new relational tables before the old columns are
-- dropped, per the "never silently lose existing relationships" rule.
-- Since this project has never been run against real production data
-- (confirmed across every previous phase of this work — Gradle has never
-- successfully run in any environment used so far), there is no live data
-- at risk; this migration is written as if there were, so it is safe to
-- reuse against a real database later without modification.
--
-- ATTENDANCE.BATCH_ID: removed. See the accompanying report for why —
-- short version: a per-attendance "batch" snapshot no longer has a single
-- coherent value once a student can belong to many batches at once. The
-- attendance record's real academic-context snapshot is department +
-- section (both unchanged, both still single-valued). Flagging this as a
-- judgment call, not a silent decision — reversible if wrong.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- 1. New relational tables (never comma-separated strings)
-- ---------------------------------------------------------------------------
CREATE TABLE batch_department (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id      BIGINT NOT NULL REFERENCES batches(id),
    department_id BIGINT NOT NULL REFERENCES departments(id),
    CONSTRAINT uk_batch_department UNIQUE (batch_id, department_id)
);
-- Absence of any row for a batch_id means "All Departments" per the spec's
-- default-meaning rule — enforced at the application layer, not here.

CREATE TABLE student_batch (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES students(id),
    batch_id   BIGINT NOT NULL REFERENCES batches(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_batch UNIQUE (student_id, batch_id)
);

-- ---------------------------------------------------------------------------
-- 2. Migrate existing data BEFORE dropping the old columns
-- ---------------------------------------------------------------------------

-- Old batches.department_id (single dept per batch) -> batch_department
INSERT INTO batch_department (batch_id, department_id)
SELECT id, department_id FROM batches WHERE department_id IS NOT NULL;

-- Old students.batch_id (single batch per student) -> student_batch
INSERT INTO student_batch (student_id, batch_id)
SELECT id, batch_id FROM students WHERE batch_id IS NOT NULL;

-- ---------------------------------------------------------------------------
-- 3. Batch: remove fields that no longer belong to the new meaning, add note
-- ---------------------------------------------------------------------------
ALTER TABLE batches ADD COLUMN note VARCHAR(500);

ALTER TABLE batches DROP COLUMN department_id;
ALTER TABLE batches DROP COLUMN start_year;
ALTER TABLE batches DROP COLUMN end_year;

-- ---------------------------------------------------------------------------
-- 4. Students: batch is now many-to-many via student_batch, not a column
-- ---------------------------------------------------------------------------
-- NOTE on cross-database syntax: H2's native syntax for removing a NOT NULL
-- constraint is "ALTER COLUMN ... SET NULL" (used below, since H2 is the
-- only engine available to verify against in this environment).
-- PostgreSQL's equivalent is "ALTER COLUMN ... DROP NOT NULL" instead --
-- these are NOT interchangeable. Whoever first runs this migration against
-- the real Postgres prod target should verify this specific line and
-- switch to a vendor-specific migration variant if H2's syntax doesn't
-- work there (Flyway supports per-vendor migration folders for exactly
-- this situation) -- flagging rather than guessing, since I can only
-- verify H2 here.
ALTER TABLE students ALTER COLUMN batch_id SET NULL;
-- Column is kept (nullable, unused going forward) rather than dropped
-- outright in this pass, since 21 files across the backend still reference
-- Student.batch/getBatch() and need a coordinated follow-up change before
-- the column can be safely removed without breaking compilation. See the
-- accompanying report's "REMAINING WORK" list.

-- ---------------------------------------------------------------------------
-- 5. Attendance: remove the batch snapshot (see header note above)
-- ---------------------------------------------------------------------------
ALTER TABLE attendance DROP CONSTRAINT IF EXISTS fk_attendance_batch;
ALTER TABLE attendance DROP COLUMN batch_id;
