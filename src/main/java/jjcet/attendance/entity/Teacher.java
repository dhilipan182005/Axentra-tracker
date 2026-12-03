/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonIgnoreProperties
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.FetchType
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.Index
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  jakarta.persistence.OneToOne
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.PreUpdate
 *  jakarta.persistence.Table
 *  jakarta.persistence.UniqueConstraint
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.User;
import lombok.Generated;

@Entity
@Table(name="teachers", uniqueConstraints={@UniqueConstraint(name="uk_teacher_employee", columnNames={"employee_id"})}, indexes={@Index(name="idx_teacher_employee", columnList="employee_id")})
@JsonIgnoreProperties(value={"hibernateLazyInitializer", "handler"})
public class Teacher {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch=FetchType.EAGER, optional=false)
    @JoinColumn(name="user_id", nullable=false, unique=true)
    private User user;
    @Column(name="employee_id", nullable=false, unique=true, length=50)
    private String employeeId;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="department_id")
    private Department department;
    @Column(name="full_name", length=100)
    private String fullName;
    @Column(name="email", length=100)
    private String email;
    @Column(name="access_type", length=50)
    private String accessType;
    @Column(name="gender", length=10)
    private String gender;
    @Column(name="designation", length=100)
    private String designation;
    @Column(name="active", nullable=false)
    private boolean active;

    @PrePersist
    @PreUpdate
    private void normalize() {
        if (this.employeeId != null) {
            this.employeeId = this.employeeId.trim().toUpperCase();
        }
        if (this.fullName != null) {
            this.fullName = this.fullName.trim().toUpperCase();
        }
        if (this.accessType != null) {
            this.accessType = this.accessType.trim().toUpperCase();
        }
        if (this.gender != null) {
            this.gender = this.gender.trim().toUpperCase();
        }
    }

    @Generated
    private static boolean $default$active() {
        return true;
    }

    @Generated
    public static TeacherBuilder builder() {
        return new TeacherBuilder();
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
    public String getEmployeeId() {
        return this.employeeId;
    }

    @Generated
    public Department getDepartment() {
        return this.department;
    }

    @Generated
    public String getFullName() {
        return this.fullName;
    }

    @Generated
    public String getEmail() {
        return this.email;
    }

    @Generated
    public String getAccessType() {
        return this.accessType;
    }

    @Generated
    public String getGender() {
        return this.gender;
    }

    @Generated
    public String getDesignation() {
        return this.designation;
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
    public void setUser(User user) {
        this.user = user;
    }

    @Generated
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    @Generated
    public void setDepartment(Department department) {
        this.department = department;
    }

    @Generated
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    @Generated
    public void setEmail(String email) {
        this.email = email;
    }

    @Generated
    public void setAccessType(String accessType) {
        this.accessType = accessType;
    }

    @Generated
    public void setGender(String gender) {
        this.gender = gender;
    }

    @Generated
    public void setDesignation(String designation) {
        this.designation = designation;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public Teacher() {
        this.active = Teacher.$default$active();
    }

    @Generated
    public Teacher(Long id, User user, String employeeId, Department department, String fullName, String email, String accessType, String gender, String designation, boolean active) {
        this.id = id;
        this.user = user;
        this.employeeId = employeeId;
        this.department = department;
        this.fullName = fullName;
        this.email = email;
        this.accessType = accessType;
        this.gender = gender;
        this.designation = designation;
        this.active = active;
    }

    @Generated
    public static class TeacherBuilder {
        @Generated
        private Long id;
        @Generated
        private User user;
        @Generated
        private String employeeId;
        @Generated
        private Department department;
        @Generated
        private String fullName;
        @Generated
        private String email;
        @Generated
        private String accessType;
        @Generated
        private String gender;
        @Generated
        private String designation;
        @Generated
        private boolean active$set;
        @Generated
        private boolean active$value;

        @Generated
        TeacherBuilder() {
        }

        @Generated
        public TeacherBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public TeacherBuilder user(User user) {
            this.user = user;
            return this;
        }

        @Generated
        public TeacherBuilder employeeId(String employeeId) {
            this.employeeId = employeeId;
            return this;
        }

        @Generated
        public TeacherBuilder department(Department department) {
            this.department = department;
            return this;
        }

        @Generated
        public TeacherBuilder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        @Generated
        public TeacherBuilder email(String email) {
            this.email = email;
            return this;
        }

        @Generated
        public TeacherBuilder accessType(String accessType) {
            this.accessType = accessType;
            return this;
        }

        @Generated
        public TeacherBuilder gender(String gender) {
            this.gender = gender;
            return this;
        }

        @Generated
        public TeacherBuilder designation(String designation) {
            this.designation = designation;
            return this;
        }

        @Generated
        public TeacherBuilder active(boolean active) {
            this.active$value = active;
            this.active$set = true;
            return this;
        }

        @Generated
        public Teacher build() {
            boolean active$value = this.active$value;
            if (!this.active$set) {
                active$value = Teacher.$default$active();
            }
            return new Teacher(this.id, this.user, this.employeeId, this.department, this.fullName, this.email, this.accessType, this.gender, this.designation, active$value);
        }

        @Generated
        public String toString() {
            return "Teacher.TeacherBuilder(id=" + this.id + ", user=" + String.valueOf(this.user) + ", employeeId=" + this.employeeId + ", department=" + String.valueOf(this.department) + ", fullName=" + this.fullName + ", email=" + this.email + ", accessType=" + this.accessType + ", gender=" + this.gender + ", designation=" + this.designation + ", active$value=" + this.active$value + ")";
        }
    }
}
