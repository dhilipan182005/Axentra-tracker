package jjcet.attendance.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jjcet.attendance.dto.request.CorrectionRequestDto;
import jjcet.attendance.entity.AdminPermission;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.AttendanceCorrectionRequest;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.StudentBatch;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceCorrectionRequestRepository;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.CoAdminPermissionRepository;
import jjcet.attendance.repository.StudentBatchRepository;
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
    private final StudentBatchRepository studentBatchRepo;
    private final AttendanceRepository attendanceRepo;
    private final TeacherScopeResolutionService scopeResolutionService;
    private final CoAdminPermissionRepository coAdminPermissionRepo;
    private final CoAdminScopeService coAdminScopeService;
    private final AuditService auditService;

    private boolean canApproveCorrections(User user) {
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (user.getRole() == Role.CO_ADMIN) {
            return this.coAdminPermissionRepo.findByUserId(user.getId()).stream()
                    .anyMatch(p -> p.getPermissionKey() == AdminPermission.APPROVE_CORRECTIONS);
        }
        return false;
    }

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

        if (dto.getScopeType() == null || dto.getScopeType().isBlank()) dto.setScopeType("STUDENT");
        if (dto.getScopeId() == null) {
            throw new CustomException("Scope ID is required", HttpStatus.BAD_REQUEST);
        }
        if (dto.getNewStatus() == null) {
            throw new CustomException("New status is required", HttpStatus.BAD_REQUEST);
        }

        if (user.getRole() == Role.USER || (user.getRole() == Role.CO_ADMIN && !canApproveCorrections(user))) {
            Teacher teacher = teacherRepo.findByUserId(user.getId())
                    .orElseThrow(() -> new CustomException("Teacher/Operator profile not found", HttpStatus.FORBIDDEN));
            List<Long> resolvedSectionIds = scopeResolutionService.getResolvedSectionIds(teacher);

            if ("STUDENT".equalsIgnoreCase(dto.getScopeType())) {
                Student student = studentRepo.findById(dto.getScopeId())
                        .orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
                if (student.getSection() == null || !resolvedSectionIds.contains(student.getSection().getId())) {
                    throw new CustomException("You can only request corrections for members in your assigned scopes", HttpStatus.FORBIDDEN);
                }
            }
        }

        AttendanceCorrectionRequest req = AttendanceCorrectionRequest.builder()
                .requester(user)
                .scopeType(dto.getScopeType().trim().toUpperCase())
                .scopeId(dto.getScopeId())
                .targetDate(dto.getTargetDate() != null ? dto.getTargetDate() : LocalDate.now())
                .session(dto.getSession() != null ? dto.getSession() : Session.FN)
                .oldStatus(dto.getOldStatus())
                .newStatus(dto.getNewStatus())
                .reason(dto.getReason().trim())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        AttendanceCorrectionRequest saved = correctionRepo.save(req);
        auditService.logAction("Correction Request Created: ID " + saved.getId() + " by " + user.getUserId() + " for " + saved.getScopeType() + " ID " + saved.getScopeId());
        return saved;
    }

    public List<AttendanceCorrectionRequest> listRequests(String statusFilter, String username) {
        User user = userRepo.findByUserIdIgnoreCase(username)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if (canApproveCorrections(user)) {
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
        User reviewer = userRepo.findByUserIdIgnoreCase(adminUsername)
                .orElseThrow(() -> new CustomException("Reviewer user not found", HttpStatus.NOT_FOUND));
        if (!canApproveCorrections(reviewer)) {
            throw new CustomException("You do not have permission to approve correction requests", HttpStatus.FORBIDDEN);
        }

        AttendanceCorrectionRequest req = correctionRepo.findById(id)
                .orElseThrow(() -> new CustomException("Correction request not found", HttpStatus.NOT_FOUND));

        if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
            throw new CustomException("Request is already " + req.getStatus(), HttpStatus.BAD_REQUEST);
        }

        enforceCoAdminScope(reviewer, req.getScopeType(), req.getScopeId());

        req.setStatus("APPROVED");
        req.setReviewer(reviewer);
        req.setReviewedAt(LocalDateTime.now());
        AttendanceCorrectionRequest updated = correctionRepo.save(req);

        applyCorrectionToAttendance(updated, reviewer);

        String logEntry = String.format("Correction Approved: scope=%s ID=%d date=%s session=%s old=%s new=%s requestedBy=%s approvedBy=%s reason='%s'",
                req.getScopeType(), req.getScopeId(), req.getTargetDate(), req.getSession(),
                req.getOldStatus() != null ? req.getOldStatus() : "NONE",
                req.getNewStatus(),
                req.getRequester().getFullName() != null ? req.getRequester().getFullName() : req.getRequester().getUserId(),
                reviewer.getFullName() != null ? reviewer.getFullName() : reviewer.getUserId(),
                req.getReason());
        auditService.logAction(logEntry);

        return updated;
    }

    @Transactional
    public AttendanceCorrectionRequest rejectRequest(Long id, String reason, String adminUsername) {
        User reviewer = userRepo.findByUserIdIgnoreCase(adminUsername)
                .orElseThrow(() -> new CustomException("Reviewer user not found", HttpStatus.NOT_FOUND));
        if (!canApproveCorrections(reviewer)) {
            throw new CustomException("You do not have permission to reject correction requests", HttpStatus.FORBIDDEN);
        }

        AttendanceCorrectionRequest req = correctionRepo.findById(id)
                .orElseThrow(() -> new CustomException("Correction request not found", HttpStatus.NOT_FOUND));

        if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
            throw new CustomException("Request is already " + req.getStatus(), HttpStatus.BAD_REQUEST);
        }

        enforceCoAdminScope(reviewer, req.getScopeType(), req.getScopeId());

        req.setStatus("REJECTED");
        req.setReviewer(reviewer);
        req.setReviewedAt(LocalDateTime.now());
        req.setRejectionReason(reason);
        AttendanceCorrectionRequest updated = correctionRepo.save(req);

        auditService.logAction("Correction Rejected: ID " + id + " by " + reviewer.getUserId());
        return updated;
    }

    @Transactional
    public AttendanceCorrectionRequest directCorrection(CorrectionRequestDto dto, String adminUsername) {
        User reviewer = userRepo.findByUserIdIgnoreCase(adminUsername)
                .orElseThrow(() -> new CustomException("Admin user not found", HttpStatus.NOT_FOUND));
        if (!canApproveCorrections(reviewer)) {
            throw new CustomException("You do not have permission to perform direct corrections", HttpStatus.FORBIDDEN);
        }

        if (dto.getReason() == null || dto.getReason().trim().length() < 10) {
            throw new CustomException("Reason is required and must be at least 10 characters", HttpStatus.BAD_REQUEST);
        }
        String scopeType = (dto.getScopeType() != null && !dto.getScopeType().isBlank())
                ? dto.getScopeType().trim().toUpperCase()
                : "STUDENT";
        if (dto.getScopeId() == null) {
            throw new CustomException("Scope ID is required", HttpStatus.BAD_REQUEST);
        }
        if (dto.getNewStatus() == null) {
            throw new CustomException("New status is required", HttpStatus.BAD_REQUEST);
        }

        enforceCoAdminScope(reviewer, scopeType, dto.getScopeId());

        AttendanceCorrectionRequest req = AttendanceCorrectionRequest.builder()
                .requester(reviewer)
                .reviewer(reviewer)
                .reviewedAt(LocalDateTime.now())
                .scopeType(scopeType)
                .scopeId(dto.getScopeId())
                .targetDate(dto.getTargetDate() != null ? dto.getTargetDate() : LocalDate.now())
                .session(dto.getSession() != null ? dto.getSession() : Session.FN)
                .oldStatus(dto.getOldStatus())
                .newStatus(dto.getNewStatus())
                .reason(dto.getReason().trim())
                .status("APPROVED")
                .createdAt(LocalDateTime.now())
                .build();

        AttendanceCorrectionRequest saved = correctionRepo.save(req);

        applyCorrectionToAttendance(saved, reviewer);

        String logEntry = String.format("Admin Direct Correction: scope=%s ID=%d date=%s session=%s old=%s new=%s by=%s reason='%s'",
                req.getScopeType(), req.getScopeId(), req.getTargetDate(), req.getSession(),
                req.getOldStatus() != null ? req.getOldStatus() : "NONE",
                req.getNewStatus(),
                reviewer.getFullName() != null ? reviewer.getFullName() : reviewer.getUserId(),
                req.getReason());
        auditService.logAction(logEntry);

        return saved;
    }

    private void enforceCoAdminScope(User reviewer, String scopeType, Long scopeId) {
        if (reviewer.getRole() != Role.CO_ADMIN) {
            return;
        }
        if ("STUDENT".equalsIgnoreCase(scopeType)) {
            Student st = studentRepo.findById(scopeId)
                    .orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
            coAdminScopeService.assertStudentAccess(st);
        } else if ("BATCH".equalsIgnoreCase(scopeType)) {
            coAdminScopeService.assertBatchAccess(scopeId);
        } else if ("SECTION".equalsIgnoreCase(scopeType)) {
            CoAdminScopeService.ResolvedAdminScope scope = coAdminScopeService.resolveScope(reviewer);
            if (!scope.unrestricted && !scope.sectionIds.contains(scopeId)) {
                throw new CustomException("Access denied: section is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
            }
        }
    }

    private Teacher resolveMarkingTeacher(AttendanceCorrectionRequest req, User reviewer) {
        if (req.getRequester() != null) {
            Optional<Teacher> reqTeacher = teacherRepo.findByUserId(req.getRequester().getId());
            if (reqTeacher.isPresent()) return reqTeacher.get();
        }
        if (reviewer != null) {
            Optional<Teacher> revTeacher = teacherRepo.findByUserId(reviewer.getId());
            if (revTeacher.isPresent()) return revTeacher.get();
        }
        return teacherRepo.findAll().stream().findFirst()
                .orElseThrow(() -> new CustomException("No teacher/operator record available to attribute attendance correction.", HttpStatus.INTERNAL_SERVER_ERROR));
    }

    private void applyCorrectionToAttendance(AttendanceCorrectionRequest req, User reviewer) {
        Teacher markingTeacher = resolveMarkingTeacher(req, reviewer);
        if ("STUDENT".equalsIgnoreCase(req.getScopeType())) {
            Student student = studentRepo.findById(req.getScopeId())
                    .orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
            upsertAttendanceForStudent(student, req, markingTeacher);
        } else if ("SECTION".equalsIgnoreCase(req.getScopeType())) {
            List<Student> students = studentRepo.findByActiveTrue().stream()
                    .filter(s -> s.getSection() != null && s.getSection().getId().equals(req.getScopeId()))
                    .toList();
            for (Student student : students) {
                upsertAttendanceForStudent(student, req, markingTeacher);
            }
        } else if ("BATCH".equalsIgnoreCase(req.getScopeType())) {
            List<StudentBatch> sbs = studentBatchRepo.findByBatchId(req.getScopeId());
            for (StudentBatch sb : sbs) {
                if (sb.getStudent() != null && sb.getStudent().isActive()) {
                    upsertAttendanceForStudent(sb.getStudent(), req, markingTeacher);
                }
            }
        }
    }

    private void upsertAttendanceForStudent(Student student, AttendanceCorrectionRequest req, Teacher markingTeacher) {
        Optional<Attendance> existingOpt = attendanceRepo.findByStudentAndDateAndSession(student, req.getTargetDate(), req.getSession());
        if (existingOpt.isPresent()) {
            Attendance att = existingOpt.get();
            att.setStatus(req.getNewStatus());
            att.setMarkedBy(markingTeacher);
            attendanceRepo.save(att);
        } else {
            Attendance att = Attendance.builder()
                    .student(student)
                    .markedBy(markingTeacher)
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
