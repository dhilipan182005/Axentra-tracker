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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.Department;
import lombok.Generated;

@Entity
@Table(name="batch_department", uniqueConstraints={@UniqueConstraint(name="uk_batch_department", columnNames={"batch_id", "department_id"})})
public class BatchDepartment {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="batch_id", nullable=false)
    private Batch batch;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="department_id", nullable=false)
    private Department department;

    @Generated
    public static BatchDepartmentBuilder builder() {
        return new BatchDepartmentBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Batch getBatch() {
        return this.batch;
    }

    @Generated
    public Department getDepartment() {
        return this.department;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setBatch(Batch batch) {
        this.batch = batch;
    }

    @Generated
    public void setDepartment(Department department) {
        this.department = department;
    }

    @Generated
    public BatchDepartment() {
    }

    @Generated
    public BatchDepartment(Long id, Batch batch, Department department) {
        this.id = id;
        this.batch = batch;
        this.department = department;
    }

    @Generated
    public static class BatchDepartmentBuilder {
        @Generated
        private Long id;
        @Generated
        private Batch batch;
        @Generated
        private Department department;

        @Generated
        BatchDepartmentBuilder() {
        }

        @Generated
        public BatchDepartmentBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public BatchDepartmentBuilder batch(Batch batch) {
            this.batch = batch;
            return this;
        }

        @Generated
        public BatchDepartmentBuilder department(Department department) {
            this.department = department;
            return this;
        }

        @Generated
        public BatchDepartment build() {
            return new BatchDepartment(this.id, this.batch, this.department);
        }

        @Generated
        public String toString() {
            return "BatchDepartment.BatchDepartmentBuilder(id=" + this.id + ", batch=" + String.valueOf(this.batch) + ", department=" + String.valueOf(this.department) + ")";
        }
    }
}
