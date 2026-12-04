package jjcet.attendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "organizations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "org_code", nullable = false, unique = true, length = 32)
    private String orgCode;

    @Column(name = "org_name", nullable = false, length = 150)
    private String orgName;

    @Column(name = "org_type", nullable = false, length = 32)
    @Builder.Default
    private String orgType = "ORGANIZATION";

    @Column(name = "unit_label", nullable = false, length = 50)
    @Builder.Default
    private String unitLabel = "Department";

    @Column(name = "cohort_label", nullable = false, length = 50)
    @Builder.Default
    private String cohortLabel = "Batch";

    @Column(name = "group_label", nullable = false, length = 50)
    @Builder.Default
    private String groupLabel = "Section";

    @Column(name = "member_label", nullable = false, length = 50)
    @Builder.Default
    private String memberLabel = "Student";

    @Column(name = "operator_label", nullable = false, length = 50)
    @Builder.Default
    private String operatorLabel = "Teacher";

    @Column(name = "admin_role_label", nullable = false, length = 50)
    @Builder.Default
    private String adminRoleLabel = "Admin";

    @Column(name = "co_admin_role_label", nullable = false, length = 50)
    @Builder.Default
    private String coAdminRoleLabel = "Co-Admin";

    @Column(name = "user_role_label", nullable = false, length = 50)
    @Builder.Default
    private String userRoleLabel = "Teacher";

    @Column(name = "id_format_prefix", nullable = false, length = 20)
    @Builder.Default
    private String idFormatPrefix = "AXN";

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.orgCode != null) {
            this.orgCode = this.orgCode.trim().toUpperCase();
        }
        if (this.idFormatPrefix != null) {
            this.idFormatPrefix = this.idFormatPrefix.trim().toUpperCase();
        }
    }

    public String getRoleDisplayName(Role role) {
        if (role == null) {
            return "";
        }
        return switch (role) {
            case ADMIN -> this.adminRoleLabel != null && !this.adminRoleLabel.isBlank() ? this.adminRoleLabel : "Admin";
            case CO_ADMIN -> this.coAdminRoleLabel != null && !this.coAdminRoleLabel.isBlank() ? this.coAdminRoleLabel : "Co-Admin";
            case USER -> this.userRoleLabel != null && !this.userRoleLabel.isBlank() ? this.userRoleLabel : "Teacher";
        };
    }
}
