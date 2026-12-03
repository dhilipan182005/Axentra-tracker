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
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.PreUpdate
 *  jakarta.persistence.Table
 *  jakarta.persistence.UniqueConstraint
 *  jakarta.validation.constraints.NotBlank
 *  jakarta.validation.constraints.NotNull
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Section;
import lombok.Generated;

@Entity
@Table(name="students", uniqueConstraints={@UniqueConstraint(name="uk_student_register", columnNames={"register_number"})}, indexes={@Index(name="idx_register_number", columnList="register_number"), @Index(name="idx_student_dept", columnList="department_id")})
@JsonIgnoreProperties(value={"hibernateLazyInitializer", "handler"})
public class Student {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    @Column(name="student_name", nullable=false)
    private String studentName;
    @Column(name="hosteller", nullable=false)
    private boolean hosteller;
    @NotBlank
    @Column(name="register_number", nullable=false, unique=true, length=50)
    private String registerNumber;
    @Column(name="gender", length=10)
    private String gender;
    @ManyToOne(fetch=FetchType.EAGER, optional=false)
    @JoinColumn(name="department_id", nullable=false)
    private Department department;
    @NotNull
    @Column(name="academic_year", nullable=false)
    private Integer academicYear;
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="section_id")
    private Section section;
    @Column(name="evening_class_enabled", nullable=false)
    private Boolean eveningClassEnabled;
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
        if (this.studentName != null) {
            this.studentName = this.studentName.trim().toUpperCase();
        }
        if (this.registerNumber != null) {
            this.registerNumber = this.registerNumber.trim().toUpperCase();
        }
        if (this.gender != null) {
            this.gender = this.gender.trim().toUpperCase();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.studentName != null) {
            this.studentName = this.studentName.trim().toUpperCase();
        }
        if (this.registerNumber != null) {
            this.registerNumber = this.registerNumber.trim().toUpperCase();
        }
        if (this.gender != null) {
            this.gender = this.gender.trim().toUpperCase();
        }
    }

    public boolean isSameDepartmentAndYear(String dept, Integer yr) {
        return this.department.getName().equalsIgnoreCase(dept) && this.academicYear.equals(yr);
    }

    public String getType() {
        return this.hosteller ? "HOSTEL" : "DAY_SCHOLAR";
    }

    @Generated
    private static boolean $default$hosteller() {
        return false;
    }

    @Generated
    private static Boolean $default$eveningClassEnabled() {
        return false;
    }

    @Generated
    private static boolean $default$active() {
        return true;
    }

    @Generated
    public static StudentBuilder builder() {
        return new StudentBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getStudentName() {
        return this.studentName;
    }

    @Generated
    public boolean isHosteller() {
        return this.hosteller;
    }

    @Generated
    public String getRegisterNumber() {
        return this.registerNumber;
    }

    @Generated
    public String getGender() {
        return this.gender;
    }

    @Generated
    public Department getDepartment() {
        return this.department;
    }

    @Generated
    public Integer getAcademicYear() {
        return this.academicYear;
    }

    @Generated
    public Section getSection() {
        return this.section;
    }

    @Generated
    public Boolean getEveningClassEnabled() {
        return this.eveningClassEnabled;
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
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    @Generated
    public void setHosteller(boolean hosteller) {
        this.hosteller = hosteller;
    }

    @Generated
    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    @Generated
    public void setGender(String gender) {
        this.gender = gender;
    }

    @Generated
    public void setDepartment(Department department) {
        this.department = department;
    }

    @Generated
    public void setAcademicYear(Integer academicYear) {
        this.academicYear = academicYear;
    }

    @Generated
    public void setSection(Section section) {
        this.section = section;
    }

    @Generated
    public void setEveningClassEnabled(Boolean eveningClassEnabled) {
        this.eveningClassEnabled = eveningClassEnabled;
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
    public Student() {
        this.hosteller = Student.$default$hosteller();
        this.eveningClassEnabled = Student.$default$eveningClassEnabled();
        this.active = Student.$default$active();
    }

    @Generated
    public Student(Long id, String studentName, boolean hosteller, String registerNumber, String gender, Department department, Integer academicYear, Section section, Boolean eveningClassEnabled, boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.studentName = studentName;
        this.hosteller = hosteller;
        this.registerNumber = registerNumber;
        this.gender = gender;
        this.department = department;
        this.academicYear = academicYear;
        this.section = section;
        this.eveningClassEnabled = eveningClassEnabled;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @Generated
    public static class StudentBuilder {
        @Generated
        private Long id;
        @Generated
        private String studentName;
        @Generated
        private boolean hosteller$set;
        @Generated
        private boolean hosteller$value;
        @Generated
        private String registerNumber;
        @Generated
        private String gender;
        @Generated
        private Department department;
        @Generated
        private Integer academicYear;
        @Generated
        private Section section;
        @Generated
        private boolean eveningClassEnabled$set;
        @Generated
        private Boolean eveningClassEnabled$value;
        @Generated
        private boolean active$set;
        @Generated
        private boolean active$value;
        @Generated
        private LocalDateTime createdAt;
        @Generated
        private LocalDateTime updatedAt;

        @Generated
        StudentBuilder() {
        }

        @Generated
        public StudentBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public StudentBuilder studentName(String studentName) {
            this.studentName = studentName;
            return this;
        }

        @Generated
        public StudentBuilder hosteller(boolean hosteller) {
            this.hosteller$value = hosteller;
            this.hosteller$set = true;
            return this;
        }

        @Generated
        public StudentBuilder registerNumber(String registerNumber) {
            this.registerNumber = registerNumber;
            return this;
        }

        @Generated
        public StudentBuilder gender(String gender) {
            this.gender = gender;
            return this;
        }

        @Generated
        public StudentBuilder department(Department department) {
            this.department = department;
            return this;
        }

        @Generated
        public StudentBuilder academicYear(Integer academicYear) {
            this.academicYear = academicYear;
            return this;
        }

        @Generated
        public StudentBuilder section(Section section) {
            this.section = section;
            return this;
        }

        @Generated
        public StudentBuilder eveningClassEnabled(Boolean eveningClassEnabled) {
            this.eveningClassEnabled$value = eveningClassEnabled;
            this.eveningClassEnabled$set = true;
            return this;
        }

        @Generated
        public StudentBuilder active(boolean active) {
            this.active$value = active;
            this.active$set = true;
            return this;
        }

        @Generated
        public StudentBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public StudentBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        @Generated
        public Student build() {
            boolean hosteller$value = this.hosteller$value;
            if (!this.hosteller$set) {
                hosteller$value = Student.$default$hosteller();
            }
            Boolean eveningClassEnabled$value = this.eveningClassEnabled$value;
            if (!this.eveningClassEnabled$set) {
                eveningClassEnabled$value = Student.$default$eveningClassEnabled();
            }
            boolean active$value = this.active$value;
            if (!this.active$set) {
                active$value = Student.$default$active();
            }
            return new Student(this.id, this.studentName, hosteller$value, this.registerNumber, this.gender, this.department, this.academicYear, this.section, eveningClassEnabled$value, active$value, this.createdAt, this.updatedAt);
        }

        @Generated
        public String toString() {
            return "Student.StudentBuilder(id=" + this.id + ", studentName=" + this.studentName + ", hosteller$value=" + this.hosteller$value + ", registerNumber=" + this.registerNumber + ", gender=" + this.gender + ", department=" + String.valueOf(this.department) + ", academicYear=" + this.academicYear + ", section=" + String.valueOf(this.section) + ", eveningClassEnabled$value=" + this.eveningClassEnabled$value + ", active$value=" + this.active$value + ", createdAt=" + String.valueOf(this.createdAt) + ", updatedAt=" + String.valueOf(this.updatedAt) + ")";
        }
    }
}
