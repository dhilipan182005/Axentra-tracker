/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.FetchType
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.Table
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import jjcet.attendance.entity.User;
import lombok.Generated;

@Entity
@Table(name="password_reset_tokens")
public class PasswordResetToken {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false)
    @JoinColumn(name="user_id", nullable=false)
    private User user;
    @Column(name="token_hash", nullable=false, unique=true, length=64)
    private String tokenHash;
    @Column(name="expires_at", nullable=false)
    private LocalDateTime expiresAt;
    @Column(name="used_at")
    private LocalDateTime usedAt;
    @Column(name="created_at", nullable=false, updatable=false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    @Generated
    public static PasswordResetTokenBuilder builder() {
        return new PasswordResetTokenBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public User getUser() {
        return this.user;
    }

    @Generated
    public String getTokenHash() {
        return this.tokenHash;
    }

    @Generated
    public LocalDateTime getExpiresAt() {
        return this.expiresAt;
    }

    @Generated
    public LocalDateTime getUsedAt() {
        return this.usedAt;
    }

    @Generated
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setUser(User user) {
        this.user = user;
    }

    @Generated
    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    @Generated
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    @Generated
    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    @Generated
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Generated
    public PasswordResetToken() {
    }

    @Generated
    public PasswordResetToken(Long id, User user, String tokenHash, LocalDateTime expiresAt, LocalDateTime usedAt, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.usedAt = usedAt;
        this.createdAt = createdAt;
    }

    @Generated
    public static class PasswordResetTokenBuilder {
        @Generated
        private Long id;
        @Generated
        private User user;
        @Generated
        private String tokenHash;
        @Generated
        private LocalDateTime expiresAt;
        @Generated
        private LocalDateTime usedAt;
        @Generated
        private LocalDateTime createdAt;

        @Generated
        PasswordResetTokenBuilder() {
        }

        @Generated
        public PasswordResetTokenBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public PasswordResetTokenBuilder user(User user) {
            this.user = user;
            return this;
        }

        @Generated
        public PasswordResetTokenBuilder tokenHash(String tokenHash) {
            this.tokenHash = tokenHash;
            return this;
        }

        @Generated
        public PasswordResetTokenBuilder expiresAt(LocalDateTime expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        @Generated
        public PasswordResetTokenBuilder usedAt(LocalDateTime usedAt) {
            this.usedAt = usedAt;
            return this;
        }

        @Generated
        public PasswordResetTokenBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public PasswordResetToken build() {
            return new PasswordResetToken(this.id, this.user, this.tokenHash, this.expiresAt, this.usedAt, this.createdAt);
        }

        @Generated
        public String toString() {
            return "PasswordResetToken.PasswordResetTokenBuilder(id=" + this.id + ", user=" + String.valueOf(this.user) + ", tokenHash=" + this.tokenHash + ", expiresAt=" + String.valueOf(this.expiresAt) + ", usedAt=" + String.valueOf(this.usedAt) + ", createdAt=" + String.valueOf(this.createdAt) + ")";
        }
    }
}
