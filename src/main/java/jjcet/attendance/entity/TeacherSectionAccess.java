package jjcet.attendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="teacher_section_access", uniqueConstraints={@UniqueConstraint(name="uk_teacher_scope", columnNames={"teacher_id", "scope_type", "scope_id"})})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherSectionAccess {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="teacher_id", nullable=false)
    private Teacher teacher;

    @Enumerated(EnumType.STRING)
    @Column(name="scope_type", nullable=false)
    @Builder.Default
    private ScopeType scopeType = ScopeType.SECTION;

    @Column(name="scope_id", nullable=false)
    private Long scopeId;

    @ManyToOne(fetch=FetchType.LAZY, optional=true)
    @JoinColumn(name="section_id", nullable=true)
    private Section section;

    @PrePersist
    @PreUpdate
    public void ensureScopeConsistency() {
        if (this.scopeType == null) {
            this.scopeType = ScopeType.SECTION;
        }
        if (this.scopeId == null && this.section != null) {
            this.scopeId = this.section.getId();
        }
    }
}
