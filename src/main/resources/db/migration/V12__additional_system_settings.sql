-- ============================================================================
-- V12__additional_system_settings.sql
--
-- Inserts default settings for College Code, Support Email, Academic Year limits,
-- Attendance Rules, and Dashboard Display flags.
-- ============================================================================

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('COLLEGE_CODE', '9204', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('SUPPORT_EMAIL', 'principal@jjcet.ac.in', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('ADMIN_NOTIFY_EMAIL', 'placement@jjcet.ac.in', CURRENT_TIMESTAMP);

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('CURRENT_ACADEMIC_YEAR', '2026-2027', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('MIN_YEAR', '1', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('MAX_YEAR', '4', CURRENT_TIMESTAMP);

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('ATTENDANCE_REQUIRED_PCT', '75', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('CONSECUTIVE_ABSENT_ALERT_DAYS', '3', CURRENT_TIMESTAMP);

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) VALUES ('DASHBOARD_SHOW_OD', 'true', CURRENT_TIMESTAMP);
