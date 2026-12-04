package jjcet.attendance.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import jjcet.attendance.dto.request.AttendanceRequest;
import jjcet.attendance.dto.request.BarcodeAttendanceRequest;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.StudentBatch;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.BatchRepository;
import jjcet.attendance.repository.DepartmentRepository;
import jjcet.attendance.repository.StudentBatchRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import jjcet.attendance.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeacherService {
    private static final Logger log = LoggerFactory.getLogger(TeacherService.class);

    private final AttendanceService attendanceService;
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;
    private final TeacherSectionAccessRepository teacherSectionAccessRepository;
    private final StudentBatchRepository studentBatchRepository;
    private final SessionWindowService sessionWindowService;
    private final AuditService auditService;

    @Autowired
    private TeacherScopeResolutionService scopeResolutionService;

    public TeacherService(AttendanceService attendanceService,
                          AttendanceRepository attendanceRepository,
                          StudentRepository studentRepository,
                          UserRepository userRepository,
                          TeacherRepository teacherRepository,
                          DepartmentRepository departmentRepository,
                          BatchRepository batchRepository,
                          TeacherSectionAccessRepository teacherSectionAccessRepository,
                          StudentBatchRepository studentBatchRepository,
                          SessionWindowService sessionWindowService,
                          AuditService auditService) {
        this.attendanceService = attendanceService;
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.departmentRepository = departmentRepository;
        this.batchRepository = batchRepository;
        this.teacherSectionAccessRepository = teacherSectionAccessRepository;
        this.studentBatchRepository = studentBatchRepository;
        this.sessionWindowService = sessionWindowService;
        this.auditService = auditService;
    }

    public void setScopeResolutionService(TeacherScopeResolutionService scopeResolutionService) {
        this.scopeResolutionService = scopeResolutionService;
    }

    public List<Map<String, Object>> getMyClasses() {
        Teacher teacher = this.getLoggedInTeacher();
        Set<Section> sections = this.scopeResolutionService.getResolvedSections(teacher);
        if (sections.isEmpty()) {
            return Collections.emptyList();
        }

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        Session currentSession = this.sessionWindowService.detectActiveSession(now, today);
        if (currentSession == null) {
            currentSession = Session.FN;
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Section sec : sections) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("departmentId", sec.getDepartment() != null ? sec.getDepartment().getId() : null);
            row.put("departmentName", sec.getDepartment() != null ? sec.getDepartment().getName() : "-");
            row.put("sectionId", sec.getId());
            row.put("sectionName", sec.getSectionName());

            List<Student> students = this.studentRepository.findByActiveTrue().stream()
                    .filter(s -> s.getSection() != null && s.getSection().getId().equals(sec.getId()))
                    .toList();
            long totalStudents = students.size();

            List<Long> sIds = students.stream().map(Student::getId).toList();
            List<String> batchNames = new ArrayList<>();
            if (!sIds.isEmpty()) {
                batchNames = this.studentBatchRepository.findByStudentIdIn(sIds).stream()
                        .map(sb -> sb.getBatch().getName())
                        .distinct()
                        .sorted()
                        .toList();
            }
            row.put("batches", batchNames.isEmpty() ? "-" : String.join(", ", batchNames));
            row.put("studentsCount", totalStudents);

            long markedToday = 0;
            if (!sIds.isEmpty()) {
                List<Attendance> todaysLogs = this.attendanceRepository.findByDateAndSessionAndStudentIdIn(today, currentSession, sIds);
                markedToday = todaysLogs.size();
            }
            row.put("markedToday", markedToday);
            row.put("unmarkedToday", Math.max(0, totalStudents - markedToday));
            row.put("currentSession", currentSession.name());
            result.add(row);
        }
        return result;
    }

    public Map<String, Object> getDashboardStats() {
        Teacher teacher = this.getLoggedInTeacher();
        LocalDate today = LocalDate.now();
        String scopeName = "Global";
        Long totalStudents = 0L;
        long present = 0L;
        long absent = 0L;
        long leave = 0L;
        List<Long> sectionIds = null;
        Set<Long> distinctDepartments = null;

        if (teacher.getUser().getRole() == Role.ADMIN) {
            List<Object[]> rows = this.attendanceRepository.countByStatusForDate(today, null, null, null, null);
            for (Object[] row : rows) {
                Status s = (Status) row[0];
                Long count = (Long) row[1];
                if (s == Status.P || s == Status.OD) {
                    present += count;
                } else if (s == Status.A) {
                    absent += count;
                }
            }
            totalStudents = this.studentRepository.countByActiveTrue(null, null, null);
        } else {
            sectionIds = this.scopeResolutionService.getResolvedSectionIds(teacher);
            scopeName = sectionIds.size() == 1 ? "Assigned Section" : sectionIds.size() + " Assigned Sections";
            if (sectionIds.isEmpty()) {
                totalStudents = 0L;
            } else {
                totalStudents = this.studentRepository.countByActiveTrueAndSectionIdIn(sectionIds);
                List<Attendance> todaysRows = this.attendanceRepository.findDailyReportDataForSections(today, null, sectionIds, null);
                for (Attendance a : todaysRows) {
                    if (a.getStatus() == Status.P || a.getStatus() == Status.OD) {
                        present++;
                    } else if (a.getStatus() == Status.A) {
                        absent++;
                    }
                }
            }
        }

        LinkedHashMap<String, Boolean> sessionStatus = new LinkedHashMap<>();
        for (Session ses : Session.values()) {
            sessionStatus.put(ses.name(), this.sessionWindowService.isSessionActive(ses, LocalTime.now(), today));
        }

        LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
        stats.put("name", scopeName);
        long deptCount = teacher.getUser().getRole() == Role.ADMIN ? this.departmentRepository.count() : (long)(sectionIds == null ? 0 : sectionIds.size());
        long batchCount = this.batchRepository.countByActiveTrue();
        Long singleDepartmentId = null;
        if (teacher.getUser().getRole() != Role.ADMIN && sectionIds != null && !sectionIds.isEmpty()) {
            Set<Section> resolvedSecs = this.scopeResolutionService.getResolvedSections(teacher);
            distinctDepartments = resolvedSecs.stream()
                    .filter(s -> s.getDepartment() != null)
                    .map(s -> s.getDepartment().getId())
                    .collect(Collectors.toSet());
            if (distinctDepartments.size() == 1) {
                singleDepartmentId = distinctDepartments.iterator().next();
            }
        }
        stats.put("totalStudents", totalStudents);
        stats.put("todayPresent", present);
        stats.put("todayAbsent", absent);
        stats.put("todayLeave", leave);
        stats.put("departmentCount", deptCount);
        stats.put("departmentId", singleDepartmentId);
        stats.put("sectionIds", sectionIds);
        stats.put("batchCount", batchCount);
        stats.put("sessionStatus", sessionStatus);
        return stats;
    }

    public List<Map<String, Object>> searchStudents(String query) {
        return this.getAttendanceGrid(LocalDate.now(), null, null, null, null, null, "ALL", query);
    }

    public List<Map<String, Object>> getAttendanceGrid(
            LocalDate date,
            Session session,
            Long departmentId,
            Long sectionId,
            Long batchId,
            Integer year,
            String markStatus,
            String query) {

        if (date == null) {
            date = LocalDate.now();
        }

        Teacher teacher = this.getLoggedInTeacher();
        Set<Long> sectionScope = null;
        if (teacher.getUser().getRole() != Role.ADMIN) {
            sectionScope = new HashSet<>(this.scopeResolutionService.getResolvedSectionIds(teacher));
            if (sectionScope.isEmpty()) {
                return Collections.emptyList();
            }
        }

        List<Student> students = getFilteredStudents(teacher, sectionScope, departmentId, sectionId, batchId, year, session, query);

        List<Long> resultStudentIds = students.stream().map(Student::getId).toList();
        Map<Long, List<String>> batchNamesByStudentId = new HashMap<>();
        if (!resultStudentIds.isEmpty()) {
            for (StudentBatch sb : this.studentBatchRepository.findByStudentIdIn(resultStudentIds)) {
                batchNamesByStudentId.computeIfAbsent(sb.getStudent().getId(), k -> new ArrayList<>()).add(sb.getBatch().getName());
            }
        }

        Map<Long, Attendance> attendanceByStudentId = new HashMap<>();
        if (date != null && session != null && !resultStudentIds.isEmpty()) {
            List<Attendance> attendances = this.attendanceRepository.findByDateAndSessionAndStudentIdIn(date, session, resultStudentIds);
            for (Attendance a : attendances) {
                attendanceByStudentId.put(a.getStudent().getId(), a);
            }
        }

        String normMarkStatus = markStatus != null ? markStatus.trim().toUpperCase() : "ALL";
        ArrayList<Map<String, Object>> result = new ArrayList<>();

        for (Student s : students) {
            Attendance att = attendanceByStudentId.get(s.getId());
            String status = att != null && att.getStatus() != null ? att.getStatus().name() : null;
            String markState = status != null ? "Marked" : "Not marked";

            if ("UNMARKED".equals(normMarkStatus) && status != null) continue;
            if ("MARKED".equals(normMarkStatus) && status == null) continue;
            if ("PRESENT".equals(normMarkStatus) && !"P".equals(status)) continue;
            if ("ABSENT".equals(normMarkStatus) && !"A".equals(status)) continue;
            if ("OD".equals(normMarkStatus) && !"OD".equals(status)) continue;

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.getId());
            row.put("studentId", s.getId());
            row.put("registerNumber", s.getRegisterNumber());
            row.put("name", s.getStudentName());
            row.put("sectionId", s.getSection() != null ? s.getSection().getId() : null);
            row.put("sectionName", s.getSection() != null ? s.getSection().getSectionName() : "-");
            row.put("departmentName", s.getDepartment() != null ? s.getDepartment().getName() : "-");
            row.put("eveningClassEnabled", s.getEveningClassEnabled() != null ? s.getEveningClassEnabled() : false);
            row.put("status", status);
            row.put("markState", markState);
            row.put("attendanceId", att != null ? att.getId() : null);
            result.add(row);
        }
        return result;
    }

    public Map<String, Object> getAttendanceSummary(
            LocalDate date,
            Session session,
            Long departmentId,
            Long sectionId,
            Long batchId,
            Integer year,
            String query) {

        if (date == null) {
            date = LocalDate.now();
        }

        Teacher teacher = this.getLoggedInTeacher();
        Set<Long> sectionScope = null;
        if (teacher.getUser().getRole() != Role.ADMIN) {
            sectionScope = new HashSet<>(this.scopeResolutionService.getResolvedSectionIds(teacher));
            if (sectionScope.isEmpty()) {
                return Map.of("total", 0, "present", 0, "absent", 0, "onDuty", 0, "unmarked", 0, "hiddenEveningCount", 0);
            }
        }

        List<Student> students = getFilteredStudents(teacher, sectionScope, departmentId, sectionId, batchId, year, session, query);
        long total = students.size();
        long present = 0;
        long absent = 0;
        long onDuty = 0;

        if (date != null && session != null && !students.isEmpty()) {
            List<Long> sIds = students.stream().map(Student::getId).toList();
            List<Attendance> attendances = this.attendanceRepository.findByDateAndSessionAndStudentIdIn(date, session, sIds);
            for (Attendance a : attendances) {
                if (a.getStatus() == Status.P) present++;
                else if (a.getStatus() == Status.A) absent++;
                else if (a.getStatus() == Status.OD) onDuty++;
            }
        }

        long hiddenEveningCount = 0;
        if (session == Session.EV) {
            List<Student> allScopeStudents = getFilteredStudents(teacher, sectionScope, departmentId, sectionId, batchId, year, null, query);
            hiddenEveningCount = allScopeStudents.stream()
                    .filter(s -> s.getEveningClassEnabled() == null || !s.getEveningClassEnabled())
                    .count();
        }

        long unmarked = Math.max(0, total - (present + absent + onDuty));
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", total);
        summary.put("present", present);
        summary.put("absent", absent);
        summary.put("onDuty", onDuty);
        summary.put("unmarked", unmarked);
        summary.put("hiddenEveningCount", hiddenEveningCount);
        return summary;
    }

    private List<Student> getFilteredStudents(
            Teacher teacher,
            Set<Long> sectionScope,
            Long departmentId,
            Long sectionId,
            Long batchId,
            Integer year,
            Session session,
            String query) {

        List<Student> students;
        if (query != null && !query.trim().isEmpty()) {
            students = this.studentRepository.searchAllByQuery(query.trim());
            students.removeIf(s -> !s.isActive());
        } else {
            students = this.studentRepository.findByActiveTrue();
        }

        if (sectionScope != null) {
            final Set<Long> finalScope = sectionScope;
            students.removeIf(s -> s.getSection() == null || !finalScope.contains(s.getSection().getId()));
        }
        if (sectionId != null) {
            students.removeIf(s -> s.getSection() == null || !s.getSection().getId().equals(sectionId));
        }
        if (departmentId != null) {
            students.removeIf(s -> s.getDepartment() == null || !s.getDepartment().getId().equals(departmentId));
        }
        if (batchId != null) {
            Set<Long> studentIdsInBatch = this.studentBatchRepository.findByBatchId(batchId).stream()
                    .map(sb -> sb.getStudent().getId()).collect(Collectors.toSet());
            students.removeIf(s -> !studentIdsInBatch.contains(s.getId()));
        }
        if (year != null) {
            students.removeIf(s -> s.getAcademicYear() == null || !s.getAcademicYear().equals(year));
        }
        if (session == Session.EV) {
            students.removeIf(s -> s.getEveningClassEnabled() == null || !s.getEveningClassEnabled());
        }
        return students;
    }

    @Transactional
    public Map<String, Object> bulkSaveAttendance(List<AttendanceRequest> requests) {
        this.validateTeacherRole();
        Teacher teacher = this.getLoggedInTeacher();
        if (requests == null || requests.isEmpty()) {
            return Map.of("savedCount", 0, "totalSubmitted", 0, "rejected", List.of());
        }

        Session defaultSession = requests.get(0).getSession();
        LocalDate defaultDate = requests.get(0).getDate() != null ? requests.get(0).getDate() : LocalDate.now();
        if (defaultSession == null) {
            throw new CustomException("Session is required", HttpStatus.BAD_REQUEST);
        }

        boolean isAdmin = teacher.getUser().getRole() == Role.ADMIN;
        boolean isDemoSession = "demo".equalsIgnoreCase(teacher.getUser().getUserId());
        Set<String> validatedWindows = new HashSet<>();
        if (!isAdmin && !isDemoSession) {
            for (AttendanceRequest req : requests) {
                Session itemSession = req.getSession() != null ? req.getSession() : defaultSession;
                LocalDate itemDate = req.getDate() != null ? req.getDate() : defaultDate;
                String winKey = itemDate + "_" + itemSession.name();
                if (validatedWindows.add(winKey)) {
                    boolean active = this.sessionWindowService.isSessionActive(itemSession, LocalTime.now(), itemDate);
                    if (!active) {
                        LocalTime start = this.sessionWindowService.getSessionStart(itemSession);
                        LocalTime end = this.sessionWindowService.getSessionEnd(itemSession);
                        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm");
                        String msg = itemSession.name() + " is closed. Saving is allowed from " + start.format(dtf) + " to " + end.format(dtf) + ".";
                        throw new CustomException(msg, HttpStatus.BAD_REQUEST);
                    }
                }
            }
        }

        Set<Long> assignedSectionIds = null;
        if (!isAdmin) {
            assignedSectionIds = new HashSet<>(this.scopeResolutionService.getResolvedSectionIds(teacher));
        }

        List<Map<String, String>> rejected = new ArrayList<>();
        int savedCount = 0;
        boolean hasForbiddenSectionReject = false;

        for (AttendanceRequest req : requests) {
            Session itemSession = req.getSession() != null ? req.getSession() : defaultSession;
            LocalDate itemDate = req.getDate() != null ? req.getDate() : defaultDate;

            Student student = this.studentRepository.findById(req.getStudentId()).orElse(null);
            if (student == null) {
                rejected.add(Map.of("registerNo", "ID:" + req.getStudentId(), "reason", "(student not found)"));
                continue;
            }

            if (!isAdmin) {
                if (student.getSection() == null || assignedSectionIds == null || !assignedSectionIds.contains(student.getSection().getId())) {
                    hasForbiddenSectionReject = true;
                    rejected.add(Map.of(
                            "registerNo", student.getRegisterNumber() != null ? student.getRegisterNumber() : "Unknown",
                            "reason", "(not in your sections)"
                    ));
                    continue;
                }
            }

            if (itemSession == Session.EV && !Boolean.TRUE.equals(student.getEveningClassEnabled())) {
                rejected.add(Map.of(
                        "registerNo", student.getRegisterNumber() != null ? student.getRegisterNumber() : "Unknown",
                        "reason", "(evening class not enabled)"
                ));
                continue;
            }

            Attendance attendance = this.attendanceRepository.findByStudentAndDateAndSession(student, itemDate, itemSession).orElse(null);

            if (req.getStatus() == null) {
                if (attendance != null) {
                    if (isDemoSession && !attendance.isDemoTemp()) {
                        rejected.add(Map.of(
                                "registerNo", student.getRegisterNumber() != null ? student.getRegisterNumber() : "Unknown",
                                "reason", "(demo cannot remove permanent baseline attendance)"
                        ));
                        continue;
                    }
                    Status oldStatus = attendance.getStatus();
                    this.attendanceRepository.delete(attendance);
                    this.auditService.logAction("Student " + student.getRegisterNumber() + " unmark: changed from " + oldStatus + " to UNMARKED by teacher " + teacher.getEmployeeId() + " on " + itemDate + " " + itemSession);
                    savedCount++;
                }
                continue;
            }

            if (attendance != null) {
                if (isDemoSession && !attendance.isDemoTemp()) {
                    rejected.add(Map.of(
                            "registerNo", student.getRegisterNumber() != null ? student.getRegisterNumber() : "Unknown",
                            "reason", "(permanent baseline record)"
                    ));
                    continue;
                }
                attendance.setStatus(req.getStatus());
                attendance.setMarkedBy(teacher);
                this.attendanceRepository.save(attendance);
            } else {
                attendance = Attendance.builder()
                        .student(student)
                        .markedBy(teacher)
                        .date(itemDate)
                        .session(itemSession)
                        .status(req.getStatus())
                        .department(student.getDepartment())
                        .sectionSnapshot(student.getSection())
                        .isDemoTemp(isDemoSession)
                        .build();
                this.attendanceRepository.save(attendance);
            }
            savedCount++;
        }

        if (savedCount == 0 && !rejected.isEmpty()) {
            if (hasForbiddenSectionReject) {
                throw new CustomException("You are not authorized to mark attendance for this student's section", HttpStatus.FORBIDDEN);
            }
            throw new CustomException("No attendance records were saved: " + rejected.get(0).get("reason"), HttpStatus.BAD_REQUEST);
        }

        this.auditService.logAction("Teacher " + teacher.getEmployeeId() + " bulk saved attendance: " + savedCount + " saved, " + rejected.size() + " rejected.");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("savedCount", savedCount);
        response.put("totalSubmitted", requests.size());
        response.put("session", defaultSession.name());
        response.put("date", defaultDate.toString());
        response.put("rejected", rejected);
        return response;
    }

    private Teacher getLoggedInTeacher() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = this.userRepository.findByUserIdIgnoreCase(userId).orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
        if (user.getRole() == Role.CO_ADMIN && !user.isOperatorModeEnabled()) {
            throw new CustomException("Teacher/Operator access is disabled for this Co-Admin account.", HttpStatus.FORBIDDEN);
        }
        return this.teacherRepository.findByUserId(user.getId()).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
    }

    private void validateTeacherRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a ->
                a.getAuthority().equals("ROLE_USER")
                        || a.getAuthority().equals("ROLE_TEACHER")
                        || a.getAuthority().equals("ROLE_CO_ADMIN")
                        || a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new CustomException("Access denied", HttpStatus.FORBIDDEN);
        }
    }
}
