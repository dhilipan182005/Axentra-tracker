UPDATE organizations
SET org_code = 'AXW01',
    org_name = 'Axentra Workspace',
    org_type = 'ORGANIZATION',
    unit_label = 'Department',
    cohort_label = 'Batch',
    group_label = 'Section',
    member_label = 'Member',
    operator_label = 'User',
    admin_role_label = 'Admin',
    co_admin_role_label = 'Co-Admin',
    user_role_label = 'User',
    id_format_prefix = 'AXN'
WHERE org_code = 'AXN01' OR id = 1;

MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key)
    VALUES ('COLLEGE_NAME', 'Axentra Workspace', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key)
    VALUES ('COLLEGE_ADDRESS', 'Axentra Cloud Workspace', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key)
    VALUES ('ADMIN_NOTIFY_EMAIL', 'administration@axentra.io', CURRENT_TIMESTAMP);
MERGE INTO system_settings (setting_key, setting_value, updated_at) KEY (setting_key)
    VALUES ('SUPPORT_EMAIL', 'support@axentra.io', CURRENT_TIMESTAMP);
