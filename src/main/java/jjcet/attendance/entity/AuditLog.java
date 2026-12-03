/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.Table
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Generated;

@Entity
@Table(name="audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=150)
    private String userEmail;
    @Column(name="user_id", length=100)
    private String userId;
    @Column(name="action", nullable=false, length=200)
    private String action;
    @Column(nullable=false)
    private LocalDateTime timestamp;
    @Column(name="ip_address", length=45)
    private String ipAddress;
    @Column(name="role", length=50)
    private String role;
    @Column(name="entity_name", length=200)
    private String entityName;
    @Column(name="device_type", length=20)
    private String deviceType;

    @Generated
    public static AuditLogBuilder builder() {
        return new AuditLogBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getUserEmail() {
        return this.userEmail;
    }

    @Generated
    public String getUserId() {
        return this.userId;
    }

    @Generated
    public String getAction() {
        return this.action;
    }

    @Generated
    public LocalDateTime getTimestamp() {
        return this.timestamp;
    }

    @Generated
    public String getIpAddress() {
        return this.ipAddress;
    }

    @Generated
    public String getRole() {
        return this.role;
    }

    @Generated
    public String getEntityName() {
        return this.entityName;
    }

    @Generated
    public String getDeviceType() {
        return this.deviceType;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    @Generated
    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Generated
    public void setAction(String action) {
        this.action = action;
    }

    @Generated
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Generated
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    @Generated
    public void setRole(String role) {
        this.role = role;
    }

    @Generated
    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    @Generated
    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    @Generated
    public AuditLog() {
    }

    @Generated
    public AuditLog(Long id, String userEmail, String userId, String action, LocalDateTime timestamp, String ipAddress, String role, String entityName, String deviceType) {
        this.id = id;
        this.userEmail = userEmail;
        this.userId = userId;
        this.action = action;
        this.timestamp = timestamp;
        this.ipAddress = ipAddress;
        this.role = role;
        this.entityName = entityName;
        this.deviceType = deviceType;
    }

    @Generated
    public static class AuditLogBuilder {
        @Generated
        private Long id;
        @Generated
        private String userEmail;
        @Generated
        private String userId;
        @Generated
        private String action;
        @Generated
        private LocalDateTime timestamp;
        @Generated
        private String ipAddress;
        @Generated
        private String role;
        @Generated
        private String entityName;
        @Generated
        private String deviceType;

        @Generated
        AuditLogBuilder() {
        }

        @Generated
        public AuditLogBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public AuditLogBuilder userEmail(String userEmail) {
            this.userEmail = userEmail;
            return this;
        }

        @Generated
        public AuditLogBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        @Generated
        public AuditLogBuilder action(String action) {
            this.action = action;
            return this;
        }

        @Generated
        public AuditLogBuilder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        @Generated
        public AuditLogBuilder ipAddress(String ipAddress) {
            this.ipAddress = ipAddress;
            return this;
        }

        @Generated
        public AuditLogBuilder role(String role) {
            this.role = role;
            return this;
        }

        @Generated
        public AuditLogBuilder entityName(String entityName) {
            this.entityName = entityName;
            return this;
        }

        @Generated
        public AuditLogBuilder deviceType(String deviceType) {
            this.deviceType = deviceType;
            return this;
        }

        @Generated
        public AuditLog build() {
            return new AuditLog(this.id, this.userEmail, this.userId, this.action, this.timestamp, this.ipAddress, this.role, this.entityName, this.deviceType);
        }

        @Generated
        public String toString() {
            return "AuditLog.AuditLogBuilder(id=" + this.id + ", userEmail=" + this.userEmail + ", userId=" + this.userId + ", action=" + this.action + ", timestamp=" + String.valueOf(this.timestamp) + ", ipAddress=" + this.ipAddress + ", role=" + this.role + ", entityName=" + this.entityName + ", deviceType=" + this.deviceType + ")";
        }
    }
}
