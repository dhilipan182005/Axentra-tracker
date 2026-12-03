-- ============================================================================
-- V16__correction_requests.sql
--
-- Adds attendance_correction_requests table for read-only audit and correction workflow.
-- ============================================================================

CREATE TABLE IF NOT EXISTS attendance_correction_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    requester_id BIGINT NOT NULL REFERENCES users(id),
    scope_type VARCHAR(20) NOT NULL,
    scope_id BIGINT NOT NULL,
    target_date DATE NOT NULL,
    session VARCHAR(10) NOT NULL,
    old_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING' NOT NULL,
    reviewer_id BIGINT REFERENCES users(id),
    reviewed_at TIMESTAMP,
    rejection_reason VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_corr_status ON attendance_correction_requests(status);
CREATE INDEX IF NOT EXISTS idx_corr_requester ON attendance_correction_requests(requester_id);
CREATE INDEX IF NOT EXISTS idx_corr_date_session ON attendance_correction_requests(target_date, session);
