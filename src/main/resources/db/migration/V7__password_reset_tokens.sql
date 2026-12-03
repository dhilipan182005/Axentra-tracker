-- ============================================================================
-- V7__password_reset_tokens.sql
--
-- Adds password_reset_tokens table for secure forgot-password flows.
-- Token is stored as SHA-256 hash (never raw token), expires in 30 minutes,
-- and tracked with used_at timestamp.
-- ============================================================================

CREATE TABLE password_reset_tokens (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL REFERENCES users(id),
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    used_at    TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pwd_reset_token_hash ON password_reset_tokens(token_hash);
CREATE INDEX idx_pwd_reset_user_id ON password_reset_tokens(user_id);
