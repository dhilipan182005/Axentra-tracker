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
 *  jakarta.persistence.Index
 *  jakarta.persistence.Table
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
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import jjcet.attendance.entity.Session;
import lombok.Generated;

@Entity
@Table(name="attendance_sessions", indexes={@Index(name="idx_session_status", columnList="status"), @Index(name="idx_session_teacher", columnList="teacher_id")})
public class AttendanceSession {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="session_id", nullable=false, unique=true)
    private String sessionId;
    @Column(name="subject_id")
    private Long subjectId;
    @Column(name="teacher_id", nullable=false)
    private Long teacherId;
    @Column(name="start_time", nullable=false)
    private LocalDateTime startTime;
    @Column(name="end_time")
    private LocalDateTime endTime;
    @Enumerated(value=EnumType.STRING)
    @Column(nullable=false, length=20)
    private SessionStatus status;
    @Enumerated(value=EnumType.STRING)
    @Column(name="session_name")
    private Session sessionName;
    @Column(name="is_active")
    private boolean active;

    @Generated
    public static AttendanceSessionBuilder builder() {
        return new AttendanceSessionBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getSessionId() {
        return this.sessionId;
    }

    @Generated
    public Long getSubjectId() {
        return this.subjectId;
    }

    @Generated
    public Long getTeacherId() {
        return this.teacherId;
    }

    @Generated
    public LocalDateTime getStartTime() {
        return this.startTime;
    }

    @Generated
    public LocalDateTime getEndTime() {
        return this.endTime;
    }

    @Generated
    public SessionStatus getStatus() {
        return this.status;
    }

    @Generated
    public Session getSessionName() {
        return this.sessionName;
    }

    @Generated
    public boolean isActive() {
        return this.active;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    @Generated
    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    @Generated
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    @Generated
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    @Generated
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    @Generated
    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    @Generated
    public void setSessionName(Session sessionName) {
        this.sessionName = sessionName;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public AttendanceSession() {
    }

    @Generated
    public AttendanceSession(Long id, String sessionId, Long subjectId, Long teacherId, LocalDateTime startTime, LocalDateTime endTime, SessionStatus status, Session sessionName, boolean active) {
        this.id = id;
        this.sessionId = sessionId;
        this.subjectId = subjectId;
        this.teacherId = teacherId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.sessionName = sessionName;
        this.active = active;
    }

    @Generated
    public static class AttendanceSessionBuilder {
        @Generated
        private Long id;
        @Generated
        private String sessionId;
        @Generated
        private Long subjectId;
        @Generated
        private Long teacherId;
        @Generated
        private LocalDateTime startTime;
        @Generated
        private LocalDateTime endTime;
        @Generated
        private SessionStatus status;
        @Generated
        private Session sessionName;
        @Generated
        private boolean active;

        @Generated
        AttendanceSessionBuilder() {
        }

        @Generated
        public AttendanceSessionBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public AttendanceSessionBuilder sessionId(String sessionId) {
            this.sessionId = sessionId;
            return this;
        }

        @Generated
        public AttendanceSessionBuilder subjectId(Long subjectId) {
            this.subjectId = subjectId;
            return this;
        }

        @Generated
        public AttendanceSessionBuilder teacherId(Long teacherId) {
            this.teacherId = teacherId;
            return this;
        }

        @Generated
        public AttendanceSessionBuilder startTime(LocalDateTime startTime) {
            this.startTime = startTime;
            return this;
        }

        @Generated
        public AttendanceSessionBuilder endTime(LocalDateTime endTime) {
            this.endTime = endTime;
            return this;
        }

        @Generated
        public AttendanceSessionBuilder status(SessionStatus status) {
            this.status = status;
            return this;
        }

        @Generated
        public AttendanceSessionBuilder sessionName(Session sessionName) {
            this.sessionName = sessionName;
            return this;
        }

        @Generated
        public AttendanceSessionBuilder active(boolean active) {
            this.active = active;
            return this;
        }

        @Generated
        public AttendanceSession build() {
            return new AttendanceSession(this.id, this.sessionId, this.subjectId, this.teacherId, this.startTime, this.endTime, this.status, this.sessionName, this.active);
        }

        @Generated
        public String toString() {
            return "AttendanceSession.AttendanceSessionBuilder(id=" + this.id + ", sessionId=" + this.sessionId + ", subjectId=" + this.subjectId + ", teacherId=" + this.teacherId + ", startTime=" + String.valueOf(this.startTime) + ", endTime=" + String.valueOf(this.endTime) + ", status=" + String.valueOf((Object)this.status) + ", sessionName=" + String.valueOf((Object)this.sessionName) + ", active=" + this.active + ")";
        }
    }

    public static enum SessionStatus {
        ACTIVE,
        COMPLETED,
        CANCELLED;

    }
}
