package jjcet.attendance.entity;

import org.springframework.security.core.GrantedAuthority;

public enum AdminPermission implements GrantedAuthority {
    MANAGE_USERS,
    MANAGE_STRUCTURE,
    MANAGE_MEMBERS,
    IMPORT_CSV,
    ASSIGN_SCOPES,
    MARK_ATTENDANCE,
    APPROVE_CORRECTIONS,
    UNLOCK_SESSIONS,
    VIEW_ANALYTICS,
    EXPORT_REPORTS,
    VIEW_AUDIT_LOGS;

    @Override
    public String getAuthority() {
        return "PERM_" + this.name();
    }
}
