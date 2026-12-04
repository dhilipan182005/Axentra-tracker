package jjcet.attendance.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "students", uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_register", columnNames = {"register_number"})
}, indexes = {
        @Index(name = "idx_register_number", columnList = "register_number"),
        @Index(name = "idx_student_dept", columnList = "department_id")
})
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "student_name", nullable = false)
    private String studentName;

    @Column(name = "hosteller", nullable = false)
    @Builder.Default
    private boolean hosteller = false;

    @NotBlank
    @Column(name = "register_number", nullable = false, unique = true, length = 50)
    private String registerNumber;

    @Column(name = "gender", length = 10)
    private String gender;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @NotNull
    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "section_id")
    private Section section;

    @Column(name = "evening_class_enabled", nullable = false)
    @Builder.Default
    private Boolean eveningClassEnabled = false;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    @JsonIgnore
    private Organization organization;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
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
}
