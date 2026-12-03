-- ============================================================================
-- V11__system_settings_and_indexes.sql
--
-- Adds updated_by column to system_settings table.
-- Inserts session times, shortage thresholds, dashboard flags, and refresh intervals.
-- Adds performance indexes for student filtering, teacher role/status, and attendance queries.
-- ============================================================================

ALTER TABLE system_settings ADD COLUMN updated_by VARCHAR(100) NULL;

-- Session timings defaults
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('SESSION_FN_START', '09:00', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('SESSION_FN_END', '12:30', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('SESSION_AN_START', '13:30', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('SESSION_AN_END', '16:30', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('SESSION_EV_START', '17:00', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('SESSION_EV_END', '19:00', CURRENT_TIMESTAMP);

-- Refresh intervals
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('REFRESH_SESSION_SECONDS', '60', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('REFRESH_IDLE_SECONDS', '300', CURRENT_TIMESTAMP);

-- Dashboard visibility flags
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_TOTAL_STUDENTS', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_PRESENT', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_ABSENT', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_ATTENDANCE_PCT', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_OVERVIEW_PIE', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_DEPT_BAR', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_WEEKLY_TRACK', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_SESSION_TRACK', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_DEPT_BATCH_TABLE', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_RECENT_ACTIVITY', 'true', CURRENT_TIMESTAMP);

-- Performance indexes
CREATE INDEX IF NOT EXISTS idx_students_dept_section_year ON students(department_id, section_id, academic_year, active);
CREATE INDEX IF NOT EXISTS idx_teachers_active_role ON teachers(active, access_type);
CREATE INDEX IF NOT EXISTS idx_att_date_session_sec ON attendance(attendance_date, session, section_id_snapshot);
