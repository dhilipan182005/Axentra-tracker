package jjcet.attendance.service;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import jjcet.attendance.dto.response.UnmarkedAttendanceResponse;
import jjcet.attendance.dto.response.UnmarkedStudentDto;
import jjcet.attendance.dto.request.EditStudentRequest;
import jjcet.attendance.dto.request.EditTeacherRequest;
import jjcet.attendance.dto.request.RegisterStudentRequest;
import jjcet.attendance.dto.request.RegisterTeacherRequest;
import jjcet.attendance.dto.request.UpdateUserRoleRequest;
import jjcet.attendance.dto.response.AdminAnalyticsResponse;
import jjcet.attendance.dto.response.AdminStatsResponse;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.dto.response.BatchAnalyticsResponse;
import jjcet.attendance.dto.response.BatchDTO;
import jjcet.attendance.dto.response.CoAdminScopeDto;
import jjcet.attendance.dto.response.DepartmentAnalyticsResponse;
import jjcet.attendance.dto.response.MonthlyAnalyticsResponse;
import jjcet.attendance.dto.response.RecentActivityResponse;
import jjcet.attendance.dto.response.SessionAnalyticsResponse;
import jjcet.attendance.dto.response.StudentDTO;
import jjcet.attendance.dto.response.TeacherDTO;
import jjcet.attendance.dto.response.UserAccessDto;
import jjcet.attendance.dto.response.WeeklyTrendResponse;
import jjcet.attendance.entity.AdminPermission;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.AttendanceSession;
import jjcet.attendance.entity.AttendanceUnlock;
import jjcet.attendance.entity.AuditLog;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.BatchDepartment;
import jjcet.attendance.entity.CoAdminPermission;
import jjcet.attendance.entity.CoAdminScope;
import jjcet.attendance.entity.CoAdminScopeType;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Organization;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.StudentBatch;
import jjcet.attendance.entity.SystemSetting;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.TeacherSectionAccess;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.AttendanceSessionRepository;
import jjcet.attendance.repository.AttendanceUnlockRepository;
import jjcet.attendance.repository.AuditLogRepository;
import jjcet.attendance.repository.BatchDepartmentRepository;
import jjcet.attendance.repository.BatchRepository;
import jjcet.attendance.repository.CoAdminPermissionRepository;
import jjcet.attendance.repository.CoAdminScopeRepository;
import jjcet.attendance.repository.DepartmentRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.StudentBatchRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.SystemSettingRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.service.AuditService;
import jjcet.attendance.service.RegistrationNumberService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AdminService.class);
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceUnlockRepository attendanceUnlockRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;
    private final AuditLogRepository auditLogRepository;
    private final SectionRepository sectionRepository;
    private final TeacherSectionAccessRepository teacherSectionAccessRepository;
    private final BatchDepartmentRepository batchDepartmentRepository;
    private final StudentBatchRepository studentBatchRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final RegistrationNumberService registrationNumberService;
    private final SystemSettingRepository systemSettingRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private TeacherScopeResolutionService scopeResolutionService;
    @org.springframework.beans.factory.annotation.Autowired
    private OrganizationService organizationService;
    @org.springframework.beans.factory.annotation.Autowired
    private CoAdminPermissionRepository coAdminPermissionRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private CoAdminScopeRepository coAdminScopeRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private CoAdminScopeService coAdminScopeService;

    private Role parseRoleAlias(String rawRole) {
        if (rawRole == null || rawRole.isBlank()) {
            return Role.USER;
        }
        String norm = rawRole.trim().toUpperCase();
        if ("TEACHER".equals(norm) || "USER".equals(norm)) {
            return Role.USER;
        }
        if ("CO_ADMIN".equals(norm) || "CO-ADMIN".equals(norm)) {
            return Role.CO_ADMIN;
        }
        if ("ADMIN".equals(norm)) {
            return Role.ADMIN;
        }
        throw new CustomException("Unknown role: " + rawRole, HttpStatus.BAD_REQUEST);
    }

    public void verifyCurrentAdminPassword(String adminPassword) {
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actorName = auth != null ? auth.getName() : null;
        User actor = actorName != null ? this.userRepository.findByUserIdIgnoreCase(actorName).orElse(null) : null;
        if (actor == null || actor.getRole() != Role.ADMIN || "demo".equalsIgnoreCase(actor.getUserId())) {
            throw new CustomException("Valid administrator password is required to modify roles or access permissions", HttpStatus.FORBIDDEN);
        }
        if (adminPassword == null || adminPassword.isBlank()
                || !this.passwordEncoder.matches(adminPassword, actor.getPassword())) {
            throw new CustomException("Valid administrator password is required to modify roles or access permissions", HttpStatus.FORBIDDEN);
        }
    }

    @Transactional
    public void assignRole(String userId, Role newRole, String adminPassword) {
        this.verifyCurrentAdminPassword(adminPassword);
        User user = this.userRepository.findByUserIdIgnoreCase(userId).orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
        Role oldRole = user.getRole();
        if (oldRole == Role.ADMIN && newRole != Role.ADMIN && this.userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1L) {
            throw new CustomException("You cannot remove the last active Admin.", HttpStatus.FORBIDDEN, "LAST_ACTIVE_ADMIN_PROTECTED");
        }
        user.setRole(newRole);
        this.userRepository.save(user);
        this.teacherRepository.findByUserId(user.getId()).ifPresent(t -> {
            t.setAccessType(newRole.name());
            this.teacherRepository.save(t);
        });
        this.auditService.logAction("Access Changed: User " + userId + " changed from " + String.valueOf((Object)oldRole) + " to " + String.valueOf((Object)newRole));
    }

    @Transactional
    public String createStudent(RegisterStudentRequest request) {
        log.info("Creating student with register number: {}", (Object)request.getRegisterNumber());
        String registerNumber = this.normalizeUpper(this.require(request.getRegisterNumber(), "Register number required"));
        this.validateStudent(request, registerNumber);
        RegistrationNumberService.ParsedRegistrationNumber parsed = this.registrationNumberService.parse(registerNumber);
        Department department = (Department)this.departmentRepository.findById(request.getDepartmentId()).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertDepartmentAccess(department.getId());
        }
        if (!department.isActive()) {
            throw new CustomException("Department is inactive", HttpStatus.BAD_REQUEST);
        }
        if (parsed.departmentCode != null && !parsed.departmentCode.isEmpty() && (department.getDepartmentCode() == null || !parsed.departmentCode.equalsIgnoreCase(department.getDepartmentCode()))) {
            throw new CustomException("Registration number does not match the department.", HttpStatus.BAD_REQUEST);
        }
        boolean requireSection = this.systemSettingRepository.findBySettingKey("REQUIRE_SECTION_STUDENT")
                .map(s -> "true".equalsIgnoreCase(s.getSettingValue()) || "yes".equalsIgnoreCase(s.getSettingValue()))
                .orElse(false);
        if (requireSection && request.getSectionId() == null) {
            throw new CustomException("Section is required for student registration.", HttpStatus.BAD_REQUEST);
        }
        Section section = null;
        if (request.getSectionId() != null) {
            section = (Section)this.sectionRepository.findById(request.getSectionId()).orElseThrow(() -> new CustomException("Section not found", HttpStatus.NOT_FOUND));
            if (this.coAdminScopeService != null) {
                this.coAdminScopeService.assertSectionAccess(section);
            }
        }
        Organization org = this.organizationService != null ? this.organizationService.getActiveOrganization() : null;
        Student student = Student.builder().studentName(request.getName()).registerNumber(registerNumber).gender(request.getGender()).department(department).section(section).academicYear(request.getYear()).eveningClassEnabled(request.isEveningClassEnabled()).hosteller(request.isHosteller()).active(request.isActive()).organization(org).build();
        Student savedStudent = (Student)this.studentRepository.save(student);
        if (request.getBatchIds() != null) {
            for (Long batchId : request.getBatchIds()) {
                Batch batch = (Batch)this.batchRepository.findById(batchId).orElseThrow(() -> new CustomException("Batch not found: " + batchId, HttpStatus.NOT_FOUND));
                if (!batch.isActive()) {
                    throw new CustomException("Batch is inactive: " + batch.getName(), HttpStatus.BAD_REQUEST);
                }
                this.studentBatchRepository.save(StudentBatch.builder().student(savedStudent).batch(batch).build());
            }
        }
        this.auditService.logAction("Student Created: Register " + registerNumber + ", Department " + department.getName());
        return "Student created successfully";
    }

    @Transactional
    public String createTeacher(RegisterTeacherRequest request) {
        this.verifyCurrentAdminPassword(request.getAdminPassword());
        String gender;
        String rawEmail;
        String email;
        String empId = request.getEmployeeId();
        if (empId == null || empId.isBlank()) {
            long nextNum = this.teacherRepository.count() + 1L;
            while (this.teacherRepository.existsByEmployeeIdIgnoreCase(String.format("TCH-%04d", nextNum))) {
                ++nextNum;
            }
            empId = String.format("TCH-%04d", nextNum);
        } else {
            empId = this.normalizeUpper(empId);
            this.validateTeacher(empId);
        }
        String fullName = this.normalizeText(request.getName());
        if (fullName != null) {
            fullName = fullName.toUpperCase();
        }
        if (!(email = this.normalizeUserId(this.require(rawEmail = request.getUserId() != null && !request.getUserId().isBlank() ? request.getUserId() : request.getEmail(), "Email required"))).contains("@") || !email.contains(".")) {
            throw new CustomException("Enter a valid official email address.", HttpStatus.BAD_REQUEST);
        }
        if (this.teacherRepository.existsByEmailIgnoreCase(email) || this.userRepository.existsByUserIdIgnoreCase(email)) {
            throw new CustomException("Email already exists in users record", HttpStatus.BAD_REQUEST);
        }
        if (request.getPassword() == null || request.getPassword().trim().length() < 6) {
            throw new CustomException("Password must be at least 6 characters.", HttpStatus.BAD_REQUEST);
        }
        Role forcedRole = this.parseRoleAlias(request.getAccessType());
        User user = this.createUserInternal(fullName, email, request.getPassword().trim(), forcedRole);
        user.setEmail(email);
        user.setOperatorModeEnabled(true);
        if (this.organizationService != null) {
            user.setOrganization(this.organizationService.getActiveOrganization());
        }
        this.userRepository.save(user);
        Department department = null;
        if (request.getDepartmentId() != null) {
            department = this.departmentRepository.findById(request.getDepartmentId()).orElse(null);
        }
        gender = (gender = request.getGender()) != null && !gender.isBlank() ? gender.trim().toUpperCase() : null;
        Teacher teacher = Teacher.builder().user(user).employeeId(empId).email(email).fullName(fullName).department(department).accessType(forcedRole.name()).gender(gender).active(true).build();
        this.teacherRepository.save(teacher);
        this.auditService.logAction("User/Teacher Created: Employee ID " + empId + " (" + forcedRole.name() + ")");
        return "Teacher created successfully";
    }

    @Transactional
    public void updateStudent(Long id, EditStudentRequest request) {
        Student student = (Student)this.studentRepository.findById(id).orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertStudentAccess(student);
        }
        RegistrationNumberService.ParsedRegistrationNumber parsed = this.registrationNumberService.parse(student.getRegisterNumber());
        Department department = (Department)this.departmentRepository.findById(request.getDepartmentId()).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertDepartmentAccess(department.getId());
        }
        if (!department.isActive()) {
            throw new CustomException("Department is inactive", HttpStatus.BAD_REQUEST);
        }
        if (parsed.departmentCode != null && !parsed.departmentCode.isEmpty() && (department.getDepartmentCode() == null || !parsed.departmentCode.equalsIgnoreCase(department.getDepartmentCode()))) {
            throw new CustomException("Registration number does not match the department.", HttpStatus.BAD_REQUEST);
        }
        student.setStudentName(this.normalizeText(request.getName()));
        if (request.getGender() != null) {
            student.setGender(request.getGender());
        }
        student.setDepartment(department);
        if (request.getSectionId() != null) {
            Section section = (Section)this.sectionRepository.findById(request.getSectionId()).orElseThrow(() -> new CustomException("Section not found", HttpStatus.NOT_FOUND));
            if (this.coAdminScopeService != null) {
                this.coAdminScopeService.assertSectionAccess(section);
            }
            student.setSection(section);
        } else {
            student.setSection(null);
        }
        student.setAcademicYear(request.getYear());
        boolean oldEveningClassEnabled = student.getEveningClassEnabled() != null ? student.getEveningClassEnabled() : false;
        boolean newEveningClassEnabled = request.isEveningClassEnabled();
        student.setEveningClassEnabled(newEveningClassEnabled);
        student.setHosteller(request.isHosteller());
        student.setActive(request.isActive());
        this.studentRepository.save(student);
        this.studentBatchRepository.deleteAll(this.studentBatchRepository.findByStudent(student));
        this.studentBatchRepository.flush();
        if (request.getBatchIds() != null) {
            for (Long batchId : request.getBatchIds()) {
                Batch memberBatch = (Batch)this.batchRepository.findById(batchId).orElseThrow(() -> new CustomException("Batch not found: " + batchId, HttpStatus.NOT_FOUND));
                if (!memberBatch.isActive()) {
                    throw new CustomException("Batch is inactive: " + memberBatch.getName(), HttpStatus.BAD_REQUEST);
                }
                this.studentBatchRepository.save(StudentBatch.builder().student(student).batch(memberBatch).build());
            }
        }
        if (oldEveningClassEnabled != newEveningClassEnabled) {
            this.auditService.logAction(String.format("Student Evening Access Updated\nOld Value: %s\nNew Value: %s", oldEveningClassEnabled ? "YES" : "NO", newEveningClassEnabled ? "YES" : "NO"));
        } else {
            this.auditService.logAction("Student Edited: Register " + student.getRegisterNumber());
        }
    }

    @Transactional
    public void updateTeacher(Long id, EditTeacherRequest request) {
        boolean isBootstrapAdmin;
        Teacher teacher = (Teacher)this.teacherRepository.findById(id).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
        String newFullName = this.normalizeText(request.getName());
        if (newFullName != null) {
            newFullName = newFullName.toUpperCase();
        }
        isBootstrapAdmin = "ADMIN001".equalsIgnoreCase(teacher.getEmployeeId()) || teacher.getUser() != null && "ADMIN001".equalsIgnoreCase(teacher.getUser().getUserId());
        if (isBootstrapAdmin) {
            teacher.setFullName(newFullName);
            if (request.getGender() != null && !request.getGender().isBlank()) {
                teacher.setGender(request.getGender().trim().toUpperCase());
            }
            if (teacher.getUser() != null) {
                teacher.getUser().setFullName(newFullName);
                this.userRepository.save(teacher.getUser());
            }
            this.teacherRepository.save(teacher);
            this.auditService.logAction("Bootstrap Admin Updated: " + newFullName);
            return;
        }
        String newEmpId = (request.getEmployeeId() != null && !request.getEmployeeId().isBlank())
                ? this.normalizeUpper(request.getEmployeeId())
                : teacher.getEmployeeId();
        if (!teacher.getEmployeeId().equalsIgnoreCase(newEmpId) && this.teacherRepository.existsByEmployeeIdIgnoreCase(newEmpId)) {
            throw new CustomException("Employee ID already exists", HttpStatus.BAD_REQUEST);
        }
        String newEmail = this.normalizeUserId(this.require(request.getEmail(), "Email required"));
        if (!teacher.getEmail().equalsIgnoreCase(newEmail) && this.teacherRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new CustomException("Email already exists", HttpStatus.BAD_REQUEST);
        }
        teacher.setFullName(newFullName);
        teacher.setEmployeeId(newEmpId);
        teacher.setEmail(newEmail);
        teacher.setActive(request.isActive());
        if (request.getGender() != null && !request.getGender().isBlank()) {
            teacher.setGender(request.getGender().trim().toUpperCase());
        }
        if (request.getDepartmentId() != null) {
            Department department = (Department)this.departmentRepository.findById(request.getDepartmentId()).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
            teacher.setDepartment(department);
        }
        User user = teacher.getUser();
        if (!request.isActive() && user.isActive() && user.getRole() == Role.ADMIN && this.userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1L) {
            throw new CustomException("You cannot deactivate the last active Admin.", HttpStatus.FORBIDDEN, "LAST_ACTIVE_ADMIN_PROTECTED");
        }
        user.setFullName(newFullName);
        user.setEmail(newEmail);
        user.setUserId(newEmail);
        user.setActive(request.isActive());
        if (request.getAccessType() != null && !request.getAccessType().isBlank()) {
            Role newRole = this.parseRoleAlias(request.getAccessType());
            if (user.getRole() == Role.ADMIN && newRole != Role.ADMIN && this.userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1L) {
                throw new CustomException("You cannot remove the last active Admin.", HttpStatus.FORBIDDEN, "LAST_ACTIVE_ADMIN_PROTECTED");
            }
            teacher.setAccessType(newRole.name());
            user.setRole(newRole);
        }
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            String newPwd = request.getNewPassword().trim();
            if (newPwd.length() < 6) {
                throw new CustomException("Password must be at least 6 characters.", HttpStatus.BAD_REQUEST);
            }
            user.setPassword(this.passwordEncoder.encode(newPwd));
        }
        this.teacherRepository.save(teacher);
        this.userRepository.save(user);
        this.auditService.logAction("Teacher Edited: Employee ID " + newEmpId);
    }

    public List<StudentDTO> getStudentsList(Long departmentId, Long batchId, Long sectionId, Integer academicYear, Boolean eveningClassEnabled, String searchQuery) {
        CoAdminScopeService.ResolvedAdminScope scope = this.coAdminScopeService != null
                ? this.coAdminScopeService.resolveCurrentScope()
                : CoAdminScopeService.ResolvedAdminScope.unrestricted();
        if (!scope.unrestricted) {
            if (departmentId != null && !scope.departmentIds.contains(departmentId)) {
                throw new CustomException("Access denied: department is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
            }
            if (sectionId != null && !scope.sectionIds.contains(sectionId)) {
                throw new CustomException("Access denied: section is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
            }
            if (batchId != null) {
                this.coAdminScopeService.assertBatchAccess(batchId);
            }
        }
        Specification<Student> spec = (root, query, cb) -> cb.conjunction();
        if (departmentId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId));
        }
        if (sectionId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("section").get("id"), sectionId));
        }
        if (batchId != null) {
            spec = spec.and((root, query, cb) -> {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<StudentBatch> sbRoot = sub.from(StudentBatch.class);
                sub.select(sbRoot.get("id"));
                sub.where(cb.and(cb.equal(sbRoot.get("student"), root), cb.equal(sbRoot.get("batch").get("id"), batchId)));
                return cb.exists(sub);
            });
        }
        if (academicYear != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("academicYear"), academicYear));
        }
        if (eveningClassEnabled != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("eveningClassEnabled"), eveningClassEnabled));
        }
        if (searchQuery != null && !searchQuery.isEmpty()) {
            String q = "%" + searchQuery.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(cb.like(cb.lower(root.get("studentName")), q), cb.like(cb.lower(root.get("registerNumber")), q)));
        }
        List<Student> students = this.studentRepository.findAll(spec, Sort.by("id").descending());
        if (!scope.unrestricted) {
            students = students.stream().filter(s -> this.coAdminScopeService.isStudentInScope(s, scope)).toList();
        }
        List<Long> studentIds = students.stream().map(Student::getId).toList();
        Map<Long, List<StudentDTO.BatchSummary>> batchesByStudentId = new HashMap<>();
        if (!studentIds.isEmpty()) {
            for (StudentBatch sb : this.studentBatchRepository.findByStudentIdIn(studentIds)) {
                batchesByStudentId.computeIfAbsent(sb.getStudent().getId(), k -> new ArrayList<>()).add(StudentDTO.BatchSummary.builder().id(sb.getBatch().getId()).name(sb.getBatch().getName()).build());
            }
        }
        return students.stream().map(student -> StudentDTO.builder().id(student.getId()).name(student.getStudentName()).registerNo(student.getRegisterNumber()).email(null).gender(student.getGender()).academicYear(student.getAcademicYear() != null ? String.valueOf(student.getAcademicYear()) : null).type(student.isHosteller() ? "HOSTEL" : "DAY_SCHOLAR").departmentId(student.getDepartment() != null ? student.getDepartment().getId() : null).departmentName(student.getDepartment() != null ? student.getDepartment().getName() : null).sectionId(student.getSection() != null ? student.getSection().getId() : null).sectionName(student.getSection() != null ? student.getSection().getSectionName() : null).batches(batchesByStudentId.getOrDefault(student.getId(), List.of())).eveningClassEnabled(Boolean.TRUE.equals(student.getEveningClassEnabled())).active(student.isActive()).build()).collect(Collectors.toList());
    }

    public List<TeacherDTO> getTeachersList(Long departmentId, String searchQuery) {
        Specification<Teacher> spec = (root, query, cb) -> cb.conjunction();
        if (searchQuery != null && !searchQuery.isEmpty()) {
            String q = "%" + searchQuery.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(cb.like(cb.lower(root.get("fullName")), q), cb.like(cb.lower(root.get("employeeId")), q)));
        }
        return this.teacherRepository.findAll(spec, Sort.by("id").descending()).stream().map(teacher -> {
            TeacherScopeResolutionService.ResolvedScopeSummary summary = this.scopeResolutionService != null ? this.scopeResolutionService.resolve(teacher) : null;
            int count = summary != null ? summary.getCount() : (int)this.teacherSectionAccessRepository.countByTeacher(teacher);
            String tooltip = summary != null ? summary.getTooltip() : count + " sections";
            List<Long> resolvedIds = summary != null ? summary.getResolvedSectionIds() : List.of();
            User u = teacher.getUser();
            String roleName = u != null && u.getRole() != null ? u.getRole().name() : (teacher.getAccessType() != null ? teacher.getAccessType() : "USER");
            return TeacherDTO.builder()
                    .id(teacher.getId())
                    .userId(u != null ? u.getId() : null)
                    .name(teacher.getFullName())
                    .employeeId(teacher.getEmployeeId())
                    .email(teacher.getEmail())
                    .gender(teacher.getGender() != null ? teacher.getGender() : "-")
                    .assignedSectionsCount(count)
                    .assignmentsTooltip(tooltip)
                    .assignmentsDescription(tooltip)
                    .resolvedSectionIds(resolvedIds)
                    .active(teacher.isActive())
                    .operatorModeEnabled(u == null || u.isOperatorModeEnabled())
                    .accessType(roleName)
                    .departmentName(teacher.getDesignation() != null ? teacher.getDesignation() : "N/A")
                    .createdAt(u != null && u.getCreatedAt() != null ? u.getCreatedAt().toString() : "N/A")
                    .updatedAt(u != null && u.getUpdatedAt() != null ? u.getUpdatedAt().toString() : "N/A")
                    .lastLogin("N/A")
                    .build();
        }).collect(Collectors.toList());
    }

    public List<Department> getAllDepartments() {
        List<Department> all = this.departmentRepository.findAll();
        CoAdminScopeService.ResolvedAdminScope scope = this.coAdminScopeService != null
                ? this.coAdminScopeService.resolveCurrentScope()
                : CoAdminScopeService.ResolvedAdminScope.unrestricted();
        if (scope.unrestricted) {
            return all;
        }
        return all.stream().filter(d -> scope.departmentIds.contains(d.getId())).toList();
    }

    public Page<Department> getAllDepartments(Pageable pageable) {
        return this.departmentRepository.findAll(pageable);
    }

    @CacheEvict(value={"departments"}, allEntries=true)
    @Transactional
    public Department addDepartment(String name, String departmentCode) {
        String trimmedCode;
        String trimmedName;
        trimmedName = name != null ? name.trim() : "";
        if (trimmedName.isEmpty()) {
            throw new CustomException("Department name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        trimmedCode = departmentCode != null ? departmentCode.trim() : "";
        if (trimmedCode.isEmpty()) {
            throw new CustomException("Department code cannot be empty", HttpStatus.BAD_REQUEST);
        }
        if (this.departmentRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new CustomException("Department already exists", HttpStatus.BAD_REQUEST);
        }
        if (this.departmentRepository.existsByDepartmentCodeIgnoreCase(trimmedCode)) {
            throw new CustomException("Department code already exists", HttpStatus.BAD_REQUEST);
        }
        Organization org = this.organizationService != null ? this.organizationService.getActiveOrganization() : null;
        Department department = Department.builder().name(trimmedName).departmentCode(trimmedCode).active(true).organization(org).build();
        Department saved = (Department)this.departmentRepository.save(department);
        this.auditService.logAction("Department Added: " + trimmedName + " (" + trimmedCode + ")");
        return saved;
    }

    @CacheEvict(value={"departments"}, allEntries=true)
    @Transactional
    public Department updateDepartment(Long id, String name, String departmentCode) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertDepartmentAccess(id);
        }
        String trimmedCode;
        String trimmedName;
        trimmedName = name != null ? name.trim() : "";
        if (trimmedName.isEmpty()) {
            throw new CustomException("Department name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        trimmedCode = departmentCode != null ? departmentCode.trim() : "";
        if (trimmedCode.isEmpty()) {
            throw new CustomException("Department code cannot be empty", HttpStatus.BAD_REQUEST);
        }
        Department department = (Department)this.departmentRepository.findById(id).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        if (!department.getName().equalsIgnoreCase(trimmedName) && this.departmentRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new CustomException("Department with that name already exists", HttpStatus.BAD_REQUEST);
        }
        if (!trimmedCode.equalsIgnoreCase(department.getDepartmentCode()) && this.departmentRepository.existsByDepartmentCodeIgnoreCase(trimmedCode)) {
            throw new CustomException("Department code already exists", HttpStatus.BAD_REQUEST);
        }
        String oldName = department.getName();
        String oldCode = department.getDepartmentCode();
        department.setName(trimmedName);
        department.setDepartmentCode(trimmedCode);
        Department saved = (Department)this.departmentRepository.save(department);
        this.auditService.logAction("Department Updated: " + oldName + " (" + oldCode + ") -> " + trimmedName + " (" + trimmedCode + ")");
        return saved;
    }

    @CacheEvict(value={"departments"}, allEntries=true)
    @Transactional
    public Department setDepartmentActive(Long id, boolean active) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertDepartmentAccess(id);
        }
        Department department = (Department)this.departmentRepository.findById(id).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        department.setActive(active);
        Department saved = (Department)this.departmentRepository.save(department);
        this.auditService.logAction("Department " + (active ? "Activated" : "Archived") + ": " + department.getName());
        return saved;
    }

    public List<Batch> getAllBatches() {
        List<Batch> all = this.batchRepository.findAll();
        CoAdminScopeService.ResolvedAdminScope scope = this.coAdminScopeService != null
                ? this.coAdminScopeService.resolveCurrentScope()
                : CoAdminScopeService.ResolvedAdminScope.unrestricted();
        if (scope.unrestricted) {
            return all;
        }
        return all.stream().filter(b -> isBatchInScope(b.getId(), scope)).toList();
    }

    private boolean isBatchInScope(Long batchId, CoAdminScopeService.ResolvedAdminScope scope) {
        if (scope.unrestricted || scope.batchIds.contains(batchId)) {
            return true;
        }
        List<BatchDepartment> bds = this.batchDepartmentRepository.findByBatchId(batchId);
        return !bds.isEmpty() && bds.stream().anyMatch(bd -> scope.departmentIds.contains(bd.getDepartment().getId()));
    }

    public Page<Batch> getAllBatches(Pageable pageable) {
        return this.batchRepository.findAll(pageable);
    }

    public List<BatchDTO> getBatchesDetailed(String statusFilter) {
        List<Batch> batches = new ArrayList<>(this.getAllBatches());
        if (statusFilter == null) {
            statusFilter = "ACTIVE";
        }
        switch (statusFilter.toUpperCase()) {
            case "ACTIVE": {
                batches.removeIf(b -> !b.isActive());
                break;
            }
            case "ARCHIVED": {
                batches.removeIf(Batch::isActive);
                break;
            }
            case "ALL": {
                break;
            }
            default: {
                throw new CustomException("Invalid status filter: " + statusFilter, HttpStatus.BAD_REQUEST);
            }
        }
        Map<Long, List<BatchDTO.DepartmentSummary>> deptsByBatchId = new HashMap<>();
        for (BatchDepartment bd : this.batchDepartmentRepository.findAll()) {
            deptsByBatchId.computeIfAbsent(bd.getBatch().getId(), k -> new ArrayList<>()).add(BatchDTO.DepartmentSummary.builder().id(bd.getDepartment().getId()).name(bd.getDepartment().getName()).build());
        }
        Map<Long, Long> studentCountsByBatchId = new HashMap<>();
        for (Object[] row : this.studentBatchRepository.countActiveStudentsPerBatch(null)) {
            studentCountsByBatchId.put((Long)row[0], (Long)row[1]);
        }
        return batches.stream().sorted(Comparator.comparing(Batch::getId).reversed()).map(b -> BatchDTO.builder().id(b.getId()).name(b.getName()).batchYear(b.getBatchYear()).note(b.getNote()).departments(deptsByBatchId.getOrDefault(b.getId(), List.of())).studentCount(studentCountsByBatchId.getOrDefault(b.getId(), 0L)).active(b.isActive()).createdAt(b.getCreatedAt()).build()).toList();
    }

    @CacheEvict(value={"batches"}, allEntries=true)
    @Transactional
    public Batch editBatch(Long id, String name, Integer batchYear, String note, List<Long> departmentIds) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertBatchAccess(id);
        }
        boolean duplicate;
        Batch batch = (Batch)this.batchRepository.findById(id).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new CustomException("Batch name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        duplicate = batchYear != null ? this.batchRepository.existsByNameIgnoreCaseAndBatchYearAndIdNot(trimmed, batchYear, id) : this.batchRepository.existsByNameIgnoreCaseAndBatchYearIsNullAndIdNot(trimmed, id);
        if (duplicate) {
            throw new CustomException("Batch with that name and year already exists", HttpStatus.BAD_REQUEST);
        }
        String oldName = batch.getName();
        batch.setName(trimmed);
        batch.setBatchYear(batchYear);
        batch.setNote(note);
        Batch saved = (Batch)this.batchRepository.save(batch);
        this.batchDepartmentRepository.deleteByBatch(saved);
        this.batchDepartmentRepository.flush();
        if (departmentIds != null) {
            for (Long deptId : departmentIds) {
                Department dept = (Department)this.departmentRepository.findById(deptId).orElseThrow(() -> new CustomException("Department not found: " + deptId, HttpStatus.NOT_FOUND));
                this.batchDepartmentRepository.save(BatchDepartment.builder().batch(saved).department(dept).build());
            }
        }
        this.auditService.logAction("Batch Edited: " + oldName + " -> " + trimmed);
        return saved;
    }

    public List<StudentDTO> getBatchStudents(Long batchId) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertBatchAccess(batchId);
        }
        Batch batch = (Batch)this.batchRepository.findById(batchId).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        return this.studentBatchRepository.findByBatch(batch).stream().map(StudentBatch::getStudent).map(s -> StudentDTO.builder().id(s.getId()).name(s.getStudentName()).registerNo(s.getRegisterNumber()).departmentId(s.getDepartment() != null ? s.getDepartment().getId() : null).departmentName(s.getDepartment() != null ? s.getDepartment().getName() : null).sectionId(s.getSection() != null ? s.getSection().getId() : null).sectionName(s.getSection() != null ? s.getSection().getSectionName() : null).active(s.isActive()).build()).toList();
    }

    @CacheEvict(value={"batches"}, allEntries=true)
    @Transactional
    public Batch addBatch(String name, Integer batchYear, String note, List<Long> departmentIds) {
        boolean exists;
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new CustomException("Batch name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        exists = batchYear != null ? this.batchRepository.existsByNameIgnoreCaseAndBatchYear(trimmed, batchYear) : this.batchRepository.existsByNameIgnoreCaseAndBatchYearIsNull(trimmed);
        if (exists) {
            throw new CustomException("Batch with that name and year already exists", HttpStatus.BAD_REQUEST);
        }
        Organization org = this.organizationService != null ? this.organizationService.getActiveOrganization() : null;
        Batch batch = Batch.builder().name(trimmed).batchYear(batchYear).note(note).active(true).organization(org).build();
        Batch saved = (Batch)this.batchRepository.save(batch);
        if (departmentIds != null) {
            for (Long deptId : departmentIds) {
                Department dept = (Department)this.departmentRepository.findById(deptId).orElseThrow(() -> new CustomException("Department not found: " + deptId, HttpStatus.NOT_FOUND));
                this.batchDepartmentRepository.save(BatchDepartment.builder().batch(saved).department(dept).build());
            }
        }
        this.auditService.logAction("Batch Created: " + trimmed);
        return saved;
    }

    @CacheEvict(value={"batches"}, allEntries=true)
    @Transactional
    public Batch renameBatch(Long id, String name) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertBatchAccess(id);
        }
        boolean duplicate;
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new CustomException("Batch name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        Batch batch = (Batch)this.batchRepository.findById(id).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        duplicate = batch.getBatchYear() != null ? this.batchRepository.existsByNameIgnoreCaseAndBatchYearAndIdNot(trimmed, batch.getBatchYear(), id) : this.batchRepository.existsByNameIgnoreCaseAndBatchYearIsNullAndIdNot(trimmed, id);
        if (duplicate) {
            throw new CustomException("Batch with that name and year already exists", HttpStatus.BAD_REQUEST);
        }
        String oldName = batch.getName();
        batch.setName(trimmed);
        Batch saved = (Batch)this.batchRepository.save(batch);
        this.auditService.logAction("Batch Renamed: " + oldName + " -> " + trimmed);
        return saved;
    }

    @CacheEvict(value={"batches"}, allEntries=true)
    @Transactional
    public Batch archiveBatch(Long id, boolean active) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertBatchAccess(id);
        }
        Batch batch = (Batch)this.batchRepository.findById(id).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        batch.setActive(!active);
        Batch saved = (Batch)this.batchRepository.save(batch);
        this.auditService.logAction("Batch " + (active ? "Archived" : "Restored") + ": " + batch.getName());
        return saved;
    }

    @Transactional
    public void unlockSession(LocalDate date, Session session, boolean unlocked, String reason) {
        this.unlockSession(date, session, unlocked, reason, null, null);
    }

    @Transactional
    public void unlockSession(LocalDate date, Session session, boolean unlocked, String reason, Long teacherId, Number durationHours) {
        AttendanceUnlock unlock = this.attendanceUnlockRepository.findByDateAndSession(date, session).orElseGet(() -> AttendanceUnlock.builder().date(date).session(session).unlocked(true).build());
        if (unlocked && (reason == null || reason.trim().isEmpty())) {
            throw new CustomException("Please give a reason for unlocking this session.", HttpStatus.BAD_REQUEST);
        }
        unlock.setUnlocked(unlocked);
        unlock.setReason(unlocked ? reason.trim() : null);
        unlock.setTeacherId(unlocked ? teacherId : null);
        if (unlocked && durationHours != null && durationHours.doubleValue() > 0.0) {
            unlock.setExpiryTime(LocalDateTime.now().plusMinutes((long)(durationHours.doubleValue() * 60.0)));
        } else {
            unlock.setExpiryTime(null);
        }
        unlock.setUpdatedBy(this.auditService.getCurrentUserEmail());
        unlock.setUpdatedTime(LocalDateTime.now());
        this.attendanceUnlockRepository.save(unlock);
        this.auditService.logAction("Attendance Session " + (unlocked ? "Unlocked" : "Locked") + ": Date " + String.valueOf(date) + ", Session " + String.valueOf((Object)session) + (String)(unlocked ? ", Reason: " + reason.trim() : ""));
        log.info("Admin {} {} session {} on {} for reason: {}", new Object[]{unlock.getUpdatedBy(), unlocked ? "unlocked" : "locked", session, date, unlocked ? reason.trim() : "N/A"});
    }

    public Map<String, Object> getLockStatus(LocalDate date, Session session) {
        return this.attendanceUnlockRepository.findByDateAndSession(date, session).map(unlock -> {
            boolean isValid = unlock.isUnlocked();
            if (isValid && unlock.getExpiryTime() != null && LocalDateTime.now().isAfter(unlock.getExpiryTime())) {
                isValid = false;
            }
            HashMap<String, Object> map = new HashMap<String, Object>();
            map.put("unlocked", isValid);
            map.put("updatedBy", unlock.getUpdatedBy());
            map.put("updatedTime", unlock.getUpdatedTime());
            map.put("reason", unlock.getReason());
            map.put("teacherId", unlock.getTeacherId());
            map.put("expiryTime", unlock.getExpiryTime());
            return map;
        }).orElseGet(() -> {
            HashMap<String, Object> map = new HashMap<String, Object>();
            map.put("unlocked", true);
            return map;
        });
    }

    public AdminStatsResponse getAdminStats(Integer year) {
        log.info("Calculating total system stats");
        return AdminStatsResponse.builder().totalStudents(this.studentRepository.countByActiveTrue(year, null, null)).totalTeachers(this.teacherRepository.countByActiveTrue()).totalDepartments(this.departmentRepository.countByActiveTrue()).totalBatches(this.batchRepository.countByActiveTrue()).totalEveningEnabled(this.studentRepository.countEveningEnabled()).totalEveningDisabled(this.studentRepository.countEveningDisabled()).build();
    }

    private void assertAnalyticsFilterInScope(Long departmentId, Long batchId) {
        CoAdminScopeService.ResolvedAdminScope scope = this.coAdminScopeService != null
                ? this.coAdminScopeService.resolveCurrentScope()
                : CoAdminScopeService.ResolvedAdminScope.unrestricted();
        if (!scope.unrestricted) {
            if (departmentId != null && !scope.departmentIds.contains(departmentId)) {
                throw new CustomException("Access denied: department is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
            }
            if (batchId != null) {
                this.coAdminScopeService.assertBatchAccess(batchId);
            }
        }
    }

    public AdminAnalyticsResponse getAdminAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Long batchId, Session session) {
        assertAnalyticsFilterInScope(departmentId, batchId);
        double totalAbsentPct;
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start = startDate != null ? startDate : end;
        long totalStudents = this.studentRepository.countByActiveTrue(year, departmentId, batchId);
        long totalTeachers = this.teacherRepository.countByActiveTrue();
        long totalDepartments = this.departmentRepository.countByActiveTrue();
        long totalBatches = this.batchRepository.countByActiveTrue();
        long todayPresent = 0L;
        long todayAbsent = 0L;
        long todayLeave = 0L;
        List<Object[]> todayStats = this.attendanceRepository.countByStatusForDateRange(start, end, year, departmentId, batchId, session);
        for (Object[] row : todayStats) {
            Status s = (Status)((Object)row[0]);
            long count = (Long)row[1];
            if (s == Status.P || s == Status.OD) {
                todayPresent += count;
            } else if (s == Status.A) {
                todayAbsent += count;
            }
        }
        if (totalStudents > 0L && todayPresent + todayAbsent > totalStudents) {
            if (todayPresent > totalStudents) {
                todayPresent = totalStudents;
            }
            if (todayPresent + todayAbsent > totalStudents) {
                todayAbsent = totalStudents - todayPresent;
            }
        }
        double todayPct = this.calculatePercentage(todayPresent, todayAbsent);
        long weeklyPresent = 0L;
        long weeklyAbsent = 0L;
        List<Object[]> weeklyStats = this.attendanceRepository.countByStatusForDateRange(end.minusDays(6L), end, year, departmentId, batchId, session);
        for (Object[] row : weeklyStats) {
            Status s = (Status)((Object)row[0]);
            long count = (Long)row[1];
            if (s == Status.P || s == Status.OD) {
                weeklyPresent += count;
            } else if (s == Status.A) {
                weeklyAbsent += count;
            }
        }
        double weeklyPct = this.calculatePercentage(weeklyPresent, weeklyAbsent);
        long monthlyPresent = 0L;
        long monthlyAbsent = 0L;
        List<Object[]> monthlyStats = this.attendanceRepository.countByStatusForDateRange(end.withDayOfMonth(1), end, year, departmentId, batchId, session);
        for (Object[] row : monthlyStats) {
            Status s = (Status)((Object)row[0]);
            long count = (Long)row[1];
            if (s == Status.P || s == Status.OD) {
                monthlyPresent += count;
            } else if (s == Status.A) {
                monthlyAbsent += count;
            }
        }
        double monthlyPct = this.calculatePercentage(monthlyPresent, monthlyAbsent);
        long totalPresent = 0L;
        long totalAbsent = 0L;
        long totalLeave = 0L;
        List<Object[]> historicalStats = this.attendanceRepository.countAllByStatus(year, departmentId, batchId, session);
        for (Object[] row : historicalStats) {
            Status s = (Status)((Object)row[0]);
            long count = (Long)row[1];
            if (s == Status.P || s == Status.OD) {
                totalPresent += count;
            } else if (s == Status.A) {
                totalAbsent += count;
            }
        }
        double totalPresentPct = totalStudents > 0L ? (double)todayPresent / (double)totalStudents * 100.0 : 0.0;
        totalAbsentPct = totalStudents > 0L ? (double)todayAbsent / (double)totalStudents * 100.0 : 0.0;
        if (totalPresentPct + totalAbsentPct > 100.0) {
            double excess = totalPresentPct + totalAbsentPct - 100.0;
            totalAbsentPct -= excess;
        }
        return AdminAnalyticsResponse.builder().totalStudents(totalStudents).totalTeachers(totalTeachers).totalDepartments(totalDepartments).totalBatches(totalBatches).todayAttendancePercentage(todayPct).weeklyAttendancePercentage(weeklyPct).monthlyAttendancePercentage(monthlyPct).totalPresentPct(totalPresentPct).totalAbsentPct(totalAbsentPct).todayPresent(todayPresent).todayAbsent(todayAbsent).todayLeave(todayLeave).totalPresent(totalPresent).totalAbsent(totalAbsent).totalLeave(totalLeave).totalEveningEnabled(this.studentRepository.countEveningEnabled()).totalEveningDisabled(this.studentRepository.countEveningDisabled()).build();
    }

    public List<DepartmentAnalyticsResponse> getDepartmentAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long batchId, Session session) {
        assertAnalyticsFilterInScope(null, batchId);
        List<Department> departments = this.getAllDepartments();
        HashMap<Long, Long> studentCounts = new HashMap<Long, Long>();
        List<Object[]> studentRows = this.studentRepository.countStudentsPerDepartment(year);
        for (Object[] row : studentRows) {
            studentCounts.put((Long)row[0], (Long)row[1]);
        }
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start = startDate != null ? startDate : end.withDayOfMonth(1);
        List<Object[]> attendanceRows = this.attendanceRepository.countByDepartmentAndStatusForDateRange(start, end, year, batchId, session);
        Map<Long, Map<Status, Long>> deptAttendance = new HashMap<>();
        for (Object[] row : attendanceRows) {
            Long deptId = (Long)row[0];
            Status s = (Status)((Object)row[1]);
            Long count = (Long)row[2];
            deptAttendance.computeIfAbsent(deptId, k -> new HashMap<>()).put(s, count);
        }
        ArrayList<DepartmentAnalyticsResponse> result = new ArrayList<DepartmentAnalyticsResponse>();
        for (Department dept : departments) {
            long totalStu = studentCounts.getOrDefault(dept.getId(), 0L);
            Map<Status, Long> counts = deptAttendance.getOrDefault(dept.getId(), Collections.emptyMap());
            long present = counts.getOrDefault(Status.P, 0L) + counts.getOrDefault(Status.OD, 0L);
            long absent = counts.getOrDefault(Status.A, 0L);
            long leave = 0L;
            result.add(DepartmentAnalyticsResponse.builder().name(dept.getName()).presentPercentage(this.calculatePercentage(present, absent)).absentPercentage(this.calculatePercentage(absent, present)).leavePercentage(0.0).totalStudents(totalStu).presentCount(present).absentCount(absent).leaveCount(leave).build());
        }
        return result;
    }

    public List<BatchAnalyticsResponse> getBatchAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Session session) {
        assertAnalyticsFilterInScope(departmentId, null);
        List<Batch> batches = this.getAllBatches();
        HashMap<Long, Long> studentCounts = new HashMap<Long, Long>();
        List<Object[]> studentRows = this.studentBatchRepository.countActiveStudentsPerBatch(year);
        for (Object[] row : studentRows) {
            studentCounts.put((Long)row[0], (Long)row[1]);
        }
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start = startDate != null ? startDate : end.withDayOfMonth(1);
        List<Object[]> attendanceRows = this.attendanceRepository.countByBatchAndStatusForDateRange(start, end, year, departmentId, session);
        Map<Long, Map<Status, Long>> batchAttendance = new HashMap<>();
        for (Object[] row : attendanceRows) {
            Long batchId = (Long)row[0];
            Status s = (Status)((Object)row[1]);
            Long count = (Long)row[2];
            batchAttendance.computeIfAbsent(batchId, k -> new HashMap<>()).put(s, count);
        }
        ArrayList<BatchAnalyticsResponse> result = new ArrayList<BatchAnalyticsResponse>();
        for (Batch batch : batches) {
            long totalStu = studentCounts.getOrDefault(batch.getId(), 0L);
            Map<Status, Long> counts = batchAttendance.getOrDefault(batch.getId(), Collections.emptyMap());
            long present = counts.getOrDefault(Status.P, 0L) + counts.getOrDefault(Status.OD, 0L);
            long absent = counts.getOrDefault(Status.A, 0L);
            long leave = 0L;
            result.add(BatchAnalyticsResponse.builder().name(batch.getName()).totalStudents(totalStu).presentCount(present).absentCount(absent).leaveCount(leave).presentPercentage(this.calculatePercentage(present, absent)).absentPercentage(this.calculatePercentage(absent, present)).leavePercentage(0.0).build());
        }
        return result;
    }

    public List<SessionAnalyticsResponse> getDailySessionAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Long batchId, Session session) {
        assertAnalyticsFilterInScope(departmentId, batchId);
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start = startDate != null ? startDate : end;
        List<Object[]> rows = this.attendanceRepository.countBySessionAndStatusForDateRange(start, end, year, departmentId, batchId, session);
        Map<Session, Map<Status, Long>> sessionStats = new HashMap<>();
        for (Object[] row : rows) {
            Session ses = (Session)((Object)row[0]);
            Status s = (Status)((Object)row[1]);
            Long count = (Long)row[2];
            sessionStats.computeIfAbsent(ses, k -> new HashMap<>()).put(s, count);
        }
        ArrayList<SessionAnalyticsResponse> result = new ArrayList<SessionAnalyticsResponse>();
        for (Session ses : Session.values()) {
            Map<Status, Long> counts = sessionStats.getOrDefault(ses, Collections.emptyMap());
            long present = counts.getOrDefault(Status.P, 0L) + counts.getOrDefault(Status.OD, 0L);
            long absent = counts.getOrDefault(Status.A, 0L);
            long leave = 0L;
            result.add(SessionAnalyticsResponse.builder().sessionName(ses.name()).presentCount(present).absentCount(absent).leaveCount(leave).attendancePercentage(this.calculatePercentage(present, absent)).build());
        }
        return result;
    }

    public List<WeeklyTrendResponse> getWeeklyTrendAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Long batchId, Session session) {
        assertAnalyticsFilterInScope(departmentId, batchId);
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start = startDate != null ? startDate : end.minusDays(5L);
        List<Object[]> rows = this.attendanceRepository.countByDateAndStatusForDateRange(start, end, year, departmentId, batchId, session);
        Map<LocalDate, Map<Status, Long>> trendMap = new HashMap<>();
        for (Object[] row : rows) {
            LocalDate dt = (LocalDate)row[0];
            Status s = (Status)((Object)row[1]);
            Long count = (Long)row[2];
            trendMap.computeIfAbsent(dt, k -> new HashMap<>()).put(s, count);
        }
        ArrayList<WeeklyTrendResponse> result = new ArrayList<WeeklyTrendResponse>();
        LocalDate dt = start;
        while (!dt.isAfter(end)) {
            Map<Status, Long> counts = trendMap.getOrDefault(dt, Collections.emptyMap());
            long present = counts.getOrDefault(Status.P, 0L) + counts.getOrDefault(Status.OD, 0L);
            long absent = counts.getOrDefault(Status.A, 0L);
            long leave = 0L;
            result.add(WeeklyTrendResponse.builder().date(dt).dayOfWeek(dt.getDayOfWeek().name()).presentCount(present).absentCount(absent).leaveCount(leave).attendancePercentage(this.calculatePercentage(present, absent)).build());
            dt = dt.plusDays(1L);
        }
        return result;
    }

    public MonthlyAnalyticsResponse getMonthlyAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Long batchId, Session session) {
        assertAnalyticsFilterInScope(departmentId, batchId);
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start = startDate != null ? startDate : end.withDayOfMonth(1);
        List<Object[]> rows = this.attendanceRepository.countByStatusForDateRange(start, end, year, departmentId, batchId, session);
        long present = 0L;
        long absent = 0L;
        long leave = 0L;
        for (Object[] row : rows) {
            Status s = (Status)((Object)row[0]);
            Long count = (Long)row[1];
            if (s == Status.P || s == Status.OD) {
                present += count;
            } else if (s == Status.A) {
                absent += count;
            }
        }
        return MonthlyAnalyticsResponse.builder().averageAttendancePercentage(this.calculatePercentage(present, absent)).presentCount(present).absentCount(absent).leaveCount(leave).build();
    }

    public static Status parseStatus(String raw) {
        if (raw == null || raw.isBlank()) return null;
        switch (raw.trim().toUpperCase()) {
            case "P": case "PRESENT": return Status.P;
            case "A": case "ABSENT": return Status.A;
            case "OD": case "ON_DUTY": case "ON DUTY": return Status.OD;
            default: throw new CustomException("Unknown attendance status: " + raw, HttpStatus.BAD_REQUEST);
        }
    }

    public static LocalDate[] monthRange(int month, int year) {
        if (month < 1 || month > 12) throw new CustomException("Month must be between 1 and 12.", HttpStatus.BAD_REQUEST);
        LocalDate first = LocalDate.of(year, month, 1);
        return new LocalDate[] { first, first.withDayOfMonth(first.lengthOfMonth()) };
    }

    public List<AttendanceResponse> filterAttendance(LocalDate from, LocalDate to, Session session,
                                                     Long departmentId, Long sectionId, Long batchId,
                                                     Integer academicYear, Boolean eveningEnabled, Status status) {
        CoAdminScopeService.ResolvedAdminScope scope = this.coAdminScopeService != null
                ? this.coAdminScopeService.resolveCurrentScope()
                : CoAdminScopeService.ResolvedAdminScope.unrestricted();
        if (!scope.unrestricted) {
            if (departmentId != null && !scope.departmentIds.contains(departmentId)) {
                throw new CustomException("Access denied: department is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
            }
            if (sectionId != null && !scope.sectionIds.contains(sectionId)) {
                throw new CustomException("Access denied: section is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
            }
            if (batchId != null) {
                this.coAdminScopeService.assertBatchAccess(batchId);
            }
        }
        Specification<Attendance> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<Object, Object> studentJoin = root.join("student", JoinType.INNER);
            predicates.add(cb.between(root.get("date"), from, to));
            if (session != null) predicates.add(cb.equal(root.get("session"), session));
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (departmentId != null) predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            if (sectionId != null) predicates.add(cb.equal(root.get("sectionSnapshot").get("id"), sectionId));
            if (academicYear != null) predicates.add(cb.equal(studentJoin.get("academicYear"), academicYear));
            if (eveningEnabled != null) predicates.add(cb.equal(studentJoin.get("eveningClassEnabled"), eveningEnabled));
            if (batchId != null) {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<StudentBatch> sbRoot = sub.from(StudentBatch.class);
                sub.select(sbRoot.get("id")).where(cb.and(
                        cb.equal(sbRoot.get("student"), studentJoin),
                        cb.equal(sbRoot.get("batch").get("id"), batchId)));
                predicates.add(cb.exists(sub));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        List<Attendance> rows = attendanceRepository.findAll(spec, Sort.by("date").ascending().and(Sort.by("session").ascending()));
        if (!scope.unrestricted) {
            rows = rows.stream().filter(a -> this.coAdminScopeService.isStudentInScope(a.getStudent(), scope)).toList();
        }
        return rows.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<AttendanceResponse> getDailyReport(LocalDate date, Session session, Long departmentId, Integer academicYear) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return filterAttendance(targetDate, targetDate, session, departmentId, null, null, academicYear, null, null);
    }

    public List<AttendanceResponse> getMonthlyReport(Integer month, Integer calendarYear, Long departmentId, Integer academicYear) {
        List<Attendance> logs = this.attendanceRepository.findMonthlyReportData(month, calendarYear, departmentId, academicYear);
        return logs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private AttendanceResponse mapToResponse(Attendance a) {
        return AttendanceResponse.builder().id(a.getId()).studentId(a.getStudent().getId()).registerNumber(a.getStudent().getRegisterNumber()).studentName(a.getStudent().getStudentName()).date(a.getDate()).session(a.getSession()).status(a.getStatus()).eveningClassEnabled(a.getStudent().getEveningClassEnabled()).markedBy(a.getMarkedBy() != null ? a.getMarkedBy().getUser().getFullName() : "System").build();
    }

    public Page<AttendanceResponse> searchAttendance(String studentName, String registerNumber, Long departmentId, Long batchId, Long sectionId, LocalDate date, Session session, Status status, Boolean eveningClassEnabled, Pageable pageable) {
        CoAdminScopeService.ResolvedAdminScope scope = this.coAdminScopeService != null
                ? this.coAdminScopeService.resolveCurrentScope()
                : CoAdminScopeService.ResolvedAdminScope.unrestricted();
        if (!scope.unrestricted) {
            if (departmentId != null && !scope.departmentIds.contains(departmentId)) {
                throw new CustomException("Access denied: department is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
            }
            if (sectionId != null && !scope.sectionIds.contains(sectionId)) {
                throw new CustomException("Access denied: section is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
            }
            if (batchId != null) {
                this.coAdminScopeService.assertBatchAccess(batchId);
            }
        }
        Specification<Attendance> spec = (root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<Predicate>();
            boolean needStudentJoin = (studentName != null && !studentName.isBlank())
                    || (registerNumber != null && !registerNumber.isBlank())
                    || departmentId != null || batchId != null || sectionId != null
                    || eveningClassEnabled != null || !scope.unrestricted;
            if (needStudentJoin) {
                Join<Attendance, Student> studentJoin = root.join("student", JoinType.INNER);
                if (studentName != null && !studentName.isBlank()) {
                    predicates.add(cb.like(cb.lower(studentJoin.get("studentName")), "%" + studentName.toLowerCase() + "%"));
                }
                if (registerNumber != null && !registerNumber.isBlank()) {
                    predicates.add(cb.like(cb.lower(studentJoin.get("registerNumber")), "%" + registerNumber.toLowerCase() + "%"));
                }
                if (departmentId != null) {
                    predicates.add(cb.equal(studentJoin.get("department").get("id"), departmentId));
                }
                if (sectionId != null) {
                    predicates.add(cb.equal(studentJoin.get("section").get("id"), sectionId));
                }
                if (batchId != null) {
                    Subquery<Long> sub = query.subquery(Long.class);
                    Root<StudentBatch> sbRoot = sub.from(StudentBatch.class);
                    sub.select(sbRoot.get("id"));
                    sub.where(cb.and(cb.equal(sbRoot.get("student"), studentJoin), cb.equal(sbRoot.get("batch").get("id"), batchId)));
                    predicates.add(cb.exists(sub));
                }
                if (eveningClassEnabled != null) {
                    predicates.add(cb.equal(studentJoin.get("eveningClassEnabled"), eveningClassEnabled));
                }
                if (!scope.unrestricted) {
                    List<Predicate> scopePreds = new ArrayList<>();
                    if (!scope.departmentIds.isEmpty()) {
                        scopePreds.add(studentJoin.get("department").get("id").in(scope.departmentIds));
                    }
                    if (!scope.sectionIds.isEmpty()) {
                        scopePreds.add(studentJoin.get("section").get("id").in(scope.sectionIds));
                    }
                    if (!scope.batchIds.isEmpty()) {
                        Subquery<Long> bSub = query.subquery(Long.class);
                        Root<StudentBatch> sbRoot = bSub.from(StudentBatch.class);
                        bSub.select(sbRoot.get("id")).where(cb.and(
                                cb.equal(sbRoot.get("student"), studentJoin),
                                sbRoot.get("batch").get("id").in(scope.batchIds)));
                        scopePreds.add(cb.exists(bSub));
                    }
                    if (scopePreds.isEmpty()) {
                        predicates.add(cb.disjunction());
                    } else {
                        predicates.add(cb.or(scopePreds.toArray(new Predicate[0])));
                    }
                }
            }
            if (date != null) {
                predicates.add(cb.equal(root.get("date"), date));
            }
            if (session != null) {
                predicates.add(cb.equal(root.get("session"), session));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Attendance> page = this.attendanceRepository.findAll(spec, pageable);
        return page.map(this::mapToResponse);
    }

    @Transactional
    public void updateAttendance(Long id, Status status) {
        Attendance attendance = (Attendance)this.attendanceRepository.findById(id).orElseThrow(() -> new CustomException("Attendance record not found", HttpStatus.NOT_FOUND));
        attendance.setStatus(status);
        String currentUserEmail = this.auditService.getCurrentUserEmail();
        Teacher teacher = this.teacherRepository.findByEmailIgnoreCaseAndActiveTrue(currentUserEmail).orElse(null);
        if (teacher != null) {
            attendance.setMarkedBy(teacher);
        }
        this.attendanceRepository.save(attendance);
        this.auditService.logAction("Attendance updated for " + attendance.getStudent().getRegisterNumber() + " to " + status.name());
    }

    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return this.auditLogRepository.findAll(pageable);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = (Student)this.studentRepository.findById(id).orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertStudentAccess(student);
        }
        student.setActive(false);
        this.studentRepository.save(student);
        this.auditService.logAction("Student Soft Deleted (Deactivated): " + student.getRegisterNumber());
    }

    @Transactional
    public void deleteTeacher(Long id) {
        Teacher teacher = (Teacher)this.teacherRepository.findById(id).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
        if (teacher.getUser() != null) {
            if ("demo".equalsIgnoreCase(teacher.getUser().getUserId())) {
                throw new CustomException("The built-in Demo Viewer account cannot be deleted.", HttpStatus.FORBIDDEN);
            }
            String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
            if (teacher.getUser().getUserId().equalsIgnoreCase(currentUserId)) {
                throw new CustomException("You cannot delete your own account.", HttpStatus.FORBIDDEN);
            }
            if (teacher.getUser().getRole() == Role.ADMIN && this.userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1L) {
                throw new CustomException("You cannot remove the last active Admin.", HttpStatus.FORBIDDEN);
            }
            teacher.getUser().setActive(false);
            this.userRepository.save(teacher.getUser());
        }
        teacher.setActive(false);
        this.teacherRepository.save(teacher);
        this.auditService.logAction("Teacher Soft Deleted (Deactivated): " + teacher.getEmployeeId());
    }

    @CacheEvict(value={"departments"}, allEntries=true)
    @Transactional
    public void deleteDepartment(Long id) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertDepartmentAccess(id);
        }
        Department dept = (Department)this.departmentRepository.findById(id).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        long activeStudents = this.studentRepository.countByDepartmentIdAndActiveTrue(id);
        if (activeStudents > 0L) {
            throw new CustomException("Cannot archive department. Active students are assigned to this department. Move or archive them first.", HttpStatus.BAD_REQUEST);
        }
        dept.setActive(false);
        this.departmentRepository.save(dept);
        this.auditService.logAction("Department Soft Deleted (Deactivated): " + dept.getName());
    }

    @CacheEvict(value={"batches"}, allEntries=true)
    @Transactional
    public void deleteBatch(Long id) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertBatchAccess(id);
        }
        Batch batch = (Batch)this.batchRepository.findById(id).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        long activeStudents = this.studentBatchRepository.countByBatchIdAndStudentActiveTrue(id);
        if (activeStudents > 0L) {
            throw new CustomException("Cannot archive batch. Students are currently assigned to this batch. Move or archive them first.", HttpStatus.BAD_REQUEST);
        }
        batch.setActive(false);
        this.batchRepository.save(batch);
        this.auditService.logAction("Batch Soft Deleted (Deactivated): " + batch.getName());
    }

    @CacheEvict(value={"departments"}, allEntries=true)
    @Transactional
    public void permanentDeleteDepartment(Long id) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertDepartmentAccess(id);
        }
        Department dept = (Department)this.departmentRepository.findById(id).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        long studentCount = this.studentRepository.countByDepartment(dept);
        if (studentCount > 0L) {
            throw new CustomException("Cannot permanently delete department. " + studentCount + " student(s) (active or inactive) are assigned to this department.", HttpStatus.BAD_REQUEST);
        }
        long teacherCount = this.teacherRepository.countByDepartment(dept);
        if (teacherCount > 0L) {
            throw new CustomException("Cannot permanently delete department. " + teacherCount + " teacher(s) belong to this department.", HttpStatus.BAD_REQUEST);
        }
        long sectionCount = this.sectionRepository.countByDepartmentId(id);
        if (sectionCount > 0L) {
            throw new CustomException("Cannot permanently delete department. " + sectionCount + " section(s) belong to this department. Delete or reassign them first.", HttpStatus.BAD_REQUEST);
        }
        if (this.attendanceRepository.existsByDepartmentId(id)) {
            throw new CustomException("Cannot permanently delete department. Historical attendance records reference this department.", HttpStatus.BAD_REQUEST);
        }
        for (BatchDepartment bd : this.batchDepartmentRepository.findByDepartmentId(id)) {
            this.batchDepartmentRepository.delete(bd);
        }
        this.departmentRepository.delete(dept);
        this.auditService.logAction("Department Permanently Deleted: " + dept.getName());
    }

    @CacheEvict(value={"batches"}, allEntries=true)
    @Transactional
    public void permanentDeleteBatch(Long id) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertBatchAccess(id);
        }
        Batch batch = (Batch)this.batchRepository.findById(id).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        List<StudentBatch> memberships = this.studentBatchRepository.findByBatch(batch);
        if (!memberships.isEmpty()) {
            throw new CustomException("Cannot permanently delete batch. " + memberships.size() + " student(s) have this batch in their membership history (active or inactive). Archive it instead.", HttpStatus.BAD_REQUEST);
        }
        this.batchDepartmentRepository.deleteByBatch(batch);
        this.batchRepository.delete(batch);
        this.auditService.logAction("Batch Permanently Deleted: " + batch.getName());
    }

    @Transactional
    public void restoreStudent(Long id) {
        Student student = (Student)this.studentRepository.findById(id).orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertStudentAccess(student);
        }
        student.setActive(true);
        this.studentRepository.save(student);
        this.auditService.logAction("Student Restored (Reactivated): " + student.getRegisterNumber());
    }

    @Transactional
    public void restoreTeacher(Long id) {
        Teacher teacher = (Teacher)this.teacherRepository.findById(id).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
        teacher.setActive(true);
        this.teacherRepository.save(teacher);
        User user = teacher.getUser();
        if (user != null) {
            user.setActive(true);
            this.userRepository.save(user);
        }
        this.auditService.logAction("Teacher Restored (Reactivated): " + teacher.getEmployeeId());
    }

    @CacheEvict(value={"departments"}, allEntries=true)
    @Transactional
    public void restoreDepartment(Long id) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertDepartmentAccess(id);
        }
        Department dept = (Department)this.departmentRepository.findById(id).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        dept.setActive(true);
        this.departmentRepository.save(dept);
        this.auditService.logAction("Department Restored (Reactivated): " + dept.getName());
    }

    @CacheEvict(value={"batches"}, allEntries=true)
    @Transactional
    public void restoreBatch(Long id) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertBatchAccess(id);
        }
        Batch batch = (Batch)this.batchRepository.findById(id).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        batch.setActive(true);
        this.batchRepository.save(batch);
        this.auditService.logAction("Batch Restored (Reactivated): " + batch.getName());
    }

    private AttendanceResponse mapToAttendanceResponse(Attendance attendance) {
        return AttendanceResponse.builder().id(attendance.getId()).studentId(attendance.getStudent().getId()).registerNumber(attendance.getStudent().getRegisterNumber()).studentName(attendance.getStudent().getStudentName()).date(attendance.getDate()).session(attendance.getSession()).status(attendance.getStatus()).markedBy(attendance.getMarkedBy().getUser().getFullName()).message("Record fetched").build();
    }

    private User createUserInternal(String name, String userId, String password, Role role) {
        String normalizedUserId = this.normalizeUserId(this.require(userId, "User ID required"));
        if (this.userRepository.existsByUserIdIgnoreCase(normalizedUserId)) {
            throw new CustomException("User ID already exists", HttpStatus.BAD_REQUEST);
        }
        return (User)this.userRepository.save(User.builder().fullName(this.normalizeText(name)).userId(normalizedUserId).email(normalizedUserId).password(this.passwordEncoder.encode((CharSequence)password)).role(role).active(true).build());
    }

    private void validateStudent(RegisterStudentRequest request, String registerNumber) {
        if (this.studentRepository.existsByRegisterNumberIgnoreCase(registerNumber)) {
            throw new CustomException("Register number already exists", HttpStatus.BAD_REQUEST);
        }
    }

    private void validateTeacher(String empId) {
        if (this.teacherRepository.existsByEmployeeIdIgnoreCase(empId)) {
            throw new CustomException("Employee ID already exists", HttpStatus.BAD_REQUEST);
        }
    }

    private String normalizeUserId(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase();
    }

    private String normalizeUpper(String value) {
        return value.trim().toUpperCase();
    }

    private String normalizeText(String value) {
        return value == null ? null : value.trim();
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message, HttpStatus.BAD_REQUEST);
        }
        return value;
    }

    private double calculatePercentage(long part, long otherPart) {
        long effectiveTotal = part + otherPart;
        if (effectiveTotal == 0L) {
            return 0.0;
        }
        return (double)Math.round((double)part / (double)effectiveTotal * 10000.0) / 100.0;
    }

    @Transactional
    public String openSession(Session sessionName) {
        List<AttendanceSession> all = this.attendanceSessionRepository.findAll();
        for (AttendanceSession s : all) {
            s.setActive(s.getSessionName() == sessionName);
            this.attendanceSessionRepository.save(s);
        }
        this.auditService.logAction("Admin manually OPENED session: " + String.valueOf((Object)sessionName));
        return "Session " + String.valueOf((Object)sessionName) + " opened successfully";
    }

    @Transactional
    public String closeSession() {
        List<AttendanceSession> all = this.attendanceSessionRepository.findAll();
        for (AttendanceSession s : all) {
            s.setActive(false);
            this.attendanceSessionRepository.save(s);
        }
        this.auditService.logAction("Admin manually CLOSED all active sessions");
        return "Sessions closed successfully";
    }

    public List<Section> getAllSections() {
        return this.sectionRepository.findByActiveTrue();
    }

    public List<Long> getTeacherSectionIds(Long teacherId) {
        Teacher teacher = (Teacher)this.teacherRepository.findById(teacherId).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
        if (this.scopeResolutionService != null) {
            return this.scopeResolutionService.getResolvedSectionIds(teacher);
        }
        return this.teacherSectionAccessRepository.findByTeacher(teacher).stream().map(access -> access.getSection() != null ? access.getSection().getId() : access.getScopeId()).toList();
    }

    public Map<String, Object> getTeacherAssignments(Long teacherId) {
        Teacher teacher = (Teacher)this.teacherRepository.findById(teacherId).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
        List<TeacherSectionAccess> accesses = this.teacherSectionAccessRepository.findByTeacher(teacher);
        List<Long> sectionIds = new ArrayList<>();
        List<Long> batchIds = new ArrayList<>();
        List<Long> departmentIds = new ArrayList<>();
        for (TeacherSectionAccess acc : accesses) {
            jjcet.attendance.entity.ScopeType st = acc.getScopeType() != null ? acc.getScopeType() : jjcet.attendance.entity.ScopeType.SECTION;
            Long sId = acc.getScopeId() != null ? acc.getScopeId() : (acc.getSection() != null ? acc.getSection().getId() : null);
            if (sId != null) {
                if (st == jjcet.attendance.entity.ScopeType.SECTION) sectionIds.add(sId);
                else if (st == jjcet.attendance.entity.ScopeType.BATCH) batchIds.add(sId);
                else if (st == jjcet.attendance.entity.ScopeType.DEPARTMENT) departmentIds.add(sId);
            }
        }
        TeacherScopeResolutionService.ResolvedScopeSummary summary = this.scopeResolutionService != null ? this.scopeResolutionService.resolve(teacher) : null;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("teacherId", teacher.getId());
        result.put("teacherName", teacher.getFullName());
        result.put("sectionIds", sectionIds);
        result.put("batchIds", batchIds);
        result.put("departmentIds", departmentIds);
        result.put("resolvedSectionIds", summary != null ? summary.getResolvedSectionIds() : sectionIds);
        result.put("assignmentsTooltip", summary != null ? summary.getTooltip() : "");
        result.put("count", summary != null ? summary.getCount() : sectionIds.size());
        return result;
    }

    @Transactional
    public void saveTeacherAssignments(Long teacherId, List<Long> sectionIds, List<Long> batchIds, List<Long> departmentIds) {
        Teacher teacher = (Teacher)this.teacherRepository.findById(teacherId).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
        List<TeacherSectionAccess> existing = this.teacherSectionAccessRepository.findByTeacher(teacher);
        this.teacherSectionAccessRepository.deleteAll(existing);
        this.teacherSectionAccessRepository.flush();

        if (sectionIds != null) {
            for (Long sId : new LinkedHashSet<>(sectionIds)) {
                Section sec = (Section)this.sectionRepository.findById(sId).orElseThrow(() -> new CustomException("Section not found: " + sId, HttpStatus.NOT_FOUND));
                this.teacherSectionAccessRepository.save(TeacherSectionAccess.builder()
                        .teacher(teacher)
                        .scopeType(jjcet.attendance.entity.ScopeType.SECTION)
                        .scopeId(sId)
                        .section(sec)
                        .build());
            }
        }
        if (batchIds != null) {
            for (Long bId : new LinkedHashSet<>(batchIds)) {
                Batch b = (Batch)this.batchRepository.findById(bId).orElseThrow(() -> new CustomException("Batch not found: " + bId, HttpStatus.NOT_FOUND));
                this.teacherSectionAccessRepository.save(TeacherSectionAccess.builder()
                        .teacher(teacher)
                        .scopeType(jjcet.attendance.entity.ScopeType.BATCH)
                        .scopeId(bId)
                        .section(null)
                        .build());
            }
        }
        if (departmentIds != null) {
            for (Long dId : new LinkedHashSet<>(departmentIds)) {
                Department d = (Department)this.departmentRepository.findById(dId).orElseThrow(() -> new CustomException("Department not found: " + dId, HttpStatus.NOT_FOUND));
                this.teacherSectionAccessRepository.save(TeacherSectionAccess.builder()
                        .teacher(teacher)
                        .scopeType(jjcet.attendance.entity.ScopeType.DEPARTMENT)
                        .scopeId(dId)
                        .section(null)
                        .build());
            }
        }
        this.auditService.logAction("Admin saved assignments for teacher " + teacher.getFullName() + " (" + teacher.getEmployeeId() + ")");
    }

    @Transactional
    public void assignTeacherSections(Long teacherId, List<Long> sectionIds) {
        saveTeacherAssignments(teacherId, sectionIds, List.of(), List.of());
    }

    public List<Section> getDepartmentSections(Long departmentId) {
        if (this.coAdminScopeService != null) {
            CoAdminScopeService.ResolvedAdminScope scope = this.coAdminScopeService.resolveCurrentScope();
            if (!scope.unrestricted && !scope.departmentIds.contains(departmentId)) {
                return this.sectionRepository.findByDepartmentId(departmentId).stream()
                        .filter(s -> scope.sectionIds.contains(s.getId()))
                        .toList();
            }
        }
        return this.sectionRepository.findByDepartmentId(departmentId);
    }

    @Transactional
    public Section addSection(Long departmentId, String name) {
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertDepartmentAccess(departmentId);
        }
        Department department = (Department)this.departmentRepository.findById(departmentId).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        if (name == null || name.trim().isEmpty()) {
            throw new CustomException("Section name is required", HttpStatus.BAD_REQUEST);
        }
        String trimmed = name.trim();
        if (trimmed.length() > 20) {
            throw new CustomException("Section name cannot exceed 20 characters", HttpStatus.BAD_REQUEST);
        }
        if (this.sectionRepository.existsBySectionNameIgnoreCaseAndDepartmentId(trimmed, departmentId)) {
            throw new CustomException("Section name already exists in this department", HttpStatus.BAD_REQUEST);
        }
        Section section = Section.builder().sectionName(trimmed).department(department).active(true).build();
        Section saved = (Section)this.sectionRepository.save(section);
        this.auditService.logAction("Section Added: " + trimmed + " in Dept " + department.getName());
        return saved;
    }

    @Transactional
    public Section renameSection(Long sectionId, String name) {
        Section section = (Section)this.sectionRepository.findById(sectionId).orElseThrow(() -> new CustomException("Section not found", HttpStatus.NOT_FOUND));
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertSectionAccess(section);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new CustomException("Section name is required", HttpStatus.BAD_REQUEST);
        }
        String trimmed = name.trim();
        if (trimmed.length() > 20) {
            throw new CustomException("Section name cannot exceed 20 characters", HttpStatus.BAD_REQUEST);
        }
        if (this.sectionRepository.existsBySectionNameIgnoreCaseAndDepartmentIdAndIdNot(trimmed, section.getDepartment().getId(), sectionId)) {
            throw new CustomException("Section name already exists in this department", HttpStatus.BAD_REQUEST);
        }
        String oldName = section.getSectionName();
        section.setSectionName(trimmed);
        Section saved = (Section)this.sectionRepository.save(section);
        this.auditService.logAction("Section Renamed: " + oldName + " -> " + trimmed);
        return saved;
    }

    @Transactional
    public Section archiveSection(Long sectionId) {
        Section section = (Section)this.sectionRepository.findById(sectionId).orElseThrow(() -> new CustomException("Section not found", HttpStatus.NOT_FOUND));
        if (this.coAdminScopeService != null) {
            this.coAdminScopeService.assertSectionAccess(section);
        }
        section.setActive(!section.isActive());
        Section saved = (Section)this.sectionRepository.save(section);
        this.auditService.logAction("Section " + (saved.isActive() ? "Restored" : "Archived") + ": " + section.getSectionName());
        return saved;
    }

    public Map<String, String> getAllSettings() {
        HashMap<String, String> map = new HashMap<String, String>();
        this.systemSettingRepository.findAll().forEach(s -> map.put(s.getSettingKey(), s.getSettingValue()));
        return map;
    }

    public String getSetting(String key) {
        return this.systemSettingRepository.findBySettingKey(key).map(SystemSetting::getSettingValue).orElse(null);
    }

    @Transactional
    public void saveSetting(String key, String value) {
        if (key == null || key.trim().isEmpty()) {
            throw new CustomException("Setting key cannot be empty", HttpStatus.BAD_REQUEST);
        }
        String trimmedKey = key.trim();
        String trimmedVal = value != null ? value.trim() : "";

        if (trimmedKey.matches("^SESSION_(FN|AN|EV)_(START|END)$")) {
            if (!trimmedVal.matches("^([01]\\d|2[0-3]):[0-5]\\d$")) {
                throw new CustomException("Invalid time format for " + trimmedKey + ". Expected HH:mm (e.g. 09:00)", HttpStatus.BAD_REQUEST);
            }
            java.time.LocalTime proposed = java.time.LocalTime.parse(trimmedVal);
            String sessionPrefix = trimmedKey.substring(0, trimmedKey.lastIndexOf('_'));
            if (trimmedKey.endsWith("_END")) {
                String startKey = sessionPrefix + "_START";
                java.time.LocalTime start = this.systemSettingRepository.findBySettingKey(startKey)
                        .map(s -> {
                            try { return java.time.LocalTime.parse(s.getSettingValue()); } catch (Exception e) { return null; }
                        }).orElse(null);
                if (start != null && !proposed.isAfter(start)) {
                    throw new CustomException("Session end time must be after start time (" + start + ")", HttpStatus.BAD_REQUEST);
                }
            } else if (trimmedKey.endsWith("_START")) {
                String endKey = sessionPrefix + "_END";
                java.time.LocalTime end = this.systemSettingRepository.findBySettingKey(endKey)
                        .map(s -> {
                            try { return java.time.LocalTime.parse(s.getSettingValue()); } catch (Exception e) { return null; }
                        }).orElse(null);
                if (end != null && !proposed.isBefore(end)) {
                    throw new CustomException("Session start time must be before end time (" + end + ")", HttpStatus.BAD_REQUEST);
                }
            }
        } else if (trimmedKey.contains("THRESHOLD") || trimmedKey.equals("SHORTAGE_PCT") || trimmedKey.contains("PCT")) {
            try {
                double pct = Double.parseDouble(trimmedVal);
                if (pct < 0.0 || pct > 100.0) {
                    throw new CustomException("Threshold must be between 0 and 100", HttpStatus.BAD_REQUEST);
                }
            } catch (NumberFormatException e) {
                throw new CustomException("Threshold must be a valid number", HttpStatus.BAD_REQUEST);
            }
        } else if (trimmedKey.startsWith("DASHBOARD_SHOW_") || trimmedKey.equals("REQUIRE_SECTION_STUDENT")) {
            if (!trimmedVal.equalsIgnoreCase("true") && !trimmedVal.equalsIgnoreCase("false") &&
                !trimmedVal.equalsIgnoreCase("yes") && !trimmedVal.equalsIgnoreCase("no")) {
                throw new CustomException("Flag must be 'true' or 'false'", HttpStatus.BAD_REQUEST);
            }
            if (trimmedVal.equalsIgnoreCase("yes")) trimmedVal = "true";
            if (trimmedVal.equalsIgnoreCase("no")) trimmedVal = "false";
        } else if (trimmedKey.equals("ALERT_DURATION_SECONDS")) {
            try {
                int secs = Integer.parseInt(trimmedVal);
                if (secs < 3 || secs > 15) {
                    throw new CustomException("Alert duration must be between 3 and 15 seconds", HttpStatus.BAD_REQUEST);
                }
            } catch (NumberFormatException e) {
                throw new CustomException("Alert duration must be a valid integer", HttpStatus.BAD_REQUEST);
            }
        } else if (trimmedKey.startsWith("REFRESH_") || (trimmedKey.contains("_SECONDS") && !trimmedKey.equals("ALERT_DURATION_SECONDS"))) {
            try {
                int secs = Integer.parseInt(trimmedVal);
                if (secs < 30) {
                    throw new CustomException("Interval seconds must be at least 30", HttpStatus.BAD_REQUEST);
                }
            } catch (NumberFormatException e) {
                throw new CustomException("Interval must be a valid integer", HttpStatus.BAD_REQUEST);
            }
        } else if (trimmedKey.contains("_DAYS") || (trimmedKey.endsWith("_YEAR") && !trimmedKey.equals("CURRENT_ACADEMIC_YEAR") && !trimmedKey.equals("ACADEMIC_YEAR"))) {
            try {
                int val = Integer.parseInt(trimmedVal);
                if (val < 0) {
                    throw new CustomException("Value must be non-negative", HttpStatus.BAD_REQUEST);
                }
            } catch (NumberFormatException e) {
                throw new CustomException("Value must be a valid integer", HttpStatus.BAD_REQUEST);
            }
        }

        SystemSetting setting = this.systemSettingRepository.findBySettingKey(trimmedKey)
                .orElseGet(() -> SystemSetting.builder().settingKey(trimmedKey).build());
        setting.setSettingValue(trimmedVal);

        String currentUser = "ADMIN";
        try {
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
            }
        } catch (Exception ignored) {}
        setting.setUpdatedBy(currentUser);

        this.systemSettingRepository.save(setting);
        this.auditService.logAction("Setting Updated: " + trimmedKey + " = " + trimmedVal + " by " + currentUser);
    }

    public UnmarkedAttendanceResponse getUnmarkedAttendance(LocalDate date, Session session, Long departmentId, Long sectionId, Long batchId, int page, int size) {
        if (date == null) {
            date = LocalDate.now();
        }
        if (page < 0) page = 0;
        if (size <= 0) size = 50;

        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isTeacher = false;
        Set<Long> teacherSectionIds = new HashSet<>();
        if (auth != null) {
            boolean isUserRole = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER") || a.getAuthority().equals("ROLE_TEACHER"));
            boolean isCoAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CO_ADMIN"));
            boolean hasViewAnalytics = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("PERM_VIEW_ANALYTICS"));
            if (isUserRole || (isCoAdmin && !hasViewAnalytics)) {
                isTeacher = true;
                String username = auth.getName();
                User user = this.userRepository.findByUserIdIgnoreCase(username).orElse(null);
                if (user != null) {
                    Teacher teacher = this.teacherRepository.findByUserId(user.getId()).orElse(null);
                    if (teacher != null && this.scopeResolutionService != null) {
                        teacherSectionIds.addAll(this.scopeResolutionService.getResolvedSectionIds(teacher));
                    }
                }
            }
        }

        if (isTeacher && teacherSectionIds.isEmpty()) {
            return UnmarkedAttendanceResponse.builder()
                    .students(Collections.emptyList())
                    .unmarkedCount(0L)
                    .totalStudents(0L)
                    .page(0)
                    .size(size)
                    .totalPages(0)
                    .message(null)
                    .build();
        }

        CoAdminScopeService.ResolvedAdminScope coAdminScope = (!isTeacher && this.coAdminScopeService != null)
                ? this.coAdminScopeService.resolveCurrentScope()
                : CoAdminScopeService.ResolvedAdminScope.unrestricted();

        final boolean teacherMode = isTeacher;
        final Set<Long> assignedSections = teacherSectionIds;
        final LocalDate targetDate = date;
        final Session targetSession = session;

        Specification<Student> baseSpec = (root, query, cb) -> {
            List<Predicate> preds = new ArrayList<>();
            preds.add(cb.isTrue(root.get("active")));

            if (teacherMode) {
                if (sectionId != null) {
                    if (assignedSections.contains(sectionId)) {
                        preds.add(cb.equal(root.get("section").get("id"), sectionId));
                    } else {
                        preds.add(cb.disjunction());
                    }
                } else {
                    preds.add(root.get("section").get("id").in(assignedSections));
                }
            } else {
                if (sectionId != null) {
                    preds.add(cb.equal(root.get("section").get("id"), sectionId));
                } else if (departmentId != null) {
                    preds.add(cb.equal(root.get("department").get("id"), departmentId));
                }
                if (!coAdminScope.unrestricted) {
                    List<Predicate> scopePreds = new ArrayList<>();
                    if (!coAdminScope.departmentIds.isEmpty()) {
                        scopePreds.add(root.get("department").get("id").in(coAdminScope.departmentIds));
                    }
                    if (!coAdminScope.sectionIds.isEmpty()) {
                        scopePreds.add(root.get("section").get("id").in(coAdminScope.sectionIds));
                    }
                    if (!coAdminScope.batchIds.isEmpty()) {
                        Subquery<Long> bScopeSub = query.subquery(Long.class);
                        Root<StudentBatch> sbScopeRoot = bScopeSub.from(StudentBatch.class);
                        bScopeSub.select(sbScopeRoot.get("id")).where(cb.and(
                                cb.equal(sbScopeRoot.get("student"), root),
                                sbScopeRoot.get("batch").get("id").in(coAdminScope.batchIds)));
                        scopePreds.add(cb.exists(bScopeSub));
                    }
                    if (scopePreds.isEmpty()) {
                        preds.add(cb.disjunction());
                    } else {
                        preds.add(cb.or(scopePreds.toArray(new Predicate[0])));
                    }
                }
            }

            if (batchId != null) {
                Subquery<Long> bSub = query.subquery(Long.class);
                Root<StudentBatch> sbRoot = bSub.from(StudentBatch.class);
                bSub.select(sbRoot.get("student").get("id"))
                        .where(cb.equal(sbRoot.get("student"), root),
                               cb.equal(sbRoot.get("batch").get("id"), batchId));
                preds.add(cb.exists(bSub));
            }

            if (targetSession == Session.EV) {
                preds.add(cb.isTrue(root.get("eveningClassEnabled")));
            }

            return cb.and(preds.toArray(new Predicate[0]));
        };

        long totalStudents = this.studentRepository.count(baseSpec);

        Specification<Student> unmarkedSpec = (root, query, cb) -> {
            Predicate base = baseSpec.toPredicate(root, query, cb);
            Subquery<Long> attSub = query.subquery(Long.class);
            Root<Attendance> attRoot = attSub.from(Attendance.class);
            List<Predicate> attPreds = new ArrayList<>();
            attPreds.add(cb.equal(attRoot.get("student"), root));
            attPreds.add(cb.equal(attRoot.get("date"), targetDate));
            if (targetSession != null) {
                attPreds.add(cb.equal(attRoot.get("session"), targetSession));
            }
            attSub.select(attRoot.get("id")).where(attPreds.toArray(new Predicate[0]));
            Predicate notMarked = cb.not(cb.exists(attSub));
            return base != null ? cb.and(base, notMarked) : notMarked;
        };

        long unmarkedCount = this.studentRepository.count(unmarkedSpec);

        if (!isTeacher && departmentId == null && sectionId == null) {
            return UnmarkedAttendanceResponse.builder()
                    .students(Collections.emptyList())
                    .unmarkedCount(unmarkedCount)
                    .totalStudents(totalStudents)
                    .page(0)
                    .size(size)
                    .totalPages(0)
                    .message("Choose a department or section to see unmarked students.")
                    .build();
        }

        Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size, Sort.by("registerNumber").ascending());
        Page<Student> studentPage = this.studentRepository.findAll(unmarkedSpec, pageable);

        List<UnmarkedStudentDto> dtoList = studentPage.getContent().stream().map(s -> UnmarkedStudentDto.builder()
                .id(s.getId())
                .registerNo(s.getRegisterNumber())
                .name(s.getStudentName())
                .section(s.getSection() != null ? s.getSection().getSectionName() : "-")
                .sectionId(s.getSection() != null ? s.getSection().getId() : null)
                .departmentId(s.getDepartment() != null ? s.getDepartment().getId() : null)
                .departmentName(s.getDepartment() != null ? s.getDepartment().getName() : "-")
                .build()).toList();

        return UnmarkedAttendanceResponse.builder()
                .students(dtoList)
                .unmarkedCount(unmarkedCount)
                .totalStudents(totalStudents)
                .page(studentPage.getNumber())
                .size(studentPage.getSize())
                .totalPages(studentPage.getTotalPages())
                .message(null)
                .build();
    }

    public List<RecentActivityResponse> getRecentAttendanceActivity() {
        List<Object[]> rows = this.attendanceRepository.findRecentAttendanceActivity(org.springframework.data.domain.PageRequest.of(0, 20));
        List<RecentActivityResponse> result = new ArrayList<>();
        for (Object[] row : rows) {
            LocalDate dt = (LocalDate) row[0];
            Session ses = (Session) row[1];
            String batchOrSection = (String) row[2];
            Long present = row[3] instanceof Number ? ((Number) row[3]).longValue() : 0L;
            Long absent = row[4] instanceof Number ? ((Number) row[4]).longValue() : 0L;
            String markedBy = (String) row[5];
            result.add(RecentActivityResponse.builder()
                    .date(dt)
                    .session(ses != null ? ses.name() : "")
                    .batchName(batchOrSection)
                    .presentCount(present)
                    .absentCount(absent)
                    .markedBy(markedBy)
                    .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<UserAccessDto> getAllUsersAccess() {
        Organization org = this.organizationService != null ? this.organizationService.getActiveOrganization() : null;
        List<User> users = this.userRepository.findAll(Sort.by("id").descending());
        List<UserAccessDto> list = new ArrayList<>();
        for (User u : users) {
            Teacher teacher = this.teacherRepository.findByUserId(u.getId()).orElse(null);
            List<String> perms = new ArrayList<>();
            if (u.getRole() == Role.ADMIN) {
                for (AdminPermission p : AdminPermission.values()) perms.add(p.name());
            } else if (u.getRole() == Role.CO_ADMIN && this.coAdminPermissionRepository != null) {
                perms = this.coAdminPermissionRepository.findByUserId(u.getId()).stream()
                        .filter(p -> p.getPermissionKey() != null)
                        .map(p -> p.getPermissionKey().name())
                        .toList();
            }
            List<CoAdminScopeDto> adminScopes = (u.getRole() == Role.CO_ADMIN && this.coAdminScopeService != null)
                    ? this.coAdminScopeService.getScopeDtos(u.getId())
                    : List.of();
            Map<String, Object> teacherScopes = teacher != null ? getTeacherAssignments(teacher.getId()) : Map.of();
            String roleDisplayName = org != null ? org.getRoleDisplayName(u.getRole()) : u.getRole().name();
            list.add(UserAccessDto.builder()
                    .id(u.getId())
                    .userId(u.getUserId())
                    .fullName(u.getFullName())
                    .email(u.getEmail())
                    .active(u.isActive())
                    .role(u.getRole().name())
                    .roleDisplayName(roleDisplayName)
                    .operatorModeEnabled(u.isOperatorModeEnabled())
                    .teacherId(teacher != null ? teacher.getId() : null)
                    .employeeId(teacher != null ? teacher.getEmployeeId() : null)
                    .permissions(perms)
                    .adminScopes(adminScopes)
                    .teacherScopes(teacherScopes)
                    .build());
        }
        return list;
    }

    @Transactional
    public UserAccessDto createUserAccount(jjcet.attendance.dto.request.CreateUserRequest req) {
        this.verifyCurrentAdminPassword(req.getAdminPassword());
        String normalizedUserId = this.normalizeUserId(this.require(req.getUserId(), "User ID is required"));
        if ("demo".equalsIgnoreCase(normalizedUserId)) {
            throw new CustomException("Cannot create or overwrite the built-in Demo Viewer account.", HttpStatus.BAD_REQUEST);
        }
        if (this.userRepository.existsByUserIdIgnoreCase(normalizedUserId)) {
            throw new CustomException("User ID already exists", HttpStatus.BAD_REQUEST);
        }
        String email = (req.getEmail() != null && !req.getEmail().isBlank())
                ? req.getEmail().trim().toLowerCase()
                : normalizedUserId.toLowerCase();
        if (this.userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new CustomException("Email already exists in users record", HttpStatus.BAD_REQUEST);
        }
        String fullName = this.normalizeText(this.require(req.getFullName(), "Full name is required"));
        Role role = this.parseRoleAlias(req.getRole());
        User user = this.createUserInternal(fullName, normalizedUserId, req.getPassword().trim(), role);
        user.setEmail(email);
        boolean opEnabled = role == Role.ADMIN || role == Role.USER || Boolean.TRUE.equals(req.getOperatorModeEnabled());
        user.setOperatorModeEnabled(opEnabled);
        if (this.organizationService != null) {
            user.setOrganization(this.organizationService.getActiveOrganization());
        }
        user = this.userRepository.save(user);

        if (opEnabled) {
            long nextNum = this.teacherRepository.count() + 1L;
            while (this.teacherRepository.existsByEmployeeIdIgnoreCase(String.format("TCH-%04d", nextNum))) {
                ++nextNum;
            }
            Department dept = req.getDepartmentId() != null
                    ? this.departmentRepository.findById(req.getDepartmentId()).orElse(null)
                    : null;
            Teacher teacher = Teacher.builder()
                    .user(user)
                    .employeeId(String.format("TCH-%04d", nextNum))
                    .fullName(fullName)
                    .email(email)
                    .department(dept)
                    .accessType(role.name())
                    .active(true)
                    .build();
            this.teacherRepository.save(teacher);
        }

        if (role == Role.CO_ADMIN && this.coAdminPermissionRepository != null && req.getPermissions() != null) {
            String grantedBy = this.auditService.getCurrentUserEmail();
            for (String permKey : new LinkedHashSet<>(req.getPermissions())) {
                if (permKey == null || permKey.isBlank()) continue;
                AdminPermission perm = AdminPermission.valueOf(permKey.trim().toUpperCase());
                this.coAdminPermissionRepository.save(CoAdminPermission.builder()
                        .user(user)
                        .permissionKey(perm)
                        .grantedBy(grantedBy)
                        .build());
            }
        }
        if (role == Role.CO_ADMIN && this.coAdminScopeRepository != null) {
            List<CoAdminScopeDto> scopes = req.getAdminScopes();
            if (scopes == null || scopes.isEmpty()) {
                this.coAdminScopeRepository.save(CoAdminScope.builder().user(user).scopeType(CoAdminScopeType.ALL).build());
            } else {
                for (CoAdminScopeDto dto : scopes) {
                    CoAdminScopeType st = CoAdminScopeType.valueOf(dto.getScopeType().trim().toUpperCase());
                    CoAdminScope.CoAdminScopeBuilder builder = CoAdminScope.builder().user(user).scopeType(st);
                    if (st == CoAdminScopeType.DEPARTMENT && dto.getDepartmentId() != null) {
                        builder.department(this.departmentRepository.findById(dto.getDepartmentId()).orElseThrow());
                    } else if (st == CoAdminScopeType.BATCH && dto.getBatchId() != null) {
                        builder.batch(this.batchRepository.findById(dto.getBatchId()).orElseThrow());
                    } else if (st == CoAdminScopeType.SECTION && dto.getSectionId() != null) {
                        builder.section(this.sectionRepository.findById(dto.getSectionId()).orElseThrow());
                    }
                    this.coAdminScopeRepository.save(builder.build());
                }
            }
        }
        this.auditService.logAction("User Created: " + user.getUserId() + " (" + role.name() + ")");
        Long createdUserId = user.getId();
        return getAllUsersAccess().stream()
                .filter(dto -> dto.getId().equals(createdUserId))
                .findFirst()
                .orElseThrow();
    }

    @Transactional
    public UserAccessDto updateUserRole(Long userId, UpdateUserRoleRequest req) {
        this.verifyCurrentAdminPassword(req.getAdminPassword());
        User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
        if ("demo".equalsIgnoreCase(user.getUserId()) && req.getActive() != null && !req.getActive()) {
            throw new CustomException("The built-in Demo Viewer account cannot be deactivated.", HttpStatus.FORBIDDEN);
        }

        Role targetRole = req.getRole() != null && !req.getRole().isBlank()
                ? this.parseRoleAlias(req.getRole())
                : user.getRole();
        boolean targetActive = req.getActive() != null ? req.getActive() : user.isActive();

        if (user.getRole() == Role.ADMIN && user.isActive()) {
            boolean demoting = targetRole != Role.ADMIN;
            boolean deactivating = !targetActive;
            if ((demoting || deactivating) && this.userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1L) {
                throw new CustomException("You cannot demote or deactivate the last active Admin.", HttpStatus.FORBIDDEN, "LAST_ACTIVE_ADMIN_PROTECTED");
            }
        }

        Role oldRole = user.getRole();
        user.setRole(targetRole);
        user.setActive(targetActive);
        if (req.getOperatorModeEnabled() != null) {
            user.setOperatorModeEnabled(req.getOperatorModeEnabled());
        } else if (targetRole == Role.USER) {
            user.setOperatorModeEnabled(true);
        }
        this.userRepository.save(user);

        Teacher teacher = this.teacherRepository.findByUserId(user.getId()).orElse(null);
        if (teacher == null && (targetRole == Role.USER || (targetRole == Role.CO_ADMIN && user.isOperatorModeEnabled()) || targetRole == Role.ADMIN)) {
            long nextNum = this.teacherRepository.count() + 1L;
            while (this.teacherRepository.existsByEmployeeIdIgnoreCase(String.format("TCH-%04d", nextNum))) {
                ++nextNum;
            }
            teacher = Teacher.builder()
                    .user(user)
                    .employeeId(String.format("TCH-%04d", nextNum))
                    .fullName(user.getFullName())
                    .email(user.getEmail() != null ? user.getEmail() : user.getUserId().toLowerCase())
                    .accessType(targetRole.name())
                    .active(targetActive)
                    .build();
            teacher = this.teacherRepository.save(teacher);
        } else if (teacher != null) {
            teacher.setAccessType(targetRole.name());
            teacher.setActive(targetActive);
            this.teacherRepository.save(teacher);
        }

        if (this.coAdminPermissionRepository != null) {
            this.coAdminPermissionRepository.deleteByUserId(user.getId());
            this.coAdminPermissionRepository.flush();
            if (targetRole == Role.CO_ADMIN && req.getPermissions() != null) {
                String grantedBy = this.auditService.getCurrentUserEmail();
                for (String permKey : new LinkedHashSet<>(req.getPermissions())) {
                    if (permKey == null || permKey.isBlank()) continue;
                    AdminPermission perm;
                    try {
                        perm = AdminPermission.valueOf(permKey.trim().toUpperCase());
                    } catch (IllegalArgumentException e) {
                        throw new CustomException("Unknown permission: " + permKey, HttpStatus.BAD_REQUEST);
                    }
                    this.coAdminPermissionRepository.save(CoAdminPermission.builder()
                            .user(user)
                            .permissionKey(perm)
                            .grantedBy(grantedBy)
                            .build());
                }
            }
        }

        if (this.coAdminScopeRepository != null) {
            this.coAdminScopeRepository.deleteByUserId(user.getId());
            this.coAdminScopeRepository.flush();
            if (targetRole == Role.CO_ADMIN) {
                List<CoAdminScopeDto> scopes = req.getAdminScopes();
                if (scopes == null || scopes.isEmpty()) {
                    this.coAdminScopeRepository.save(CoAdminScope.builder()
                            .user(user)
                            .scopeType(CoAdminScopeType.ALL)
                            .build());
                } else {
                    for (CoAdminScopeDto dto : scopes) {
                        CoAdminScopeType st = CoAdminScopeType.valueOf(dto.getScopeType().trim().toUpperCase());
                        CoAdminScope.CoAdminScopeBuilder builder = CoAdminScope.builder().user(user).scopeType(st);
                        if (st == CoAdminScopeType.DEPARTMENT && dto.getDepartmentId() != null) {
                            Department d = this.departmentRepository.findById(dto.getDepartmentId())
                                    .orElseThrow(() -> new CustomException("Department not found: " + dto.getDepartmentId(), HttpStatus.NOT_FOUND));
                            builder.department(d);
                        } else if (st == CoAdminScopeType.BATCH && dto.getBatchId() != null) {
                            Batch b = this.batchRepository.findById(dto.getBatchId())
                                    .orElseThrow(() -> new CustomException("Batch not found: " + dto.getBatchId(), HttpStatus.NOT_FOUND));
                            builder.batch(b);
                        } else if (st == CoAdminScopeType.SECTION && dto.getSectionId() != null) {
                            Section s = this.sectionRepository.findById(dto.getSectionId())
                                    .orElseThrow(() -> new CustomException("Section not found: " + dto.getSectionId(), HttpStatus.NOT_FOUND));
                            builder.section(s);
                        }
                        this.coAdminScopeRepository.save(builder.build());
                    }
                }
            }
        }

        if (teacher != null && req.getTeacherScopes() != null) {
            saveTeacherAssignments(
                    teacher.getId(),
                    req.getTeacherScopes().getSectionIds(),
                    req.getTeacherScopes().getBatchIds(),
                    req.getTeacherScopes().getDepartmentIds()
            );
        }

        this.auditService.logAction("User Role & Access Updated: " + user.getUserId()
                + " (" + oldRole.name() + " -> " + targetRole.name()
                + ", operatorMode=" + user.isOperatorModeEnabled() + ")");

        return getAllUsersAccess().stream()
                .filter(dto -> dto.getId().equals(user.getId()))
                .findFirst()
                .orElseThrow();
    }

    @Generated
    public AdminService(UserRepository userRepository, StudentRepository studentRepository, TeacherRepository teacherRepository, DepartmentRepository departmentRepository, BatchRepository batchRepository, AttendanceRepository attendanceRepository, AttendanceUnlockRepository attendanceUnlockRepository, AttendanceSessionRepository attendanceSessionRepository, AuditLogRepository auditLogRepository, SectionRepository sectionRepository, TeacherSectionAccessRepository teacherSectionAccessRepository, BatchDepartmentRepository batchDepartmentRepository, StudentBatchRepository studentBatchRepository, PasswordEncoder passwordEncoder, AuditService auditService, RegistrationNumberService registrationNumberService, SystemSettingRepository systemSettingRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.departmentRepository = departmentRepository;
        this.batchRepository = batchRepository;
        this.attendanceRepository = attendanceRepository;
        this.attendanceUnlockRepository = attendanceUnlockRepository;
        this.attendanceSessionRepository = attendanceSessionRepository;
        this.auditLogRepository = auditLogRepository;
        this.sectionRepository = sectionRepository;
        this.teacherSectionAccessRepository = teacherSectionAccessRepository;
        this.batchDepartmentRepository = batchDepartmentRepository;
        this.studentBatchRepository = studentBatchRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.registrationNumberService = registrationNumberService;
        this.systemSettingRepository = systemSettingRepository;
    }
}
