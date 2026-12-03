-- ============================================================================
-- V15__teacher_scopes_and_assignments.sql
--
-- Supports typed scopes (SECTION, BATCH, DEPARTMENT) in teacher access assignments.
-- Existing rows are backfilled as type SECTION.
-- ============================================================================

ALTER TABLE teacher_section_access ADD COLUMN IF NOT EXISTS scope_type VARCHAR(20) DEFAULT 'SECTION' NOT NULL;
ALTER TABLE teacher_section_access ADD COLUMN IF NOT EXISTS scope_id BIGINT;

UPDATE teacher_section_access SET scope_id = section_id WHERE scope_id IS NULL;

ALTER TABLE teacher_section_access ALTER COLUMN scope_id BIGINT NOT NULL;
ALTER TABLE teacher_section_access ALTER COLUMN section_id BIGINT NULL;

ALTER TABLE teacher_section_access DROP CONSTRAINT IF EXISTS uk_teacher_section;
ALTER TABLE teacher_section_access ADD CONSTRAINT IF NOT EXISTS uk_teacher_scope UNIQUE (teacher_id, scope_type, scope_id);
