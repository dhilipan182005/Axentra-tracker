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
 *  jakarta.persistence.PreUpdate
 *  jakarta.persistence.Table
 *  jakarta.persistence.UniqueConstraint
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import jjcet.attendance.entity.Department;
import lombok.Generated;

@Entity
@Table(name="sections", uniqueConstraints={@UniqueConstraint(name="uk_section_name_dept", columnNames={"section_name", "department_id"})})
public class Section {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="section_name", nullable=false)
    private String sectionName;
    @ManyToOne(fetch=FetchType.EAGER, optional=false)
    @JoinColumn(name="department_id", nullable=false)
    private Department department;
    @Column(name="active", nullable=false)
    private boolean active;
    @Column(name="created_at", nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Generated
    private static boolean $default$active() {
        return true;
    }

    @Generated
    public static SectionBuilder builder() {
        return new SectionBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getSectionName() {
        return this.sectionName;
    }

    @Generated
    public Department getDepartment() {
        return this.department;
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
    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    @Generated
    public void setDepartment(Department department) {
        this.department = department;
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
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Generated
    public Section() {
        this.active = Section.$default$active();
    }

    @Generated
    public Section(Long id, String sectionName, Department department, boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.sectionName = sectionName;
        this.department = department;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @Generated
    public static class SectionBuilder {
        @Generated
        private Long id;
        @Generated
        private String sectionName;
        @Generated
        private Department department;
        @Generated
        private boolean active$set;
        @Generated
        private boolean active$value;
        @Generated
        private LocalDateTime createdAt;
        @Generated
        private LocalDateTime updatedAt;

        @Generated
        SectionBuilder() {
        }

        @Generated
        public SectionBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public SectionBuilder sectionName(String sectionName) {
            this.sectionName = sectionName;
            return this;
        }

        @Generated
        public SectionBuilder department(Department department) {
            this.department = department;
            return this;
        }

        @Generated
        public SectionBuilder active(boolean active) {
            this.active$value = active;
            this.active$set = true;
            return this;
        }

        @Generated
        public SectionBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public SectionBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        @Generated
        public Section build() {
            boolean active$value = this.active$value;
            if (!this.active$set) {
                active$value = Section.$default$active();
            }
            return new Section(this.id, this.sectionName, this.department, active$value, this.createdAt, this.updatedAt);
        }

        @Generated
        public String toString() {
            return "Section.SectionBuilder(id=" + this.id + ", sectionName=" + this.sectionName + ", department=" + String.valueOf(this.department) + ", active$value=" + this.active$value + ", createdAt=" + String.valueOf(this.createdAt) + ", updatedAt=" + String.valueOf(this.updatedAt) + ")";
        }
    }
}
