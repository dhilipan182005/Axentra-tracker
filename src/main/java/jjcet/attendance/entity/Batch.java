/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.Table
 *  jakarta.persistence.UniqueConstraint
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.Generated;

@Entity
@Table(name="batches", uniqueConstraints={@UniqueConstraint(name="uk_batch_name_year", columnNames={"batch_name", "batch_year"})})
public class Batch {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="batch_name", nullable=false, length=50)
    private String name;
    @Column(name="batch_year")
    private Integer batchYear;
    @Column(name="note", length=500)
    private String note;
    @Column(nullable=false)
    private boolean active;
    @Column(nullable=false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    @Generated
    private static boolean $default$active() {
        return false;
    }

    @Generated
    public static BatchBuilder builder() {
        return new BatchBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public Integer getBatchYear() {
        return this.batchYear;
    }

    @Generated
    public String getNote() {
        return this.note;
    }

    @Generated
    public boolean isActive() {
        return this.active;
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
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setBatchYear(Integer batchYear) {
        this.batchYear = batchYear;
    }

    @Generated
    public void setNote(String note) {
        this.note = note;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Generated
    public Batch() {
        this.active = Batch.$default$active();
    }

    @Generated
    public Batch(Long id, String name, Integer batchYear, String note, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.batchYear = batchYear;
        this.note = note;
        this.active = active;
        this.createdAt = createdAt;
    }

    @Generated
    public static class BatchBuilder {
        @Generated
        private Long id;
        @Generated
        private String name;
        @Generated
        private Integer batchYear;
        @Generated
        private String note;
        @Generated
        private boolean active$set;
        @Generated
        private boolean active$value;
        @Generated
        private LocalDateTime createdAt;

        @Generated
        BatchBuilder() {
        }

        @Generated
        public BatchBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public BatchBuilder name(String name) {
            this.name = name;
            return this;
        }

        @Generated
        public BatchBuilder batchYear(Integer batchYear) {
            this.batchYear = batchYear;
            return this;
        }

        @Generated
        public BatchBuilder note(String note) {
            this.note = note;
            return this;
        }

        @Generated
        public BatchBuilder active(boolean active) {
            this.active$value = active;
            this.active$set = true;
            return this;
        }

        @Generated
        public BatchBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public Batch build() {
            boolean active$value = this.active$value;
            if (!this.active$set) {
                active$value = Batch.$default$active();
            }
            return new Batch(this.id, this.name, this.batchYear, this.note, active$value, this.createdAt);
        }

        @Generated
        public String toString() {
            return "Batch.BatchBuilder(id=" + this.id + ", name=" + this.name + ", batchYear=" + this.batchYear + ", note=" + this.note + ", active$value=" + this.active$value + ", createdAt=" + String.valueOf(this.createdAt) + ")";
        }
    }
}
