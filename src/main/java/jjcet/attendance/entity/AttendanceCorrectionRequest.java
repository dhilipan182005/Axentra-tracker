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
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="attendance_correction_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceCorrectionRequest {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="requester_id", nullable=false)
    private User requester;

    @Column(name="scope_type", nullable=false, length=20)
    private String scopeType; // STUDENT, BATCH, DEPARTMENT

    @Column(name="scope_id", nullable=false)
    private Long scopeId;

    @Column(name="target_date", nullable=false)
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(name="session", nullable=false, length=10)
    private Session session;

    @Enumerated(EnumType.STRING)
    @Column(name="old_status", length=20)
    private Status oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name="new_status", nullable=false, length=20)
    private Status newStatus;

    @Column(name="reason", nullable=false, length=500)
    private String reason;

    @Column(name="status", nullable=false, length=20)
    @Builder.Default
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="reviewer_id")
    private User reviewer;

    @Column(name="reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name="rejection_reason", length=500)
    private String rejectionReason;

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = "PENDING";
        }
    }
}
