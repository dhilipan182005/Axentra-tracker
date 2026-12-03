/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Entity
 *  jakarta.persistence.FetchType
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.Table
 *  jakarta.persistence.UniqueConstraint
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.Student;
import lombok.Generated;

@Entity
@Table(name="student_batch", uniqueConstraints={@UniqueConstraint(name="uk_student_batch", columnNames={"student_id", "batch_id"})})
public class StudentBatch {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="batch_id", nullable=false)
    private Batch batch;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @Generated
    public static StudentBatchBuilder builder() {
        return new StudentBatchBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Student getStudent() {
        return this.student;
    }

    @Generated
    public Batch getBatch() {
        return this.batch;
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
    public void setStudent(Student student) {
        this.student = student;
    }

    @Generated
    public void setBatch(Batch batch) {
        this.batch = batch;
    }

    @Generated
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Generated
    public StudentBatch() {
    }

    @Generated
    public StudentBatch(Long id, Student student, Batch batch, LocalDateTime createdAt) {
        this.id = id;
        this.student = student;
        this.batch = batch;
        this.createdAt = createdAt;
    }

    @Generated
    public static class StudentBatchBuilder {
        @Generated
        private Long id;
        @Generated
        private Student student;
        @Generated
        private Batch batch;
        @Generated
        private LocalDateTime createdAt;

        @Generated
        StudentBatchBuilder() {
        }

        @Generated
        public StudentBatchBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public StudentBatchBuilder student(Student student) {
            this.student = student;
            return this;
        }

        @Generated
        public StudentBatchBuilder batch(Batch batch) {
            this.batch = batch;
            return this;
        }

        @Generated
        public StudentBatchBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public StudentBatch build() {
            return new StudentBatch(this.id, this.student, this.batch, this.createdAt);
        }

        @Generated
        public String toString() {
            return "StudentBatch.StudentBatchBuilder(id=" + this.id + ", student=" + String.valueOf(this.student) + ", batch=" + String.valueOf(this.batch) + ", createdAt=" + String.valueOf(this.createdAt) + ")";
        }
    }
}
