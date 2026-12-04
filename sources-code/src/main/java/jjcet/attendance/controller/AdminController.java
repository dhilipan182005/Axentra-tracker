package jjcet.attendance.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import jjcet.attendance.dto.request.BatchRequest;
import jjcet.attendance.dto.request.EditStudentRequest;
import jjcet.attendance.dto.request.EditTeacherRequest;
import jjcet.attendance.dto.request.RegisterStudentRequest;
import jjcet.attendance.dto.request.RegisterTeacherRequest;
import jjcet.attendance.dto.request.UpdateOrganizationRequest;
import jjcet.attendance.dto.request.UpdateUserRoleRequest;
import jjcet.attendance.dto.response.AdminStatsResponse;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.dto.response.BatchAnalyticsResponse;
import jjcet.attendance.dto.response.BatchDTO;
import jjcet.attendance.dto.response.DepartmentAnalyticsResponse;
import jjcet.attendance.dto.response.MonthlyAnalyticsResponse;
import jjcet.attendance.dto.response.OrganizationConfigDto;
import jjcet.attendance.dto.response.RecentActivityResponse;
import jjcet.attendance.dto.response.SessionAnalyticsResponse;
import jjcet.attendance.dto.response.StudentDTO;
import jjcet.attendance.dto.response.TeacherDTO;
import jjcet.attendance.dto.response.UnmarkedAttendanceResponse;
import jjcet.attendance.dto.response.UserAccessDto;
import jjcet.attendance.dto.response.WeeklyTrendResponse;
import jjcet.attendance.entity.AuditLog;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.service.AdminService;
import jjcet.attendance.service.AuditService;
import jjcet.attendance.service.OrganizationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/admin")
public class AdminController {
    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    private final AdminService adminService;
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final AuditService auditService;

    @Autowired
    private OrganizationService organizationService;

    public AdminController(AdminService adminService, AttendanceRepository attendanceRepository, StudentRepository studentRepository, AuditService auditService) {
        this.adminService = adminService;
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.auditService = auditService;
    }

    @GetMapping("/users/access")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserAccessDto>>> getAllUsersAccess() {
        return ResponseEntity.ok(ApiResponse.<List<UserAccessDto>>builder()
                .success(true)
                .message("User access matrix fetched")
                .data(this.adminService.getAllUsersAccess())
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserAccessDto>> createUser(
            @Valid @RequestBody jjcet.attendance.dto.request.CreateUserRequest request) {
        UserAccessDto created = this.adminService.createUserAccount(request);
        return ResponseEntity.ok(ApiResponse.<UserAccessDto>builder()
                .success(true)
                .message("User account created with verified role")
                .data(created)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PutMapping("/users/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserAccessDto>> updateUserRole(
            @PathVariable Long userId,
            @RequestBody UpdateUserRoleRequest request) {
        UserAccessDto updated = this.adminService.updateUserRole(userId, request);
        return ResponseEntity.ok(ApiResponse.<UserAccessDto>builder()
                .success(true)
                .message("User role and access updated")
                .data(updated)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PutMapping("/organization")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrganizationConfigDto>> updateOrganization(@Valid @RequestBody UpdateOrganizationRequest request) {
        OrganizationConfigDto updated = this.organizationService.updateOrganization(request);
        return ResponseEntity.ok(ApiResponse.<OrganizationConfigDto>builder()
                .success(true)
                .message("Organization configuration updated")
                .data(updated)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/roles/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> assignRole(@RequestBody Map<String, String> body) {
        String userId = body.get("userId");
        String rawRole = body.get("role");
        String adminPassword = body.get("adminPassword");
        Role role = "TEACHER".equalsIgnoreCase(rawRole) ? Role.USER : Role.valueOf(rawRole.trim().toUpperCase());
        this.adminService.assignRole(userId, role, adminPassword);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Role assigned successfully").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping("/students")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_MEMBERS')")
    public ResponseEntity<ApiResponse<Void>> createStudent(@Valid @RequestBody RegisterStudentRequest request) {
        log.info("Admin requesting to create student: {}", request.getRegisterNumber());
        this.adminService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Void>builder().success(true).message("Student created successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/students/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_MEMBERS')")
    public ResponseEntity<ApiResponse<Void>> updateStudent(@PathVariable Long id, @Valid @RequestBody EditStudentRequest request) {
        log.info("Admin requesting to update student ID: {}", id);
        this.adminService.updateStudent(id, request);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Student updated successfully").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/students")
    @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('PERM_MANAGE_MEMBERS', 'PERM_MARK_ATTENDANCE', 'PERM_VIEW_ANALYTICS', 'PERM_EXPORT_REPORTS')")
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getStudents(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) Boolean eveningClassEnabled,
            @RequestParam(required = false) String searchQuery) {
        return ResponseEntity.ok(ApiResponse.<List<StudentDTO>>builder()
                .success(true)
                .message("Students fetched")
                .data(this.adminService.getStudentsList(departmentId, batchId, sectionId, academicYear, eveningClassEnabled, searchQuery))
                .timestamp(LocalDateTime.now())
                .build());
    }

    @DeleteMapping("/students/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_MEMBERS')")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        log.info("Admin requesting to delete student ID: {}", id);
        this.adminService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Student deleted successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/students/{id}/restore")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_MEMBERS')")
    public ResponseEntity<ApiResponse<Void>> restoreStudent(@PathVariable Long id) {
        log.info("Admin requesting to restore student ID: {}", id);
        this.adminService.restoreStudent(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Student restored successfully").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping("/teachers")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_USERS')")
    public ResponseEntity<ApiResponse<Void>> createTeacher(@Valid @RequestBody RegisterTeacherRequest request) {
        log.info("Admin requesting to create teacher: {}", request.getUserId());
        this.adminService.createTeacher(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Void>builder().success(true).message("Teacher created successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/teachers/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_USERS')")
    public ResponseEntity<ApiResponse<Void>> updateTeacher(@PathVariable Long id, @Valid @RequestBody EditTeacherRequest request) {
        log.info("Admin requesting to update teacher ID: {}", id);
        this.adminService.updateTeacher(id, request);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Teacher updated successfully").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/teachers")
    @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('PERM_MANAGE_USERS', 'PERM_ASSIGN_SCOPES', 'PERM_UNLOCK_SESSIONS', 'PERM_VIEW_ANALYTICS')")
    public ResponseEntity<ApiResponse<List<TeacherDTO>>> getTeachers(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String searchQuery) {
        return ResponseEntity.ok(ApiResponse.<List<TeacherDTO>>builder()
                .success(true)
                .message("Teachers fetched")
                .data(this.adminService.getTeachersList(departmentId, searchQuery))
                .timestamp(LocalDateTime.now())
                .build());
    }

    @DeleteMapping("/teachers/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_USERS')")
    public ResponseEntity<ApiResponse<Void>> deleteTeacher(@PathVariable Long id) {
        log.info("Admin requesting to delete teacher ID: {}", id);
        this.adminService.deleteTeacher(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Teacher deleted successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/teachers/{id}/restore")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_USERS')")
    public ResponseEntity<ApiResponse<Void>> restoreTeacher(@PathVariable Long id) {
        log.info("Admin requesting to restore teacher ID: {}", id);
        this.adminService.restoreTeacher(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Teacher restored successfully").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_ANALYTICS')")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getAdminStats() {
        AdminStatsResponse stats = this.adminService.getAdminStats(null);
        return ResponseEntity.ok(ApiResponse.<AdminStatsResponse>builder().success(true).message("Stats fetched successfully").data(stats).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/dashboard/recent-activity")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_ANALYTICS')")
    public ResponseEntity<ApiResponse<List<RecentActivityResponse>>> getRecentActivity() {
        return ResponseEntity.ok(ApiResponse.<List<RecentActivityResponse>>builder()
                .success(true)
                .message("Recent activity fetched")
                .data(this.adminService.getRecentAttendanceActivity())
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping("/analytics/overview")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_ANALYTICS')")
    public ResponseEntity<?> getOverviewAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Session session) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Overview analytics fetched").data(this.adminService.getAdminAnalytics(startDate, endDate, year, departmentId, batchId, session)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/analytics/department")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_ANALYTICS')")
    public ResponseEntity<?> getDepartmentAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Session session) {
        List<DepartmentAnalyticsResponse> data = this.adminService.getDepartmentAnalytics(startDate, endDate, year, batchId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Department analytics fetched").data(data != null ? data : Collections.emptyList()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/analytics/daily")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_ANALYTICS')")
    public ResponseEntity<?> getDailySessionAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Session session) {
        List<SessionAnalyticsResponse> data = this.adminService.getDailySessionAnalytics(startDate, endDate, year, departmentId, batchId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Daily session analytics fetched").data(data != null ? data : Collections.emptyList()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/analytics/weekly")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_ANALYTICS')")
    public ResponseEntity<?> getWeeklyTrendAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Session session) {
        List<WeeklyTrendResponse> data = this.adminService.getWeeklyTrendAnalytics(startDate, endDate, year, departmentId, batchId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Weekly trend analytics fetched").data(data != null ? data : Collections.emptyList()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/analytics/monthly")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_ANALYTICS')")
    public ResponseEntity<?> getMonthlyAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Session session) {
        MonthlyAnalyticsResponse data = this.adminService.getMonthlyAnalytics(startDate, endDate, year, departmentId, batchId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Monthly analytics fetched").data(data).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/analytics/batch")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_ANALYTICS')")
    public ResponseEntity<?> getBatchAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Session session) {
        List<BatchAnalyticsResponse> data = this.adminService.getBatchAnalytics(startDate, endDate, year, departmentId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batch analytics fetched").data(data != null ? data : Collections.emptyList()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/sections")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<List<Section>>> getSections() {
        return ResponseEntity.ok(ApiResponse.<List<Section>>builder().success(true).message("Sections fetched").data(this.adminService.getAllSections()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/teachers/{id}/sections")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_ASSIGN_SCOPES')")
    public ResponseEntity<ApiResponse<List<Long>>> getTeacherSections(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<List<Long>>builder().success(true).message("Teacher section assignments fetched").data(this.adminService.getTeacherSectionIds(id)).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/teachers/{id}/sections")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_ASSIGN_SCOPES')")
    public ResponseEntity<ApiResponse<Void>> setTeacherSections(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        this.adminService.assignTeacherSections(id, body.get("sectionIds"));
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Teacher section assignments updated").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/teachers/{id}/assignments")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_ASSIGN_SCOPES')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTeacherAssignments(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder().success(true).message("Teacher assignments fetched").data(this.adminService.getTeacherAssignments(id)).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/teachers/{id}/assignments")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_ASSIGN_SCOPES')")
    public ResponseEntity<ApiResponse<Void>> saveTeacherAssignments(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        List<Long> sectionIds = body.get("sectionIds");
        List<Long> batchIds = body.get("batchIds");
        List<Long> departmentIds = body.get("departmentIds");
        this.adminService.saveTeacherAssignments(id, sectionIds, batchIds, departmentIds);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Assignments saved").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/departments")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<Object>> getDepartments(@RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        if (page != null && size != null) {
            PageRequest pageable = PageRequest.of(page, size, Sort.by("id").descending());
            return ResponseEntity.ok(ApiResponse.builder().success(true).message("Departments fetched (paginated)").data(this.adminService.getAllDepartments((Pageable)pageable)).timestamp(LocalDateTime.now()).build());
        }
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Departments fetched").data(this.adminService.getAllDepartments()).timestamp(LocalDateTime.now()).build());
    }

    @PostMapping("/departments")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Department>> addDepartment(@RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Department>builder().success(true).message("Department created").data(this.adminService.addDepartment(body.get("name"), body.get("departmentCode"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/departments/{id}/rename")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Department>> updateDepartment(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.<Department>builder().success(true).message("Department updated").data(this.adminService.updateDepartment(id, body.get("name"), body.get("departmentCode"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/departments/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Department>> toggleDepartment(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean active = body.containsKey("active")
                ? Boolean.TRUE.equals(body.get("active"))
                : Boolean.TRUE.equals(body.get("enabled"));
        return ResponseEntity.ok(ApiResponse.<Department>builder().success(true).message("Department status updated").data(this.adminService.setDepartmentActive(id, active)).timestamp(LocalDateTime.now()).build());
    }

    @DeleteMapping("/departments/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        this.adminService.permanentDeleteDepartment(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Department permanently deleted").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/departments/{id}/restore")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Void>> restoreDepartment(@PathVariable Long id) {
        this.adminService.restoreDepartment(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Department restored successfully").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/batches")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<Object>> getBatches(@RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        if (page != null && size != null) {
            PageRequest pageable = PageRequest.of(page, size, Sort.by("id").descending());
            return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batches fetched (paginated)").data(this.adminService.getAllBatches((Pageable)pageable)).timestamp(LocalDateTime.now()).build());
        }
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batches fetched").data(this.adminService.getAllBatches()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/batches/detailed")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<List<BatchDTO>>> getBatchesDetailed(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.<List<BatchDTO>>builder().success(true).message("Batches fetched").data(this.adminService.getBatchesDetailed(status)).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/batches/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Batch>> editBatch(@PathVariable Long id, @Valid @RequestBody BatchRequest body) {
        return ResponseEntity.ok(ApiResponse.<Batch>builder().success(true).message("Batch updated").data(this.adminService.editBatch(id, body.getName(), body.getBatchYear(), body.getNote(), body.getDepartmentIds())).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/batches/{id}/students")
    @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('PERM_MANAGE_MEMBERS', 'PERM_MANAGE_STRUCTURE', 'PERM_VIEW_ANALYTICS')")
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getBatchStudents(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<List<StudentDTO>>builder().success(true).message("Batch students fetched").data(this.adminService.getBatchStudents(id)).timestamp(LocalDateTime.now()).build());
    }

    @PostMapping("/batches")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Batch>> addBatch(@Valid @RequestBody BatchRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Batch>builder().success(true).message("Batch created").data(this.adminService.addBatch(body.getName(), body.getBatchYear(), body.getNote(), body.getDepartmentIds())).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/batches/{id}/rename")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Batch>> renameBatch(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.<Batch>builder().success(true).message("Batch renamed").data(this.adminService.renameBatch(id, body.get("name"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/batches/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Batch>> toggleBatch(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean active = body.containsKey("active") ? !body.get("active").booleanValue() : body.getOrDefault("active", false);
        return ResponseEntity.ok(ApiResponse.<Batch>builder().success(true).message("Batch status updated").data(this.adminService.archiveBatch(id, active)).timestamp(LocalDateTime.now()).build());
    }

    @DeleteMapping("/batches/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Void>> deleteBatch(@PathVariable Long id) {
        this.adminService.permanentDeleteBatch(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Batch permanently deleted").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/batches/{id}/restore")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Void>> restoreBatch(@PathVariable Long id) {
        this.adminService.restoreBatch(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Batch restored successfully").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping("/attendance/unlock")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_UNLOCK_SESSIONS')")
    public ResponseEntity<ApiResponse<Void>> unlockAttendance(@RequestBody Map<String, Object> body) {
        LocalDate date = LocalDate.parse((String) body.get("date"));
        Session session = Session.valueOf((String) body.get("session"));
        boolean unlocked = (Boolean) body.get("unlocked");
        String reason = (String) body.get("reason");
        Long teacherId = body.get("teacherId") != null && !body.get("teacherId").toString().isEmpty() ? Long.valueOf(body.get("teacherId").toString()) : null;
        Double durationHours = body.get("durationHours") != null && !body.get("durationHours").toString().isEmpty() ? Double.valueOf(body.get("durationHours").toString()) : null;
        this.adminService.unlockSession(date, session, unlocked, reason, teacherId, durationHours);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Attendance lock state updated").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/attendance/lock-status")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_UNLOCK_SESSIONS')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLockStatus(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Session session) {
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder().success(true).message("Lock status fetched").data(this.adminService.getLockStatus(date, session)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/reports/daily")
    @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('PERM_EXPORT_REPORTS', 'PERM_VIEW_ANALYTICS', 'PERM_MARK_ATTENDANCE')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getDailyReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Session session,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) Boolean eveningClassEnabled,
            @RequestParam(required = false) String status) {
        LocalDate day = date != null ? date : LocalDate.now();
        List<AttendanceResponse> data = this.adminService.filterAttendance(day, day, session, departmentId, sectionId, batchId, academicYear, eveningClassEnabled, AdminService.parseStatus(status));
        return ResponseEntity.ok(ApiResponse.<List<AttendanceResponse>>builder().success(true).message("Daily report fetched").data(data).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/reports/monthly")
    @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('PERM_EXPORT_REPORTS', 'PERM_VIEW_ANALYTICS', 'PERM_MARK_ATTENDANCE')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMonthlyReport(
            @RequestParam Integer month,
            @RequestParam Integer year,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Session session,
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) Boolean eveningClassEnabled,
            @RequestParam(required = false) String status) {
        LocalDate[] range = AdminService.monthRange(month, year);
        List<AttendanceResponse> data = this.adminService.filterAttendance(range[0], range[1], session, departmentId, sectionId, batchId, academicYear, eveningClassEnabled, AdminService.parseStatus(status));
        return ResponseEntity.ok(ApiResponse.<List<AttendanceResponse>>builder().success(true).message("Monthly report fetched").data(data).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/attendance/search")
    @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('PERM_EXPORT_REPORTS', 'PERM_VIEW_ANALYTICS', 'PERM_MARK_ATTENDANCE')")
    public ResponseEntity<ApiResponse<Page<AttendanceResponse>>> searchAttendance(
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String registerNumber,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Session session,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean eveningClassEnabled,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("date").descending().and(Sort.by("session").ascending()));
        Page<AttendanceResponse> results = this.adminService.searchAttendance(studentName, registerNumber, departmentId, batchId, sectionId, date, session, AdminService.parseStatus(status), eveningClassEnabled, pageable);
        return ResponseEntity.ok(ApiResponse.<Page<AttendanceResponse>>builder().success(true).message("Search results fetched successfully").data(results).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/attendance/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateAttendance(@PathVariable Long id, @RequestBody Map<String, String> body) {
        throw new CustomException("Attendance logs are read-only. Direct modification is not permitted. Use attendance corrections.", HttpStatus.FORBIDDEN);
    }

    @DeleteMapping("/attendance/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@PathVariable Long id) {
        throw new CustomException("Attendance logs are read-only. Direct modification is not permitted. Use attendance corrections.", HttpStatus.FORBIDDEN);
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_VIEW_AUDIT_LOGS')")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogs(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<AuditLog> results = this.adminService.getAuditLogs(pageable);
        return ResponseEntity.ok(ApiResponse.<Page<AuditLog>>builder().success(true).message("Audit logs fetched successfully").data(results).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/departments/{id}/sections")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<List<Section>>> getDepartmentSections(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<List<Section>>builder().success(true).message("Department sections fetched").data(this.adminService.getDepartmentSections(id)).timestamp(LocalDateTime.now()).build());
    }

    @PostMapping("/departments/{id}/sections")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Section>> addDepartmentSection(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Section>builder().success(true).message("Section created").data(this.adminService.addSection(id, body.get("name"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/sections/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Section>> renameSection(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.<Section>builder().success(true).message("Section renamed").data(this.adminService.renameSection(id, body.get("name"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/sections/{id}/archive")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Section>> archiveSection(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<Section>builder().success(true).message("Section status updated").data(this.adminService.archiveSection(id)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/settings")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<Map<String, String>>> getAllSettings() {
        return ResponseEntity.ok(ApiResponse.<Map<String, String>>builder().success(true).message("Settings fetched").data(this.adminService.getAllSettings()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/settings/{key}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<String>> getSetting(@PathVariable String key) {
        return ResponseEntity.ok(ApiResponse.<String>builder().success(true).message("Setting fetched").data(this.adminService.getSetting(key)).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping("/settings/{key}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_MANAGE_STRUCTURE')")
    public ResponseEntity<ApiResponse<Void>> saveSetting(@PathVariable String key, @RequestBody Map<String, String> body) {
        String val = body.containsKey("value") ? body.get("value") : body.get("settingValue");
        this.adminService.saveSetting(key, val);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Setting updated").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/attendance/unmarked")
    @PreAuthorize("hasAnyRole('ADMIN', 'CO_ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<UnmarkedAttendanceResponse>> getUnmarkedAttendance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Session session,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        UnmarkedAttendanceResponse resp = this.adminService.getUnmarkedAttendance(date, session, departmentId, sectionId, batchId, page, size);
        return ResponseEntity.ok(ApiResponse.<UnmarkedAttendanceResponse>builder()
                .success(true)
                .message("Unmarked students fetched")
                .data(resp)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
