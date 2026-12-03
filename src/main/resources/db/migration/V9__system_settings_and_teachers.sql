-- ============================================================================
-- V9__system_settings_and_teachers.sql
--
-- Adds system_settings table for institutional configurations.
-- Adds gender column to teachers table.
-- ============================================================================

CREATE TABLE system_settings (
    setting_key   VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(1000) NOT NULL,
    updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO system_settings (setting_key, setting_value) VALUES
    ('COLLEGE_NAME', 'J.J. College of Engineering and Technology (Autonomous)'),
    ('COLLEGE_ADDRESS', 'Ammapettai, Poolangulathupatti Post, Tiruchirappalli - 620 009, Tamil Nadu, India'),
    ('ACADEMIC_YEAR', '2026-2027'),
    ('SHORTAGE_THRESHOLD', '75');

ALTER TABLE teachers ADD COLUMN gender VARCHAR(10) NULL;
