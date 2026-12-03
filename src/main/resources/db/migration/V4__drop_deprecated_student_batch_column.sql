-- ============================================================================
-- V4__drop_deprecated_student_batch_column.sql
--
-- Completes the Batch model migration started in V3. V3 made
-- students.batch_id nullable but kept it, since at that point ~21 files
-- across the backend still read/wrote it. This migration follows an
-- explicit instruction not to leave students.batch_id as an active
-- fallback: every application-layer usage has now been migrated to
-- student_batch (StudentBatchRepository) -- verified via full-codebase
-- sweep (see accompanying report) -- so the column itself can now go.
--
-- Data safety: nothing is lost here. V3 already copied every
-- students.batch_id value into student_batch before this point; this
-- migration only removes the now-fully-superseded original column.
-- ============================================================================

ALTER TABLE students DROP COLUMN batch_id;
