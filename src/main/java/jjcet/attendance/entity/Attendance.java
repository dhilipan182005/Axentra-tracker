/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.CheckConstraint
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.EnumType
 *  jakarta.persistence.Enumerated
 *  jakarta.persistence.FetchType
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.Index
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.Table
 *  jakarta.persistence.UniqueConstraint
 *  jakarta.persistence.Version
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.time.LocalDate;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.Teacher;
import lombok.Generated;

@Entity
@Table(name="attendance", uniqueConstraints={@UniqueConstraint(columnNames={"student_id", "attendance_date", "session"})}, indexes={@Index(name="idx_student_date", columnList="student_id, attendance_date"), @Index(name="idx_teacher", columnList="teacher_id"), @Index(name="idx_attendance_date", columnList="attendance_date"), @Index(name="idx_attendance_session", columnList="session")}, check={@CheckConstraint(name="chk_session_status", constraint="session IN ('FN','AN','EV') AND status IN ('P','A','OD')")})
public class Attendance {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Version
    @Column(nullable=false)
    private Long version;
    @Column(name="attendance_date", nullable=false)
    private LocalDate date;
    @Enumerated(value=EnumType.STRING)
    @Column(nullable=false, length=20)
    private Session session;
    @Enumerated(value=EnumType.STRING)
    @Column(nullable=false, length=20)
    private Status status;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="teacher_id", nullable=false)
    private Teacher markedBy;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="department_id")
    private Department department;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="section_id_snapshot")
    private Section sectionSnapshot;
    @Column(nullable=false, updatable=false)
    private LocalDate createdDate;

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDate.now();
    }

    @Generated
    public static AttendanceBuilder builder() {
        return new AttendanceBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Long getVersion() {
        return this.version;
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
    public Status getStatus() {
        return this.status;
    }

    @Generated
    public Student getStudent() {
        return this.student;
    }

    @Generated
    public Teacher getMarkedBy() {
        return this.markedBy;
    }

    @Generated
    public Department getDepartment() {
        return this.department;
    }

    @Generated
    public Section getSectionSnapshot() {
        return this.sectionSnapshot;
    }

    @Generated
    public LocalDate getCreatedDate() {
        return this.createdDate;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setVersion(Long version) {
        this.version = version;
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
    public void setStatus(Status status) {
        this.status = status;
    }

    @Generated
    public void setStudent(Student student) {
        this.student = student;
    }

    @Generated
    public void setMarkedBy(Teacher markedBy) {
        this.markedBy = markedBy;
    }

    @Generated
    public void setDepartment(Department department) {
        this.department = department;
    }

    @Generated
    public void setSectionSnapshot(Section sectionSnapshot) {
        this.sectionSnapshot = sectionSnapshot;
    }

    @Generated
    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    @Generated
    public Attendance() {
    }

    @Generated
    public Attendance(Long id, Long version, LocalDate date, Session session, Status status, Student student, Teacher markedBy, Department department, Section sectionSnapshot, LocalDate createdDate) {
        this.id = id;
        this.version = version;
        this.date = date;
        this.session = session;
        this.status = status;
        this.student = student;
        this.markedBy = markedBy;
        this.department = department;
        this.sectionSnapshot = sectionSnapshot;
        this.createdDate = createdDate;
    }

    @Generated
    public static class AttendanceBuilder {
        @Generated
        private Long id;
        @Generated
        private Long version;
        @Generated
        private LocalDate date;
        @Generated
        private Session session;
        @Generated
        private Status status;
        @Generated
        private Student student;
        @Generated
        private Teacher markedBy;
        @Generated
        private Department department;
        @Generated
        private Section sectionSnapshot;
        @Generated
        private LocalDate createdDate;

        @Generated
        AttendanceBuilder() {
        }

        @Generated
        public AttendanceBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public AttendanceBuilder version(Long version) {
            this.version = version;
            return this;
        }

        @Generated
        public AttendanceBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        @Generated
        public AttendanceBuilder session(Session session) {
            this.session = session;
            return this;
        }

        @Generated
        public AttendanceBuilder status(Status status) {
            this.status = status;
            return this;
        }

        @Generated
        public AttendanceBuilder student(Student student) {
            this.student = student;
            return this;
        }

        @Generated
        public AttendanceBuilder markedBy(Teacher markedBy) {
            this.markedBy = markedBy;
            return this;
        }

        @Generated
        public AttendanceBuilder department(Department department) {
            this.department = department;
            return this;
        }

        @Generated
        public AttendanceBuilder sectionSnapshot(Section sectionSnapshot) {
            this.sectionSnapshot = sectionSnapshot;
            return this;
        }

        @Generated
        public AttendanceBuilder createdDate(LocalDate createdDate) {
            this.createdDate = createdDate;
            return this;
        }

        @Generated
        public Attendance build() {
            return new Attendance(this.id, this.version, this.date, this.session, this.status, this.student, this.markedBy, this.department, this.sectionSnapshot, this.createdDate);
        }

        @Generated
        public String toString() {
            return "Attendance.AttendanceBuilder(id=" + this.id + ", version=" + this.version + ", date=" + String.valueOf(this.date) + ", session=" + String.valueOf((Object)this.session) + ", status=" + String.valueOf((Object)this.status) + ", student=" + String.valueOf(this.student) + ", markedBy=" + String.valueOf(this.markedBy) + ", department=" + String.valueOf(this.department) + ", sectionSnapshot=" + String.valueOf(this.sectionSnapshot) + ", createdDate=" + String.valueOf(this.createdDate) + ")";
        }
    }
}
