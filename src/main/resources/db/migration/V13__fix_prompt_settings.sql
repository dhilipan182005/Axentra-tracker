-- ============================================================================
-- V13__fix_prompt_settings.sql
--
-- Adds PRINCIPAL_NAME, REQUIRE_SECTION_STUDENT, and updates institutional defaults
-- for session timings, dashboard flags, and support email.
-- ============================================================================

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('PRINCIPAL_NAME', 'Dr. Principal', CURRENT_TIMESTAMP);

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('REQUIRE_SECTION_STUDENT', 'false', CURRENT_TIMESTAMP);

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('SUPPORT_EMAIL', 'Set support email', CURRENT_TIMESTAMP);

-- Session timings per prompt defaults: FN 09:00-12:30, AN 13:30-16:30, EV 17:00-19:00
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('SESSION_FN_START', '09:00', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('SESSION_FN_END', '12:30', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('SESSION_AN_START', '13:30', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('SESSION_AN_END', '16:30', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('SESSION_EV_START', '17:00', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('SESSION_EV_END', '19:00', CURRENT_TIMESTAMP);

-- Refresh timing defaults
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('REFRESH_SESSION_SECONDS', '60', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('REFRESH_IDLE_SECONDS', '300', CURRENT_TIMESTAMP);

-- Shortage threshold default
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('SHORTAGE_THRESHOLD', '75', CURRENT_TIMESTAMP);

-- Dashboard display flags
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('DASHBOARD_SHOW_TODAYS_STATUS', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('DASHBOARD_SHOW_DEPT_STATUS', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('DASHBOARD_SHOW_BATCH_STATUS', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('DASHBOARD_SHOW_WEEKLY_TRACK', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('DASHBOARD_SHOW_SESSION_TRACK', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('DASHBOARD_SHOW_PIE_CHART', 'true', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('DASHBOARD_SHOW_BAR_CHART', 'true', CURRENT_TIMESTAMP);
