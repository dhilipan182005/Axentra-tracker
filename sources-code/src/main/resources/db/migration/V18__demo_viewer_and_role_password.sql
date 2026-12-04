MERGE INTO users (user_id, full_name, email, password, role, active, operator_mode_enabled, failed_login_attempts, organization_id, created_at, updated_at)
KEY (user_id)
VALUES (
    'demo',
    'Demo Viewer',
    'demo@axentra.io',
    '$2a$10$demoaccountplaceholderhashdonotloginbypassword',
    'CO_ADMIN',
    TRUE,
    TRUE,
    0,
    (SELECT id FROM organizations WHERE org_code = 'AXN01'),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO teachers (user_id, employee_id, full_name, email, access_type, designation, active)
SELECT u.id, 'DEMO-VIEWER', 'Demo Viewer', 'demo@axentra.io', 'CO_ADMIN', 'Demo Viewer', TRUE
FROM users u
WHERE LOWER(u.user_id) = 'demo'
  AND NOT EXISTS (SELECT 1 FROM teachers t WHERE t.user_id = u.id)
  AND NOT EXISTS (SELECT 1 FROM teachers t WHERE LOWER(t.employee_id) = 'demo-viewer');

INSERT INTO co_admin_permissions (user_id, permission_key, granted_by, created_at)
SELECT u.id, 'VIEW_ANALYTICS', 'SYSTEM', CURRENT_TIMESTAMP
FROM users u
WHERE LOWER(u.user_id) = 'demo'
  AND NOT EXISTS (SELECT 1 FROM co_admin_permissions p WHERE p.user_id = u.id AND p.permission_key = 'VIEW_ANALYTICS');

INSERT INTO co_admin_permissions (user_id, permission_key, granted_by, created_at)
SELECT u.id, 'EXPORT_REPORTS', 'SYSTEM', CURRENT_TIMESTAMP
FROM users u
WHERE LOWER(u.user_id) = 'demo'
  AND NOT EXISTS (SELECT 1 FROM co_admin_permissions p WHERE p.user_id = u.id AND p.permission_key = 'EXPORT_REPORTS');

INSERT INTO co_admin_permissions (user_id, permission_key, granted_by, created_at)
SELECT u.id, 'VIEW_AUDIT_LOGS', 'SYSTEM', CURRENT_TIMESTAMP
FROM users u
WHERE LOWER(u.user_id) = 'demo'
  AND NOT EXISTS (SELECT 1 FROM co_admin_permissions p WHERE p.user_id = u.id AND p.permission_key = 'VIEW_AUDIT_LOGS');

INSERT INTO co_admin_permissions (user_id, permission_key, granted_by, created_at)
SELECT u.id, 'MARK_ATTENDANCE', 'SYSTEM', CURRENT_TIMESTAMP
FROM users u
WHERE LOWER(u.user_id) = 'demo'
  AND NOT EXISTS (SELECT 1 FROM co_admin_permissions p WHERE p.user_id = u.id AND p.permission_key = 'MARK_ATTENDANCE');

INSERT INTO co_admin_scopes (user_id, scope_type, created_at)
SELECT u.id, 'ALL', CURRENT_TIMESTAMP
FROM users u
WHERE LOWER(u.user_id) = 'demo'
  AND NOT EXISTS (SELECT 1 FROM co_admin_scopes s WHERE s.user_id = u.id AND s.scope_type = 'ALL');
