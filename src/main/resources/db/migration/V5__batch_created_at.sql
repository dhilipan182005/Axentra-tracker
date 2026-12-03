-- ============================================================================
-- V5__batch_created_at.sql
--
-- Adds batches.created_at, needed for the Batch Management UI's list view
-- ("Created" column) -- this field was missing from the Batch redesign.
-- Purely additive; backfilled to now() for any pre-existing rows so the
-- column is never null for existing data.
-- ============================================================================

ALTER TABLE batches ADD COLUMN created_at TIMESTAMP;
UPDATE batches SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
ALTER TABLE batches ALTER COLUMN created_at SET NOT NULL;
