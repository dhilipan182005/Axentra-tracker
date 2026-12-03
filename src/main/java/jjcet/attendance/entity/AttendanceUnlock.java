/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.EnumType
 *  jakarta.persistence.Enumerated
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.Table
 *  jakarta.persistence.UniqueConstraint
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jjcet.attendance.entity.Session;
import lombok.Generated;

@Entity
@Table(name="attendance_unlocks", uniqueConstraints={@UniqueConstraint(columnNames={"date", "session"})})
public class AttendanceUnlock {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private LocalDate date;
    @Enumerated(value=EnumType.STRING)
    @Column(nullable=false, length=20)
    private Session session;
    @Column(nullable=false)
    private boolean unlocked;
    @Column(name="updated_by", length=100)
    private String updatedBy;
    @Column(name="updated_time")
    private LocalDateTime updatedTime;
    @Column(name="reason", length=500)
    private String reason;
    @Column(name="teacher_id")
    private Long teacherId;
    @Column(name="expiry_time")
    private LocalDateTime expiryTime;

    @Generated
    private static boolean $default$unlocked() {
        return true;
    }

    @Generated
    public static AttendanceUnlockBuilder builder() {
        return new AttendanceUnlockBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public LocalDate getDate() {
        return this.date;
    }

    @Generated
    public Session getSession() {
        return this.session;
    }

    @Generated
    public boolean isUnlocked() {
        return this.unlocked;
    }

    @Generated
    public String getUpdatedBy() {
        return this.updatedBy;
    }

    @Generated
    public LocalDateTime getUpdatedTime() {
        return this.updatedTime;
    }

    @Generated
    public String getReason() {
        return this.reason;
    }

    @Generated
    public Long getTeacherId() {
        return this.teacherId;
    }

    @Generated
    public LocalDateTime getExpiryTime() {
        return this.expiryTime;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Generated
    public void setSession(Session session) {
        this.session = session;
    }

    @Generated
    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    @Generated
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    @Generated
    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Generated
    public void setReason(String reason) {
        this.reason = reason;
    }

    @Generated
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    @Generated
    public void setExpiryTime(LocalDateTime expiryTime) {
        this.expiryTime = expiryTime;
    }

    @Generated
    public AttendanceUnlock() {
        this.unlocked = AttendanceUnlock.$default$unlocked();
    }

    @Generated
    public AttendanceUnlock(Long id, LocalDate date, Session session, boolean unlocked, String updatedBy, LocalDateTime updatedTime, String reason, Long teacherId, LocalDateTime expiryTime) {
        this.id = id;
        this.date = date;
        this.session = session;
        this.unlocked = unlocked;
        this.updatedBy = updatedBy;
        this.updatedTime = updatedTime;
        this.reason = reason;
        this.teacherId = teacherId;
        this.expiryTime = expiryTime;
    }

    @Generated
    public static class AttendanceUnlockBuilder {
        @Generated
        private Long id;
        @Generated
        private LocalDate date;
        @Generated
        private Session session;
        @Generated
        private boolean unlocked$set;
        @Generated
        private boolean unlocked$value;
        @Generated
        private String updatedBy;
        @Generated
        private LocalDateTime updatedTime;
        @Generated
        private String reason;
        @Generated
        private Long teacherId;
        @Generated
        private LocalDateTime expiryTime;

        @Generated
        AttendanceUnlockBuilder() {
        }

        @Generated
        public AttendanceUnlockBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public AttendanceUnlockBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        @Generated
        public AttendanceUnlockBuilder session(Session session) {
            this.session = session;
            return this;
        }

        @Generated
        public AttendanceUnlockBuilder unlocked(boolean unlocked) {
            this.unlocked$value = unlocked;
            this.unlocked$set = true;
            return this;
        }

        @Generated
        public AttendanceUnlockBuilder updatedBy(String updatedBy) {
            this.updatedBy = updatedBy;
            return this;
        }

        @Generated
        public AttendanceUnlockBuilder updatedTime(LocalDateTime updatedTime) {
            this.updatedTime = updatedTime;
            return this;
        }

        @Generated
        public AttendanceUnlockBuilder reason(String reason) {
            this.reason = reason;
            return this;
        }

        @Generated
        public AttendanceUnlockBuilder teacherId(Long teacherId) {
            this.teacherId = teacherId;
            return this;
        }

        @Generated
        public AttendanceUnlockBuilder expiryTime(LocalDateTime expiryTime) {
            this.expiryTime = expiryTime;
            return this;
        }

        @Generated
        public AttendanceUnlock build() {
            boolean unlocked$value = this.unlocked$value;
            if (!this.unlocked$set) {
                unlocked$value = AttendanceUnlock.$default$unlocked();
            }
            return new AttendanceUnlock(this.id, this.date, this.session, unlocked$value, this.updatedBy, this.updatedTime, this.reason, this.teacherId, this.expiryTime);
        }

        @Generated
        public String toString() {
            return "AttendanceUnlock.AttendanceUnlockBuilder(id=" + this.id + ", date=" + String.valueOf(this.date) + ", session=" + String.valueOf((Object)this.session) + ", unlocked$value=" + this.unlocked$value + ", updatedBy=" + this.updatedBy + ", updatedTime=" + String.valueOf(this.updatedTime) + ", reason=" + this.reason + ", teacherId=" + this.teacherId + ", expiryTime=" + String.valueOf(this.expiryTime) + ")";
        }
    }
}
