package jjcet.attendance.service;

import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import jjcet.attendance.dto.request.AttendanceRequest;
import jjcet.attendance.dto.request.BarcodeAttendanceRequest;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.dto.response.AttendanceSummary;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.AttendanceUnlockRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.SystemSettingRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.service.AuditService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AttendanceService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final AttendanceUnlockRepository attendanceUnlockRepository;
    private final TeacherSectionAccessRepository teacherSectionAccessRepository;
    private final AuditService auditService;
    private final SystemSettingRepository systemSettingRepository;
    private final SessionWindowService sessionWindowService;

    @org.springframework.beans.factory.annotation.Autowired
    private TeacherScopeResolutionService scopeResolutionService;

    @Transactional
    public AttendanceResponse markAttendanceWithTeacher(AttendanceRequest request) {
        log.info("Teacher marking attendance for student ID: {} for session: {}", (Object)request.getStudentId(), (Object)request.getSession());
        Student student = this.getStudent(request.getStudentId());
        Teacher teacher = this.getLoggedInTeacher();
        this.validateSessionLock(request.getSession(), student, LocalDate.now(), teacher);
        this.checkDuplicate(student, request.getSession());
        this.validateTeacherSectionScope(teacher, student);
        Attendance attendance = this.buildAttendance(student, teacher, request.getSession(), request.getStatus());
        Attendance saved = (Attendance)this.attendanceRepository.save(attendance);
        this.auditService.logAction("Attendance Marked: Student Register " + student.getRegisterNumber() + ", Session " + String.valueOf((Object)request.getSession()) + ", Status " + String.valueOf((Object)request.getStatus()));
        log.info("Attendance manually marked for student {} in session {} by teacher {}", new Object[]{student.getRegisterNumber(), request.getSession(), teacher.getEmployeeId()});
        return this.mapToResponse(saved);
    }

    @Transactional
    public List<AttendanceResponse> bulkSaveAttendance(List<AttendanceRequest> requests) {
        log.info("Teacher marking bulk attendance for {} records", (Object)requests.size());
        Teacher teacher = this.getLoggedInTeacher();
        LocalDate date = LocalDate.now();
        ArrayList<Attendance> toSave = new ArrayList<Attendance>();
        for (AttendanceRequest request : requests) {
            Student student = this.getStudent(request.getStudentId());
            this.validateSessionLock(request.getSession(), student, date, teacher);
            this.validateTeacherSectionScope(teacher, student);
            Optional<Attendance> existing = this.attendanceRepository.findByStudentAndDateAndSession(student, date, request.getSession());
            boolean demo = this.isDemoSession();
            if (existing.isPresent()) {
                Attendance att = existing.get();
                if (demo && !att.isDemoTemp()) {

                    continue;
                }
                att.setStatus(request.getStatus());
                toSave.add(att);
                continue;
            }
            toSave.add(this.buildAttendance(student, teacher, request.getSession(), request.getStatus()));
        }
        List<Attendance> savedList = this.attendanceRepository.saveAll(toSave);
        this.auditService.logAction("Bulk Attendance Marked: " + savedList.size() + " records");
        log.info("Bulk attendance marked for {} students by teacher {}", (Object)savedList.size(), (Object)teacher.getEmployeeId());
        return savedList.stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public AttendanceResponse markAttendanceByBarcode(BarcodeAttendanceRequest request) {
        log.info("Processing barcode attendance for register number: {} in session: {}", (Object)request.getRegisterNumber(), (Object)request.getSession());
        String regNumber = this.normalizeUpper(request.getRegisterNumber());
        Student student = this.studentRepository.findByRegisterNumberIgnoreCase(regNumber).orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
        Teacher teacher = this.getLoggedInTeacher();
        Session session = request.getSession();
        if (session == null && (session = this.detectActiveSession()) == null) {
            throw new CustomException("No active attendance session at this time", HttpStatus.BAD_REQUEST);
        }
        this.validateSessionLock(session, student, LocalDate.now(), teacher);
        this.validateTeacherSectionScope(teacher, student);
        this.checkDuplicate(student, session);
        Attendance attendance = this.buildAttendance(student, teacher, session, Status.P);
        Attendance saved = (Attendance)this.attendanceRepository.save(attendance);
        this.auditService.logAction("Barcode Attendance Marked: Student Register " + student.getRegisterNumber() + ", Session " + String.valueOf((Object)session) + ", Status PRESENT");
        log.info("Barcode attendance marked for student {} in session {} by teacher {}", new Object[]{student.getRegisterNumber(), session, teacher.getEmployeeId()});
        return this.mapToResponse(saved);
    }

    @Transactional
    public AttendanceResponse updateAttendance(Long id, Status newStatus) {
        log.info("Updating attendance ID: {} to status: {}", (Object)id, (Object)newStatus);
        Attendance attendance = (Attendance)this.attendanceRepository.findById(id).orElseThrow(() -> new CustomException("Attendance record not found", HttpStatus.NOT_FOUND));
        Teacher teacher = this.getLoggedInTeacher();
        Student student = attendance.getStudent();
        if (this.isDemoSession() && !attendance.isDemoTemp()) {
            throw new CustomException("Demo viewer cannot modify permanent attendance records.", HttpStatus.FORBIDDEN);
        }
        this.validateTeacherSectionScope(teacher, student);
        this.validateSessionLock(attendance.getSession(), student, attendance.getDate(), teacher);
        Status oldStatus = attendance.getStatus();
        attendance.setStatus(newStatus);
        Attendance saved = (Attendance)this.attendanceRepository.save(attendance);
        this.auditService.logAction("Attendance Updated: ID " + id + ", Student Register " + student.getRegisterNumber() + ", Status " + String.valueOf((Object)oldStatus) + " -> " + String.valueOf((Object)newStatus));
        return this.mapToResponse(saved);
    }

    @Transactional
    public void deleteAttendance(Long id) {
        log.info("Deleting attendance ID: {}", (Object)id);
        Attendance attendance = (Attendance)this.attendanceRepository.findById(id).orElseThrow(() -> new CustomException("Attendance record not found", HttpStatus.NOT_FOUND));
        Teacher teacher = this.getLoggedInTeacher();
        Student student = attendance.getStudent();
        if (this.isDemoSession() && !attendance.isDemoTemp()) {
            throw new CustomException("Demo viewer cannot modify permanent attendance records.", HttpStatus.FORBIDDEN);
        }
        this.validateTeacherSectionScope(teacher, student);
        this.validateSessionLock(attendance.getSession(), student, attendance.getDate(), teacher);
        this.attendanceRepository.delete(attendance);
        this.auditService.logAction("Attendance Deleted: ID " + id + ", Student Register " + student.getRegisterNumber() + ", Session " + String.valueOf((Object)attendance.getSession()));
    }

    public AttendanceSummary getAttendanceSummary(Long studentId) {
        log.info("Calculating attendance summary for student ID: {}", (Object)studentId);
        Student student = this.getStudent(studentId);
        long present = this.attendanceRepository.countByStudentAndStatus(student, Status.P);
        long absent = this.attendanceRepository.countByStudentAndStatus(student, Status.A);
        long onDuty = this.attendanceRepository.countByStudentAndStatus(student, Status.OD);
        return AttendanceSummary.of(present, absent, onDuty);
    }

    private Student getStudent(Long id) {
        return (Student)this.studentRepository.findById(id).orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
    }

    private Teacher getLoggedInTeacher() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = this.userRepository.findByUserIdIgnoreCase(userId).orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
        if (user.getRole() == Role.CO_ADMIN && !user.isOperatorModeEnabled()) {
            throw new CustomException("Teacher/Operator access is disabled for this Co-Admin account.", HttpStatus.FORBIDDEN);
        }
        return this.teacherRepository.findByUserId(user.getId()).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
    }

    private boolean isDemoSession() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && "demo".equalsIgnoreCase(auth.getName());
    }

    private Attendance buildAttendance(Student student, Teacher teacher, Session session, Status status) {
        return Attendance.builder()
                .student(student)
                .markedBy(teacher)
                .department(student.getDepartment())
                .sectionSnapshot(student.getSection())
                .date(LocalDate.now())
                .session(session)
                .status(status)
                .isDemoTemp(this.isDemoSession())
                .build();
    }

    private void checkDuplicate(Student student, Session session) {
        this.attendanceRepository.findByStudentAndDateAndSession(student, LocalDate.now(), session).ifPresent(a -> {
            throw new CustomException("Attendance already marked", HttpStatus.BAD_REQUEST);
        });
    }

    private void validateSessionLock(Session session, Student student, LocalDate date, Teacher teacher) {
        if (teacher != null && (teacher.getUser().getRole() == Role.ADMIN || "demo".equalsIgnoreCase(teacher.getUser().getUserId()))) {
            return;
        }
        if (session == Session.EV && !Boolean.TRUE.equals(student.getEveningClassEnabled())) {
            throw new CustomException("Student is not assigned to evening classes", HttpStatus.BAD_REQUEST);
        }
        if (!this.isSessionActive(date, session)) {
            throw new CustomException("Attendance session is locked. Admin only can unlock attendance.", HttpStatus.FORBIDDEN);
        }
    }

    private void validateTeacherSectionScope(Teacher teacher, Student student) {
        if (teacher.getUser().getRole() == Role.ADMIN) {
            return;
        }
        boolean hasAccess = false;
        if (student.getSection() != null) {
            if (this.scopeResolutionService != null) {
                hasAccess = this.scopeResolutionService.getResolvedSectionIds(teacher).contains(student.getSection().getId());
            } else {
                hasAccess = this.teacherSectionAccessRepository.existsByTeacherAndSection(teacher, student.getSection());
            }
        }
        if (!hasAccess) {
            throw new CustomException("Access denied: You are not assigned to this student's section", HttpStatus.FORBIDDEN);
        }
    }

    public boolean isSessionUnlockedByAdmin(LocalDate date, Session session) {
        return this.sessionWindowService.isSessionUnlockedByAdmin(date, session);
    }

    public boolean isSessionActive(LocalDate date, Session session) {
        return this.sessionWindowService.isSessionActive(session, LocalTime.now(), date);
    }

    public Session detectActiveSession() {
        return this.sessionWindowService.detectActiveSession(LocalTime.now(), LocalDate.now());
    }

    private String normalizeUpper(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }

    private AttendanceResponse mapToResponse(Attendance attendance) {
        return AttendanceResponse.builder().id(attendance.getId()).studentId(attendance.getStudent().getId()).registerNumber(attendance.getStudent().getRegisterNumber()).studentName(attendance.getStudent().getStudentName()).date(attendance.getDate()).session(attendance.getSession()).status(attendance.getStatus()).markedBy(attendance.getMarkedBy().getUser().getFullName()).message(String.valueOf((Object)attendance.getStatus()) + " marked for " + String.valueOf((Object)attendance.getSession())).build();
    }

    public AttendanceService(StudentRepository studentRepository, TeacherRepository teacherRepository, AttendanceRepository attendanceRepository, UserRepository userRepository, AttendanceUnlockRepository attendanceUnlockRepository, TeacherSectionAccessRepository teacherSectionAccessRepository, AuditService auditService, SystemSettingRepository systemSettingRepository, SessionWindowService sessionWindowService) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.attendanceUnlockRepository = attendanceUnlockRepository;
        this.teacherSectionAccessRepository = teacherSectionAccessRepository;
        this.auditService = auditService;
        this.systemSettingRepository = systemSettingRepository;
        this.sessionWindowService = sessionWindowService;
    }
}
