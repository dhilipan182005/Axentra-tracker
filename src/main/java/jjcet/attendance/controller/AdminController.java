/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.Valid
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.PageRequest
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.domain.Sort
 *  org.springframework.format.annotation.DateTimeFormat
 *  org.springframework.format.annotation.DateTimeFormat$ISO
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.security.access.prepost.PreAuthorize
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package jjcet.attendance.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.dto.request.BatchRequest;
import jjcet.attendance.dto.request.EditStudentRequest;
import jjcet.attendance.dto.request.EditTeacherRequest;
import jjcet.attendance.dto.request.RegisterStudentRequest;
import jjcet.attendance.dto.request.RegisterTeacherRequest;
import jjcet.attendance.dto.response.AdminStatsResponse;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.dto.response.BatchAnalyticsResponse;
import jjcet.attendance.dto.response.BatchDTO;
import jjcet.attendance.dto.response.DepartmentAnalyticsResponse;
import jjcet.attendance.dto.response.MonthlyAnalyticsResponse;
import jjcet.attendance.dto.response.SessionAnalyticsResponse;
import jjcet.attendance.dto.response.RecentActivityResponse;
import jjcet.attendance.dto.response.UnmarkedAttendanceResponse;
import jjcet.attendance.dto.response.StudentDTO;
import jjcet.attendance.dto.response.TeacherDTO;
import jjcet.attendance.dto.response.WeeklyTrendResponse;
import jjcet.attendance.entity.AuditLog;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.service.AdminService;
import jjcet.attendance.service.AuditService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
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
@RequestMapping(value={"/api/admin"})
@PreAuthorize(value="hasRole('ADMIN')")
public class AdminController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    private final AdminService adminService;
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final AuditService auditService;

    @PostMapping(value={"/roles/assign"})
    @PreAuthorize(value="hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> assignRole(@RequestBody Map<String, String> body) {
        String userId = body.get("userId");
        Role role = Role.valueOf(body.get("role"));
        this.adminService.assignRole(userId, role);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Role assigned successfully").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/students"})
    public ResponseEntity<ApiResponse<Void>> createStudent(@Valid @RequestBody RegisterStudentRequest request) {
        log.info("Admin requesting to create student: {}", (Object)request.getRegisterNumber());
        this.adminService.createStudent(request);
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body(ApiResponse.builder().success(true).message("Student created successfully").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/teachers"})
    public ResponseEntity<ApiResponse<Void>> createTeacher(@Valid @RequestBody RegisterTeacherRequest request) {
        log.info("Admin requesting to create teacher: {}", (Object)request.getUserId());
        this.adminService.createTeacher(request);
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body(ApiResponse.builder().success(true).message("Teacher created successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/students/{id}"})
    public ResponseEntity<ApiResponse<Void>> updateStudent(@PathVariable Long id, @Valid @RequestBody EditStudentRequest request) {
        log.info("Admin requesting to update student ID: {}", (Object)id);
        this.adminService.updateStudent(id, request);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Student updated successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/teachers/{id}"})
    public ResponseEntity<ApiResponse<Void>> updateTeacher(@PathVariable Long id, @Valid @RequestBody EditTeacherRequest request) {
        log.info("Admin requesting to update teacher ID: {}", (Object)id);
        this.adminService.updateTeacher(id, request);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Teacher updated successfully").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/students"})
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getStudents(@RequestParam(required=false) Long departmentId, @RequestParam(required=false) Long batchId, @RequestParam(required=false) Long sectionId, @RequestParam(required=false) Integer academicYear, @RequestParam(required=false) Boolean eveningClassEnabled, @RequestParam(required=false) String searchQuery) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Students fetched").data(this.adminService.getStudentsList(departmentId, batchId, sectionId, academicYear, eveningClassEnabled, searchQuery)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/teachers"})
    public ResponseEntity<ApiResponse<List<TeacherDTO>>> getTeachers(@RequestParam(required=false) Long departmentId, @RequestParam(required=false) String searchQuery) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Teachers fetched").data(this.adminService.getTeachersList(departmentId, searchQuery)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/stats"})
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getAdminStats() {
        log.info("Admin fetching total system stats");
        AdminStatsResponse stats = this.adminService.getAdminStats(null);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Stats fetched successfully").data(stats).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/dashboard/recent-activity"})
    public ResponseEntity<ApiResponse<List<RecentActivityResponse>>> getRecentActivity() {
        return ResponseEntity.ok(ApiResponse.<List<RecentActivityResponse>>builder()
                .success(true)
                .message("Recent activity fetched")
                .data(this.adminService.getRecentAttendanceActivity())
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping(value={"/analytics/overview"})
    public ResponseEntity<?> getOverviewAnalytics(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate, @RequestParam(required=false) Integer year, @RequestParam(required=false) Long departmentId, @RequestParam(required=false) Long batchId, @RequestParam(required=false) Session session) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Overview analytics fetched").data(this.adminService.getAdminAnalytics(startDate, endDate, year, departmentId, batchId, session)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/analytics/department"})
    public ResponseEntity<?> getDepartmentAnalytics(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate, @RequestParam(required=false) Integer year, @RequestParam(required=false) Long batchId, @RequestParam(required=false) Session session) {
        List<DepartmentAnalyticsResponse> data = this.adminService.getDepartmentAnalytics(startDate, endDate, year, batchId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Department analytics fetched").data(data != null ? data : Collections.emptyList()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/analytics/daily"})
    public ResponseEntity<?> getDailySessionAnalytics(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate, @RequestParam(required=false) Integer year, @RequestParam(required=false) Long departmentId, @RequestParam(required=false) Long batchId, @RequestParam(required=false) Session session) {
        List<SessionAnalyticsResponse> data = this.adminService.getDailySessionAnalytics(startDate, endDate, year, departmentId, batchId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Daily session analytics fetched").data(data != null ? data : Collections.emptyList()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/analytics/weekly"})
    public ResponseEntity<?> getWeeklyTrendAnalytics(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate, @RequestParam(required=false) Integer year, @RequestParam(required=false) Long departmentId, @RequestParam(required=false) Long batchId, @RequestParam(required=false) Session session) {
        List<WeeklyTrendResponse> data = this.adminService.getWeeklyTrendAnalytics(startDate, endDate, year, departmentId, batchId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Weekly trend analytics fetched").data(data != null ? data : Collections.emptyList()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/analytics/monthly"})
    public ResponseEntity<?> getMonthlyAnalytics(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate, @RequestParam(required=false) Integer year, @RequestParam(required=false) Long departmentId, @RequestParam(required=false) Long batchId, @RequestParam(required=false) Session session) {
        MonthlyAnalyticsResponse data = this.adminService.getMonthlyAnalytics(startDate, endDate, year, departmentId, batchId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Monthly analytics fetched").data(data).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/analytics/batch"})
    public ResponseEntity<?> getBatchAnalytics(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate, @RequestParam(required=false) Integer year, @RequestParam(required=false) Long departmentId, @RequestParam(required=false) Session session) {
        List<BatchAnalyticsResponse> data = this.adminService.getBatchAnalytics(startDate, endDate, year, departmentId, session);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batch analytics fetched").data(data != null ? data : Collections.emptyList()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/sections"})
    public ResponseEntity<ApiResponse<List<Section>>> getSections() {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Sections fetched").data(this.adminService.getAllSections()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/teachers/{id}/sections"})
    public ResponseEntity<ApiResponse<List<Long>>> getTeacherSections(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Teacher section assignments fetched").data(this.adminService.getTeacherSectionIds(id)).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/teachers/{id}/sections"})
    public ResponseEntity<ApiResponse<Void>> setTeacherSections(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        this.adminService.assignTeacherSections(id, body.get("sectionIds"));
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Teacher section assignments updated").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/teachers/{id}/assignments"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTeacherAssignments(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder().success(true).message("Teacher assignments fetched").data(this.adminService.getTeacherAssignments(id)).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/teachers/{id}/assignments"})
    public ResponseEntity<ApiResponse<Void>> saveTeacherAssignments(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        List<Long> sectionIds = body.get("sectionIds");
        List<Long> batchIds = body.get("batchIds");
        List<Long> departmentIds = body.get("departmentIds");
        this.adminService.saveTeacherAssignments(id, sectionIds, batchIds, departmentIds);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Assignments saved").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/departments"})
    @PreAuthorize(value="hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<Object>> getDepartments(@RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size) {
        if (page != null && size != null) {
            PageRequest pageable = PageRequest.of((int)page, (int)size, (Sort)Sort.by((String[])new String[]{"id"}).descending());
            return ResponseEntity.ok(ApiResponse.builder().success(true).message("Departments fetched (paginated)").data(this.adminService.getAllDepartments((Pageable)pageable)).timestamp(LocalDateTime.now()).build());
        }
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Departments fetched").data(this.adminService.getAllDepartments()).timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/departments"})
    public ResponseEntity<ApiResponse<Department>> addDepartment(@RequestBody Map<String, String> body) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body(ApiResponse.builder().success(true).message("Department created").data(this.adminService.addDepartment(body.get("name"), body.get("departmentCode"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/departments/{id}/rename"})
    public ResponseEntity<ApiResponse<Department>> updateDepartment(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Department updated").data(this.adminService.updateDepartment(id, body.get("name"), body.get("departmentCode"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/departments/{id}/toggle"})
    public ResponseEntity<ApiResponse<Department>> toggleDepartment(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean active = body.containsKey("enabled") ? !body.get("enabled").booleanValue() : body.getOrDefault("active", false);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Department status updated").data(this.adminService.activeepartment(id, active)).timestamp(LocalDateTime.now()).build());
    }

    @DeleteMapping(value={"/departments/{id}"})
    @PreAuthorize(value="hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        this.adminService.permanentDeleteDepartment(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Department permanently deleted").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/batches"})
    @PreAuthorize(value="hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<Object>> getBatches(@RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size) {
        if (page != null && size != null) {
            PageRequest pageable = PageRequest.of((int)page, (int)size, (Sort)Sort.by((String[])new String[]{"id"}).descending());
            return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batches fetched (paginated)").data(this.adminService.getAllBatches((Pageable)pageable)).timestamp(LocalDateTime.now()).build());
        }
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batches fetched").data(this.adminService.getAllBatches()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/batches/detailed"})
    @PreAuthorize(value="hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<BatchDTO>>> getBatchesDetailed(@RequestParam(required=false) String status) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batches fetched").data(this.adminService.getBatchesDetailed(status)).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/batches/{id}"})
    public ResponseEntity<ApiResponse<Batch>> editBatch(@PathVariable Long id, @Valid @RequestBody BatchRequest body) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batch updated").data(this.adminService.editBatch(id, body.getName(), body.getBatchYear(), body.getNote(), body.getDepartmentIds())).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/batches/{id}/students"})
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getBatchStudents(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batch students fetched").data(this.adminService.getBatchStudents(id)).timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/batches"})
    public ResponseEntity<ApiResponse<Batch>> addBatch(@Valid @RequestBody BatchRequest body) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body(ApiResponse.builder().success(true).message("Batch created").data(this.adminService.addBatch(body.getName(), body.getBatchYear(), body.getNote(), body.getDepartmentIds())).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/batches/{id}/rename"})
    public ResponseEntity<ApiResponse<Batch>> renameBatch(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batch renamed").data(this.adminService.renameBatch(id, body.get("name"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/batches/{id}/toggle"})
    public ResponseEntity<ApiResponse<Batch>> toggleBatch(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean active = body.containsKey("active") ? !body.get("active").booleanValue() : body.getOrDefault("active", false);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batch status updated").data(this.adminService.archiveBatch(id, active)).timestamp(LocalDateTime.now()).build());
    }

    @DeleteMapping(value={"/batches/{id}"})
    @PreAuthorize(value="hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteBatch(@PathVariable Long id) {
        this.adminService.permanentDeleteBatch(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batch permanently deleted").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/attendance/unlock"})
    public ResponseEntity<ApiResponse<Void>> unlockAttendance(@RequestBody Map<String, Object> body) {
        LocalDate date = LocalDate.parse((String)body.get("date"));
        Session session = Session.valueOf((String)body.get("session"));
        boolean unlocked = (Boolean)body.get("unlocked");
        String reason = (String)body.get("reason");
        Long teacherId = body.get("teacherId") != null && !body.get("teacherId").toString().isEmpty() ? Long.valueOf(body.get("teacherId").toString()) : null;
        Double durationHours = body.get("durationHours") != null && !body.get("durationHours").toString().isEmpty() ? Double.valueOf(body.get("durationHours").toString()) : null;
        this.adminService.unlockSession(date, session, unlocked, reason, teacherId, durationHours);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Attendance lock state updated").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/attendance/lock-status"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLockStatus(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date, @RequestParam Session session) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Lock status fetched").data(this.adminService.getLockStatus(date, session)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/reports/daily"})
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getDailyReport(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date, @RequestParam(required=false) Session session, @RequestParam(required=false) Long departmentId, @RequestParam(required=false) Long sectionId, @RequestParam(required=false) Long batchId, @RequestParam(required=false) Integer academicYear, @RequestParam(required=false) Boolean eveningClassEnabled, @RequestParam(required=false) String status) {
        LocalDate day = date != null ? date : LocalDate.now();
        List<AttendanceResponse> data = this.adminService.filterAttendance(day, day, session, departmentId, sectionId, batchId, academicYear, eveningClassEnabled, AdminService.parseStatus(status));
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Daily report fetched").data(data).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/reports/monthly"})
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMonthlyReport(@RequestParam Integer month, @RequestParam Integer year, @RequestParam(required=false) Long departmentId, @RequestParam(required=false) Long sectionId, @RequestParam(required=false) Long batchId, @RequestParam(required=false) Session session, @RequestParam(required=false) Integer academicYear, @RequestParam(required=false) Boolean eveningClassEnabled, @RequestParam(required=false) String status) {
        LocalDate[] range = AdminService.monthRange(month, year);
        List<AttendanceResponse> data = this.adminService.filterAttendance(range[0], range[1], session, departmentId, sectionId, batchId, academicYear, eveningClassEnabled, AdminService.parseStatus(status));
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Monthly report fetched").data(data).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/attendance/search"})
    public ResponseEntity<ApiResponse<Page<AttendanceResponse>>> searchAttendance(
            @RequestParam(required=false) String studentName,
            @RequestParam(required=false) String registerNumber,
            @RequestParam(required=false) Long departmentId,
            @RequestParam(required=false) Long batchId,
            @RequestParam(required=false) Long sectionId,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required=false) Integer month,
            @RequestParam(required=false) Integer year,
            @RequestParam(required=false) Integer academicYear,
            @RequestParam(required=false) Session session,
            @RequestParam(required=false) String status,
            @RequestParam(required=false) Boolean eveningClassEnabled,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="10") int size) {
        log.info("Searching attendance records, page: {}, size: {}", page, size);
        PageRequest pageable = PageRequest.of(page, size, Sort.by("date").descending().and(Sort.by("session").ascending()));
        LocalDate effectiveFrom = fromDate;
        LocalDate effectiveTo = toDate;
        if (month != null) {
            int calYear = (year != null ? year : (date != null ? date.getYear() : LocalDate.now().getYear()));
            LocalDate[] range = AdminService.monthRange(month, calYear);
            effectiveFrom = range[0];
            effectiveTo = range[1];
        } else if (effectiveFrom == null && effectiveTo == null && date != null) {
            effectiveFrom = date;
            effectiveTo = date;
        }
        Page<AttendanceResponse> results = this.adminService.searchAttendance(studentName, registerNumber, departmentId, batchId, sectionId, effectiveFrom, effectiveTo, academicYear, session, AdminService.parseStatus(status), eveningClassEnabled, pageable);
        return ResponseEntity.ok(ApiResponse.<Page<AttendanceResponse>>builder().success(true).message("Search results fetched successfully").data(results).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/attendance/{id}"})
    public ResponseEntity<ApiResponse<Void>> updateAttendance(@PathVariable Long id, @RequestBody Map<String, String> body) {
        // Rule 9.1 & 13.11: Attendance logs are read-only. Direct modification is rejected.
        throw new CustomException("Attendance logs are read-only. Direct modification is not permitted. Use attendance corrections.", HttpStatus.FORBIDDEN);
    }

    @DeleteMapping(value={"/attendance/{id}"})
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@PathVariable Long id) {
        // Rule 9.1 & 13.11: Attendance logs are read-only. Direct modification is rejected.
        throw new CustomException("Attendance logs are read-only. Direct modification is not permitted. Use attendance corrections.", HttpStatus.FORBIDDEN);
    }

    @GetMapping(value={"/audit-logs"})
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogs(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        log.info("Fetching audit logs, page: {}, size: {}", (Object)page, (Object)size);
        PageRequest pageable = PageRequest.of((int)page, (int)size, (Sort)Sort.by((String[])new String[]{"timestamp"}).descending());
        Page<AuditLog> results = this.adminService.getAuditLogs((Pageable)pageable);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Audit logs fetched successfully").data(results).timestamp(LocalDateTime.now()).build());
    }

    @DeleteMapping(value={"/students/{id}"})
    @PreAuthorize(value="hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        log.info("Admin requesting to delete student ID: {}", (Object)id);
        this.adminService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Student deleted successfully").timestamp(LocalDateTime.now()).build());
    }

    @DeleteMapping(value={"/teachers/{id}"})
    @PreAuthorize(value="hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTeacher(@PathVariable Long id) {
        log.info("Admin requesting to delete teacher ID: {}", (Object)id);
        this.adminService.deleteTeacher(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Teacher deleted successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/students/{id}/restore"})
    public ResponseEntity<ApiResponse<Void>> restoreStudent(@PathVariable Long id) {
        log.info("Admin requesting to restore student ID: {}", (Object)id);
        this.adminService.restoreStudent(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Student restored successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/teachers/{id}/restore"})
    public ResponseEntity<ApiResponse<Void>> restoreTeacher(@PathVariable Long id) {
        log.info("Admin requesting to restore teacher ID: {}", (Object)id);
        this.adminService.restoreTeacher(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Teacher restored successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/departments/{id}/restore"})
    public ResponseEntity<ApiResponse<Void>> restoreDepartment(@PathVariable Long id) {
        log.info("Admin requesting to restore department ID: {}", (Object)id);
        this.adminService.restoreDepartment(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Department restored successfully").timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/batches/{id}/restore"})
    public ResponseEntity<ApiResponse<Void>> restoreBatch(@PathVariable Long id) {
        log.info("Admin requesting to restore batch ID: {}", (Object)id);
        this.adminService.restoreBatch(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Batch restored successfully").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/departments/{id}/sections"})
    @PreAuthorize(value="hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<Section>>> getDepartmentSections(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Department sections fetched").data(this.adminService.getDepartmentSections(id)).timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/departments/{id}/sections"})
    public ResponseEntity<ApiResponse<Section>> addDepartmentSection(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body(ApiResponse.builder().success(true).message("Section created").data(this.adminService.addSection(id, body.get("name"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/sections/{id}"})
    public ResponseEntity<ApiResponse<Section>> renameSection(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Section renamed").data(this.adminService.renameSection(id, body.get("name"))).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/sections/{id}/archive"})
    public ResponseEntity<ApiResponse<Section>> archiveSection(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Section status updated").data(this.adminService.archiveSection(id)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/settings"})
    public ResponseEntity<ApiResponse<Map<String, String>>> getAllSettings() {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Settings fetched").data(this.adminService.getAllSettings()).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/settings/{key}"})
    public ResponseEntity<ApiResponse<String>> getSetting(@PathVariable String key) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Setting fetched").data(this.adminService.getSetting(key)).timestamp(LocalDateTime.now()).build());
    }

    @PutMapping(value={"/settings/{key}"})
    public ResponseEntity<ApiResponse<Void>> saveSetting(@PathVariable String key, @RequestBody Map<String, String> body) {
        String val = body.containsKey("value") ? body.get("value") : body.get("settingValue");
        this.adminService.saveSetting(key, val);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Setting updated").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/attendance/unmarked"})
    @PreAuthorize(value="hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<UnmarkedAttendanceResponse>> getUnmarkedAttendance(
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) jjcet.attendance.entity.Session session,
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

    @Generated
    public AdminController(AdminService adminService, AttendanceRepository attendanceRepository, StudentRepository studentRepository, AuditService auditService) {
        this.adminService = adminService;
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.auditService = auditService;
    }
}
