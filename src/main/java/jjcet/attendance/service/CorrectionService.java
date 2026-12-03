package jjcet.attendance.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jjcet.attendance.dto.request.CorrectionRequestDto;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.AttendanceCorrectionRequest;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceCorrectionRequestRepository;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CorrectionService {

    private final AttendanceCorrectionRequestRepository correctionRepo;
    private final UserRepository userRepo;
    private final TeacherRepository teacherRepo;
    private final StudentRepository studentRepo;
    private final AttendanceRepository attendanceRepo;
    private final TeacherScopeResolutionService scopeResolutionService;
    private final AuditService auditService;

    @Transactional
    public AttendanceCorrectionRequest createRequest(CorrectionRequestDto dto, String username) {
        User user = userRepo.findByUserIdIgnoreCase(username)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));

        if (dto.getAttendanceRecordId() != null) {
            Attendance att = attendanceRepo.findById(dto.getAttendanceRecordId())
                    .orElseThrow(() -> new CustomException("Attendance record not found", HttpStatus.NOT_FOUND));
            if (dto.getScopeType() == null) dto.setScopeType("STUDENT");
            if (dto.getScopeId() == null) dto.setScopeId(att.getStudent().getId());
            if (dto.getTargetDate() == null) dto.setTargetDate(att.getDate());
            if (dto.getSession() == null) dto.setSession(att.getSession());
            if (dto.getOldStatus() == null) dto.setOldStatus(att.getStatus());
            if (dto.getNewStatus() == null && dto.getRequestedStatus() != null) dto.setNewStatus(dto.getRequestedStatus());
        }

        if (dto.getReason() == null || dto.getReason().trim().length() < 10) {
            throw new CustomException("Reason is required and must be at least 10 characters", HttpStatus.BAD_REQUEST);
        }

        if (dto.getScopeType() == null) dto.setScopeType("STUDENT");
        if (dto.getScopeId() == null) {
            throw new CustomException("Scope ID is required", HttpStatus.BAD_REQUEST);
        }
        if (dto.getNewStatus() == null) {
            throw new CustomException("New status is required", HttpStatus.BAD_REQUEST);
        }

        // Check scope access if teacher
        if (user.getRole() == Role.TEACHER) {
            Teacher teacher = teacherRepo.findByUserId(user.getId())
                    .orElseThrow(() -> new CustomException("Teacher profile not found", HttpStatus.FORBIDDEN));
            List<Long> resolvedSectionIds = scopeResolutionService.getResolvedSectionIds(teacher);

            if ("STUDENT".equalsIgnoreCase(dto.getScopeType())) {
                Student student = studentRepo.findById(dto.getScopeId())
                        .orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
                if (student.getSection() == null || !resolvedSectionIds.contains(student.getSection().getId())) {
                    throw new CustomException("You can only request corrections for students in your assigned scopes", HttpStatus.FORBIDDEN);
                }
            }
        }

        AttendanceCorrectionRequest req = AttendanceCorrectionRequest.builder()
                .requester(user)
                .scopeType(dto.getScopeType().toUpperCase())
                .scopeId(dto.getScopeId())
                .targetDate(dto.getTargetDate() != null ? dto.getTargetDate() : LocalDate.now())
                .session(dto.getSession() != null ? dto.getSession() : jjcet.attendance.entity.Session.FN)
                .oldStatus(dto.getOldStatus())
                .newStatus(dto.getNewStatus())
                .reason(dto.getReason().trim())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        AttendanceCorrectionRequest saved = correctionRepo.save(req);
        auditService.logAction("Correction Request Created: ID " + saved.getId() + " by " + user.getUserId() + " for " + dto.getScopeType() + " ID " + dto.getScopeId());
        return saved;
    }

    public List<AttendanceCorrectionRequest> listRequests(String statusFilter, String username) {
        User user = userRepo.findByUserIdIgnoreCase(username)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if (user.getRole() == Role.ADMIN) {
            if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
                return correctionRepo.findByStatus(statusFilter.trim().toUpperCase(), sort);
            }
            return correctionRepo.findAll(sort);
        } else {
            return correctionRepo.findByRequester(user, sort);
        }
    }

    @Transactional
    public AttendanceCorrectionRequest approveRequest(Long id, String adminUsername) {
        User admin = userRepo.findByUserIdIgnoreCase(adminUsername)
                .orElseThrow(() -> new CustomException("Admin user not found", HttpStatus.NOT_FOUND));
        if (admin.getRole() != Role.ADMIN) {
            throw new CustomException("Only administrators can approve correction requests", HttpStatus.FORBIDDEN);
        }

        AttendanceCorrectionRequest req = correctionRepo.findById(id)
                .orElseThrow(() -> new CustomException("Correction request not found", HttpStatus.NOT_FOUND));

        if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
            throw new CustomException("Request is already " + req.getStatus(), HttpStatus.BAD_REQUEST);
        }

        req.setStatus("APPROVED");
        req.setReviewer(admin);
        req.setReviewedAt(LocalDateTime.now());
        AttendanceCorrectionRequest updated = correctionRepo.save(req);

        // Apply change to actual attendance table
        applyCorrectionToAttendance(req);

        // Rule 9.4: Approval creates a new log entry showing old value, new value, who requested it, who approved it, and the reason.
        String logEntry = String.format("Correction Approved: scope=%s ID=%d date=%s session=%s old=%s new=%s requestedBy=%s approvedBy=%s reason='%s'",
                req.getScopeType(), req.getScopeId(), req.getTargetDate(), req.getSession(),
                req.getOldStatus() != null ? req.getOldStatus() : "NONE",
                req.getNewStatus(),
                req.getRequester().getFullName() != null ? req.getRequester().getFullName() : req.getRequester().getUserId(),
                admin.getFullName() != null ? admin.getFullName() : admin.getUserId(),
                req.getReason());
        auditService.logAction(logEntry);

        return updated;
    }

    @Transactional
    public AttendanceCorrectionRequest rejectRequest(Long id, String reason, String adminUsername) {
        User admin = userRepo.findByUserIdIgnoreCase(adminUsername)
                .orElseThrow(() -> new CustomException("Admin user not found", HttpStatus.NOT_FOUND));
        if (admin.getRole() != Role.ADMIN) {
            throw new CustomException("Only administrators can reject correction requests", HttpStatus.FORBIDDEN);
        }

        AttendanceCorrectionRequest req = correctionRepo.findById(id)
                .orElseThrow(() -> new CustomException("Correction request not found", HttpStatus.NOT_FOUND));

        if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
            throw new CustomException("Request is already " + req.getStatus(), HttpStatus.BAD_REQUEST);
        }

        req.setStatus("REJECTED");
        req.setReviewer(admin);
        req.setReviewedAt(LocalDateTime.now());
        req.setRejectionReason(reason);
        AttendanceCorrectionRequest updated = correctionRepo.save(req);

        auditService.logAction("Correction Rejected: ID " + id + " by " + admin.getUserId());
        return updated;
    }

    @Transactional
    public AttendanceCorrectionRequest directCorrection(CorrectionRequestDto dto, String adminUsername) {
        User admin = userRepo.findByUserIdIgnoreCase(adminUsername)
                .orElseThrow(() -> new CustomException("Admin user not found", HttpStatus.NOT_FOUND));
        if (admin.getRole() != Role.ADMIN) {
            throw new CustomException("Only administrators can perform direct corrections", HttpStatus.FORBIDDEN);
        }

        if (dto.getReason() == null || dto.getReason().trim().length() < 10) {
            throw new CustomException("Reason is required and must be at least 10 characters", HttpStatus.BAD_REQUEST);
        }

        AttendanceCorrectionRequest req = AttendanceCorrectionRequest.builder()
                .requester(admin)
                .reviewer(admin)
                .reviewedAt(LocalDateTime.now())
                .scopeType(dto.getScopeType().toUpperCase())
                .scopeId(dto.getScopeId())
                .targetDate(dto.getTargetDate())
                .session(dto.getSession())
                .oldStatus(dto.getOldStatus())
                .newStatus(dto.getNewStatus())
                .reason(dto.getReason().trim())
                .status("APPROVED")
                .createdAt(LocalDateTime.now())
                .build();

        AttendanceCorrectionRequest saved = correctionRepo.save(req);

        // Apply change to actual attendance table
        applyCorrectionToAttendance(saved);

        String logEntry = String.format("Admin Direct Correction: scope=%s ID=%d date=%s session=%s old=%s new=%s by=%s reason='%s'",
                req.getScopeType(), req.getScopeId(), req.getTargetDate(), req.getSession(),
                req.getOldStatus() != null ? req.getOldStatus() : "NONE",
                req.getNewStatus(),
                admin.getFullName() != null ? admin.getFullName() : admin.getUserId(),
                req.getReason());
        auditService.logAction(logEntry);

        return saved;
    }

    private void applyCorrectionToAttendance(AttendanceCorrectionRequest req) {
        if ("STUDENT".equalsIgnoreCase(req.getScopeType())) {
            Student student = studentRepo.findById(req.getScopeId())
                    .orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
            Optional<Attendance> existingOpt = attendanceRepo.findByStudentAndDateAndSession(student, req.getTargetDate(), req.getSession());
            if (existingOpt.isPresent()) {
                Attendance att = existingOpt.get();
                att.setStatus(req.getNewStatus());
                attendanceRepo.save(att);
            } else {
                Attendance att = Attendance.builder()
                        .student(student)
                        .date(req.getTargetDate())
                        .session(req.getSession())
                        .status(req.getNewStatus())
                        .department(student.getDepartment())
                        .sectionSnapshot(student.getSection())
                        .build();
                attendanceRepo.save(att);
            }
        }
    }
}
