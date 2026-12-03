-- ============================================================================
-- V14__alert_timing_and_unmarked_settings.sql
--
-- Adds ALERT_DURATION_SECONDS and DASHBOARD_SHOW_NOT_YET_MARKED settings.
-- ============================================================================

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('ALERT_DURATION_SECONDS', '5', CURRENT_TIMESTAMP);

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key) 
    VALUES ('DASHBOARD_SHOW_NOT_YET_MARKED', 'true', CURRENT_TIMESTAMP);
