/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonIgnore
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.EnumType
 *  jakarta.persistence.Enumerated
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.Index
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.PreUpdate
 *  jakarta.persistence.Table
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import jjcet.attendance.entity.Role;
import lombok.Generated;

@Entity
@Table(name="users", indexes={@Index(name="idx_user_id", columnList="user_id")})
public class User {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="full_name", nullable=false)
    private String fullName;
    @Column(name="user_id", nullable=false, unique=true, length=100)
    private String userId;
    @JsonIgnore
    @Column(nullable=false)
    private String password;
    @Enumerated(value=EnumType.STRING)
    @Column(nullable=false)
    private Role role;
    @Column(name="email", length=100)
    private String email;
    @Column(name="active", nullable=false)
    private boolean active;
    @Column(name="failed_login_attempts", nullable=false)
    private int failedLoginAttempts;
    @Column(name="lockout_time")
    private LocalDateTime lockoutTime;
    @Column(name="created_at", nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.fullName != null) {
            this.fullName = this.fullName.trim().toUpperCase();
        }
        if (this.userId != null) {
            this.userId = this.userId.trim().toUpperCase();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.fullName != null) {
            this.fullName = this.fullName.trim().toUpperCase();
        }
        if (this.userId != null) {
            this.userId = this.userId.trim().toUpperCase();
        }
    }

    @Generated
    private static boolean $default$active() {
        return true;
    }

    @Generated
    private static int $default$failedLoginAttempts() {
        return 0;
    }

    @Generated
    public static UserBuilder builder() {
        return new UserBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getFullName() {
        return this.fullName;
    }

    @Generated
    public String getUserId() {
        return this.userId;
    }

    @Generated
    public String getPassword() {
        return this.password;
    }

    @Generated
    public Role getRole() {
        return this.role;
    }

    @Generated
    public String getEmail() {
        return this.email;
    }

    @Generated
    public boolean isActive() {
        return this.active;
    }

    @Generated
    public int getFailedLoginAttempts() {
        return this.failedLoginAttempts;
    }

    @Generated
    public LocalDateTime getLockoutTime() {
        return this.lockoutTime;
    }

    @Generated
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    @Generated
    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    @Generated
    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Generated
    public void setPassword(String password) {
        this.password = password;
    }

    @Generated
    public void setRole(Role role) {
        this.role = role;
    }

    @Generated
    public void setEmail(String email) {
        this.email = email;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    @Generated
    public void setLockoutTime(LocalDateTime lockoutTime) {
        this.lockoutTime = lockoutTime;
    }

    @Generated
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Generated
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Generated
    public User() {
        this.active = User.$default$active();
        this.failedLoginAttempts = User.$default$failedLoginAttempts();
    }

    @Generated
    public User(Long id, String fullName, String userId, String password, Role role, String email, boolean active, int failedLoginAttempts, LocalDateTime lockoutTime, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.fullName = fullName;
        this.userId = userId;
        this.password = password;
        this.role = role;
        this.email = email;
        this.active = active;
        this.failedLoginAttempts = failedLoginAttempts;
        this.lockoutTime = lockoutTime;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @Generated
    public static class UserBuilder {
        @Generated
        private Long id;
        @Generated
        private String fullName;
        @Generated
        private String userId;
        @Generated
        private String password;
        @Generated
        private Role role;
        @Generated
        private String email;
        @Generated
        private boolean active$set;
        @Generated
        private boolean active$value;
        @Generated
        private boolean failedLoginAttempts$set;
        @Generated
        private int failedLoginAttempts$value;
        @Generated
        private LocalDateTime lockoutTime;
        @Generated
        private LocalDateTime createdAt;
        @Generated
        private LocalDateTime updatedAt;

        @Generated
        UserBuilder() {
        }

        @Generated
        public UserBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public UserBuilder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        @Generated
        public UserBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        @JsonIgnore
        @Generated
        public UserBuilder password(String password) {
            this.password = password;
            return this;
        }

        @Generated
        public UserBuilder role(Role role) {
            this.role = role;
            return this;
        }

        @Generated
        public UserBuilder email(String email) {
            this.email = email;
            return this;
        }

        @Generated
        public UserBuilder active(boolean active) {
            this.active$value = active;
            this.active$set = true;
            return this;
        }

        @Generated
        public UserBuilder failedLoginAttempts(int failedLoginAttempts) {
            this.failedLoginAttempts$value = failedLoginAttempts;
            this.failedLoginAttempts$set = true;
            return this;
        }

        @Generated
        public UserBuilder lockoutTime(LocalDateTime lockoutTime) {
            this.lockoutTime = lockoutTime;
            return this;
        }

        @Generated
        public UserBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public UserBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        @Generated
        public User build() {
            boolean active$value = this.active$value;
            if (!this.active$set) {
                active$value = User.$default$active();
            }
            int failedLoginAttempts$value = this.failedLoginAttempts$value;
            if (!this.failedLoginAttempts$set) {
                failedLoginAttempts$value = User.$default$failedLoginAttempts();
            }
            return new User(this.id, this.fullName, this.userId, this.password, this.role, this.email, active$value, failedLoginAttempts$value, this.lockoutTime, this.createdAt, this.updatedAt);
        }

        @Generated
        public String toString() {
            return "User.UserBuilder(id=" + this.id + ", fullName=" + this.fullName + ", userId=" + this.userId + ", password=" + this.password + ", role=" + String.valueOf((Object)this.role) + ", email=" + this.email + ", active$value=" + this.active$value + ", failedLoginAttempts$value=" + this.failedLoginAttempts$value + ", lockoutTime=" + String.valueOf(this.lockoutTime) + ", createdAt=" + String.valueOf(this.createdAt) + ", updatedAt=" + String.valueOf(this.updatedAt) + ")";
        }
    }
}
