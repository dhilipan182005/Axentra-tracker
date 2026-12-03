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
import lombok.Generated;

@Entity
@Table(name="departments")
public class Department {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="department_name", nullable=false, unique=true, length=50)
    private String name;
    @Column(name="department_code", length=10)
    private String departmentCode;
    @Column(nullable=false)
    private boolean active;

    @Generated
    private static boolean $default$active() {
        return false;
    }

    @Generated
    public static DepartmentBuilder builder() {
        return new DepartmentBuilder();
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
    public String getDepartmentCode() {
        return this.departmentCode;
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
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public Department() {
        this.active = Department.$default$active();
    }

    @Generated
    public Department(Long id, String name, String departmentCode, boolean active) {
        this.id = id;
        this.name = name;
        this.departmentCode = departmentCode;
        this.active = active;
    }

    @Generated
    public static class DepartmentBuilder {
        @Generated
        private Long id;
        @Generated
        private String name;
        @Generated
        private String departmentCode;
        @Generated
        private boolean active$set;
        @Generated
        private boolean active$value;

        @Generated
        DepartmentBuilder() {
        }

        @Generated
        public DepartmentBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public DepartmentBuilder name(String name) {
            this.name = name;
            return this;
        }

        @Generated
        public DepartmentBuilder departmentCode(String departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        @Generated
        public DepartmentBuilder active(boolean active) {
            this.active$value = active;
            this.active$set = true;
            return this;
        }

        @Generated
        public Department build() {
            boolean active$value = this.active$value;
            if (!this.active$set) {
                active$value = Department.$default$active();
            }
            return new Department(this.id, this.name, this.departmentCode, active$value);
        }

        @Generated
        public String toString() {
            return "Department.DepartmentBuilder(id=" + this.id + ", name=" + this.name + ", departmentCode=" + this.departmentCode + ", active$value=" + this.active$value + ")";
        }
    }
}
