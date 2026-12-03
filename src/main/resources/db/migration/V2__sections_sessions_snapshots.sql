-- ============================================================================
-- V2__sections_sessions_snapshots.sql
--
-- Implements, per the confirmed architecture decisions:
--   - Department.short_name
--   - Section is the class-division concept teachers are scoped to
--     (teacher_section_access) — Batch (admission cohort) is left as-is.
--     A teacher's assigned sections may belong to ANY department; a
--     teacher's own department is NOT a security boundary.
--   - Session: Java enum -> real, admin-configurable table; EN renamed to EV
--     with existing attendance/attendance_unlocks/attendance_sessions data
--     migrated safely (no history lost)
--   - Attendance: adds section_id_snapshot (new dimension) and version
--     (optimistic locking). department_id/batch_id are NOT touched — they
--     were already write-once in AttendanceService, i.e. already functioning
--     as snapshots; renaming them would be a needless risk against live data.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- 1. Department short_name
-- ---------------------------------------------------------------------------
ALTER TABLE departments ADD COLUMN short_name VARCHAR(20);

-- Backfill from department_code where present, else leave NULL for Admin to
-- fill in from the Departments screen (matches how department_code itself
-- was introduced as nullable-then-backfilled per the existing entity comment).
UPDATE departments SET short_name = department_code WHERE short_name IS NULL;

-- ---------------------------------------------------------------------------
-- 2. Teacher scope by Section (not Batch) — one teacher, many sections
-- ---------------------------------------------------------------------------
CREATE TABLE teacher_section_access (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL REFERENCES teachers(id),
    section_id BIGINT NOT NULL REFERENCES sections(id),
    CONSTRAINT uk_teacher_section UNIQUE (teacher_id, section_id)
);

-- Backfill: give every existing teacher access to every existing section in
-- their currently-assigned department, so nobody silently loses access the
-- moment this migration runs. Admin can narrow this down afterwards from the
-- new Teacher scope screen.
INSERT INTO teacher_section_access (teacher_id, section_id)
SELECT t.id, s.id
FROM teachers t
JOIN sections s ON s.department_id = t.department_id
WHERE t.department_id IS NOT NULL;

CREATE TABLE teacher_session_access (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL REFERENCES teachers(id),
    session_code VARCHAR(10) NOT NULL,
    CONSTRAINT uk_teacher_session UNIQUE (teacher_id, session_code)
);

-- Backfill: every existing teacher keeps access to all three sessions
-- (matches current behavior, where no session restriction exists at all).
INSERT INTO teacher_session_access (teacher_id, session_code)
SELECT t.id, code FROM teachers t, (
    SELECT 'FN' AS code UNION ALL SELECT 'AN' UNION ALL SELECT 'EN'
) codes;

-- ---------------------------------------------------------------------------
-- 3. Sessions: enum -> table, with EN -> EV rename
-- ---------------------------------------------------------------------------
CREATE TABLE sessions (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_code VARCHAR(10) NOT NULL UNIQUE,
    label        VARCHAR(50) NOT NULL,
    start_time   TIME NOT NULL,
    end_time     TIME NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSED'))
);

INSERT INTO sessions (session_code, label, start_time, end_time) VALUES
    ('FN', 'Forenoon',  '09:00:00', '12:30:00'),
    ('AN', 'Afternoon', '13:30:00', '16:30:00'),
    ('EV', 'Evening',   '17:00:00', '19:00:00');

-- Rename EN -> EV everywhere it's stored as data. Order matters: drop the
-- old CHECK constraint on attendance before updating its rows, since 'EV'
-- isn't in the old allowed list yet.
ALTER TABLE attendance DROP CONSTRAINT chk_session_status;

UPDATE attendance           SET session      = 'EV' WHERE session      = 'EN';
UPDATE attendance_unlocks   SET session      = 'EV' WHERE session      = 'EN';
UPDATE attendance_sessions  SET session_name = 'EV' WHERE session_name = 'EN';
UPDATE teacher_session_access SET session_code = 'EV' WHERE session_code = 'EN';

ALTER TABLE attendance ADD CONSTRAINT chk_session_status
    CHECK (session IN ('FN','AN','EV') AND status IN ('P','A','OD'));

-- ---------------------------------------------------------------------------
-- 4. Attendance: section snapshot + optimistic-locking version
-- ---------------------------------------------------------------------------
ALTER TABLE attendance ADD COLUMN section_id_snapshot BIGINT REFERENCES sections(id);

-- Backfill section snapshot for existing rows from the student's CURRENT
-- section. This is the one case where "current" is the best available
-- answer for history predating this migration — from this point forward,
-- new attendance rows always snapshot the section at marking time via the
-- application layer, never re-derived later.
UPDATE attendance a
SET section_id_snapshot = (SELECT s.section_id FROM students s WHERE s.id = a.student_id);

ALTER TABLE attendance ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
