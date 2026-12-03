package jjcet.attendance.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jjcet.attendance.dto.request.AttendanceRequest;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.service.AttendanceService;
import jjcet.attendance.service.SessionWindowService;
import jjcet.attendance.service.TeacherScopeResolutionService;
import jjcet.attendance.service.TeacherService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/teacher"})
public class TeacherController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(TeacherController.class);

    private final AttendanceService attendanceService;
    private final TeacherService teacherService;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final AttendanceRepository attendanceRepository;
    private final SectionRepository sectionRepository;
    private final SessionWindowService sessionWindowService;

    @Autowired
    private TeacherScopeResolutionService scopeResolutionService;

    public TeacherController(AttendanceService attendanceService,
                             TeacherService teacherService,
                             UserRepository userRepository,
                             TeacherRepository teacherRepository,
                             AttendanceRepository attendanceRepository,
                             SectionRepository sectionRepository,
                             SessionWindowService sessionWindowService) {
        this.attendanceService = attendanceService;
        this.teacherService = teacherService;
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.attendanceRepository = attendanceRepository;
        this.sectionRepository = sectionRepository;
        this.sessionWindowService = sessionWindowService;
    }

    public void setScopeResolutionService(TeacherScopeResolutionService scopeResolutionService) {
        this.scopeResolutionService = scopeResolutionService;
    }

    @GetMapping(value={"/attendance"})
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getDepartmentAttendance(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required=false) Session session) {
        List<Attendance> logs;
        LocalDate targetDate = date != null ? date : LocalDate.now();
        Teacher teacher = this.getLoggedInTeacher();
        if (teacher.getUser().getRole() == Role.ADMIN) {
            logs = this.attendanceRepository.findDailyReportData(targetDate, session, null, null);
        } else {
            List<Long> sectionIds = this.scopeResolutionService.getResolvedSectionIds(teacher);
            if (sectionIds.isEmpty()) {
                log.warn("Teacher {} has no assigned sections yet - returning no attendance rows.", teacher.getEmployeeId());
                return ResponseEntity.ok(ApiResponse.<List<AttendanceResponse>>builder().success(true).message("No sections are assigned to your account yet. Ask an Admin to assign one.").data(List.of()).timestamp(LocalDateTime.now()).build());
            }
            logs = this.attendanceRepository.findDailyReportDataForSections(targetDate, session, sectionIds, null);
        }
        log.info("Teacher {} fetching attendance logs, date: {}, session: {}", teacher.getEmployeeId(), targetDate, session);
        List<AttendanceResponse> responseList = logs.stream().map(a -> AttendanceResponse.builder()
                .id(a.getId())
                .studentId(a.getStudent().getId())
                .registerNumber(a.getStudent().getRegisterNumber())
                .studentName(a.getStudent().getStudentName())
                .date(a.getDate())
                .session(a.getSession())
                .status(a.getStatus())
                .markedBy(a.getMarkedBy() != null ? a.getMarkedBy().getUser().getFullName() : "System")
                .build()).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<AttendanceResponse>>builder().success(true).message("Department attendance logs fetched").data(responseList).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/attendance/{id}"})
    public ResponseEntity<ApiResponse<Void>> updateAttendance(@PathVariable Long id, @RequestBody Map<String, String> body) {
        // Rule 9.1 & 13.11: Attendance logs are read-only. Direct modification is rejected.
        throw new CustomException("Attendance logs are read-only. Submit an attendance correction request instead.", HttpStatus.FORBIDDEN);
    }

    @DeleteMapping(value={"/attendance/{id}"})
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@PathVariable Long id) {
        // Rule 9.1 & 13.11: Attendance logs are read-only. Direct deletion is rejected.
        throw new CustomException("Attendance logs are read-only. Submit an attendance correction request instead.", HttpStatus.FORBIDDEN);
    }

    @PostMapping(value={"/attendance/bulk"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> bulkSaveAttendance(@RequestBody List<AttendanceRequest> requests) {
        Map<String, Object> response = this.teacherService.bulkSaveAttendance(requests);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder().success(true).message("Attendance saved").data(response).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/my-classes"})
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyClasses() {
        List<Map<String, Object>> myClasses = this.teacherService.getMyClasses();
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder().success(true).message("My classes fetched").data(myClasses).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/dashboard/stats"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        log.info("Teacher fetching dashboard stats");
        Map<String, Object> stats = this.teacherService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder().success(true).message("Dashboard stats fetched").data(stats).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/students/search"})
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> searchStudents(@RequestParam(required=false, defaultValue="") String query) {
        log.info("Teacher searching students with query: {}", query);
        List<Map<String, Object>> results = this.teacherService.searchStudents(query);
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder().message("Student search results").data(results).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/students/grid"})
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAttendanceGrid(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required=false) Long departmentId,
            @RequestParam(required=false) Long sectionId,
            @RequestParam(required=false) Long batchId,
            @RequestParam(required=false) Integer year,
            @RequestParam(required=false) Session session,
            @RequestParam(required=false) String markStatus,
            @RequestParam(required=false) String query) {
        List<Map<String, Object>> results = this.teacherService.getAttendanceGrid(date, session, departmentId, sectionId, batchId, year, markStatus, query);
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder().message("Attendance grid data").data(results).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/attendance/summary"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAttendanceSummary(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required=false) Long departmentId,
            @RequestParam(required=false) Long sectionId,
            @RequestParam(required=false) Long batchId,
            @RequestParam(required=false) Integer year,
            @RequestParam(required=false) Session session,
            @RequestParam(required=false) String query) {
        Map<String, Object> summary = this.teacherService.getAttendanceSummary(date, session, departmentId, sectionId, batchId, year, query);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder().message("Attendance summary").data(summary).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/sections"})
    public ResponseEntity<ApiResponse<List<Section>>> getMySections() {
        Teacher teacher = this.getLoggedInTeacher();
        List<Section> sections = teacher.getUser().getRole() == Role.ADMIN
                ? this.sectionRepository.findByActiveTrue()
                : new ArrayList<>(this.scopeResolutionService.getResolvedSections(teacher));
        return ResponseEntity.ok(ApiResponse.<List<Section>>builder().success(true).message("Sections fetched").data(sections).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/session/current"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentSession() {
        Map<String, Object> sessionData = this.sessionWindowService.getAllSessionStatus(java.time.LocalTime.now(), LocalDate.now());
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder().success(true).message("Current session status").data(sessionData).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/profile"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile() {
        Map<String, Object> profile = this.teacherService.getProfile();
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Teacher profile fetched")
                .data(profile)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping(value={"/change-password"})
    public ResponseEntity<ApiResponse<Void>> changePassword(@RequestBody Map<String, String> body) {
        String currentPassword = body.get("currentPassword");
        String newPassword = body.get("newPassword");
        String confirmPassword = body.get("confirmPassword");
        this.teacherService.changePassword(currentPassword, newPassword, confirmPassword);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Password changed.")
                .timestamp(LocalDateTime.now())
                .build());
    }

    private Teacher getLoggedInTeacher() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = this.userRepository.findByUserIdIgnoreCase(userId).orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
        return this.teacherRepository.findByUserId(user.getId()).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
    }
}
