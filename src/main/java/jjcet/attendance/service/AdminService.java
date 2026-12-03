/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.criteria.Expression
 *  jakarta.persistence.criteria.Join
 *  jakarta.persistence.criteria.JoinType
 *  jakarta.persistence.criteria.Predicate
 *  jakarta.persistence.criteria.Root
 *  jakarta.persistence.criteria.Subquery
 *  jakarta.transaction.Transactional
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.cache.annotation.CacheEvict
 *  org.springframework.cache.annotation.Cacheable
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.domain.Sort
 *  org.springframework.data.jpa.domain.Specification
 *  org.springframework.http.HttpStatus
 *  org.springframework.security.core.context.SecurityContextHolder
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.stereotype.Service
 */
package jjcet.attendance.service;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.transaction.Transactional;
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
import jjcet.attendance.dto.response.AdminAnalyticsResponse;
import jjcet.attendance.dto.response.AdminStatsResponse;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.dto.response.BatchAnalyticsResponse;
import jjcet.attendance.dto.response.BatchDTO;
import jjcet.attendance.dto.response.DepartmentAnalyticsResponse;
import jjcet.attendance.dto.response.MonthlyAnalyticsResponse;
import jjcet.attendance.dto.response.RecentActivityResponse;
import jjcet.attendance.dto.response.SessionAnalyticsResponse;
import jjcet.attendance.dto.response.StudentDTO;
import jjcet.attendance.dto.response.TeacherDTO;
import jjcet.attendance.dto.response.WeeklyTrendResponse;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.AttendanceSession;
import jjcet.attendance.entity.AttendanceUnlock;
import jjcet.attendance.entity.AuditLog;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.BatchDepartment;
import jjcet.attendance.entity.Department;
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

    @Transactional
    public void assignRole(String userId, Role newRole) {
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
        if (!department.isActive()) {
            throw new CustomException("Department is inactive", HttpStatus.BAD_REQUEST);
        }
        if (department.getDepartmentCode() == null || !parsed.departmentCode.equals(department.getDepartmentCode())) {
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
        }
        Student student = Student.builder().studentName(request.getName()).registerNumber(registerNumber).gender(request.getGender()).department(department).section(section).academicYear(request.getYear()).eveningClassEnabled(request.isEveningClassEnabled()).hosteller(request.isHosteller()).active(request.isActive()).build();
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
            throw new CustomException("Email already exists in teachers record", HttpStatus.BAD_REQUEST);
        }
        String accessType = request.getAccessType();
        if (accessType == null || !accessType.equalsIgnoreCase("TEACHER") && !accessType.equalsIgnoreCase("ADMIN")) {
            accessType = "TEACHER";
        }
        if (request.getPassword() == null || request.getPassword().trim().length() < 6) {
            throw new CustomException("Password must be at least 6 characters.", HttpStatus.BAD_REQUEST);
        }
        Role forcedRole = Role.valueOf(accessType.toUpperCase());
        User user = this.createUserInternal(fullName, email, request.getPassword().trim(), forcedRole);
        user.setEmail(email);
        Department department = null;
        if (request.getDepartmentId() != null) {
            department = this.departmentRepository.findById(request.getDepartmentId()).orElse(null);
        }
        gender = (gender = request.getGender()) != null && !gender.isBlank() ? gender.trim().toUpperCase() : null;
        Teacher teacher = Teacher.builder().user(user).employeeId(empId).email(email).fullName(fullName).department(department).accessType(forcedRole.name()).gender(gender).active(true).build();
        this.teacherRepository.save(teacher);
        this.auditService.logAction("Teacher Created: Employee ID " + empId);
        return "Teacher created successfully";
    }

    @Transactional
    public void updateStudent(Long id, EditStudentRequest request) {
        Student student = (Student)this.studentRepository.findById(id).orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));
        RegistrationNumberService.ParsedRegistrationNumber parsed = this.registrationNumberService.parse(student.getRegisterNumber());
        Department department = (Department)this.departmentRepository.findById(request.getDepartmentId()).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        if (!department.isActive()) {
            throw new CustomException("Department is inactive", HttpStatus.BAD_REQUEST);
        }
        if (department.getDepartmentCode() == null || !parsed.departmentCode.equals(department.getDepartmentCode())) {
            throw new CustomException("Registration number does not match the department.", HttpStatus.BAD_REQUEST);
        }
        student.setStudentName(this.normalizeText(request.getName()));
        if (request.getGender() != null) {
            student.setGender(request.getGender());
        }
        student.setDepartment(department);
        if (request.getSectionId() != null) {
            Section section = (Section)this.sectionRepository.findById(request.getSectionId()).orElseThrow(() -> new CustomException("Section not found", HttpStatus.NOT_FOUND));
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
        boolean bl = isBootstrapAdmin = "ADMIN001".equalsIgnoreCase(teacher.getEmployeeId()) || teacher.getUser() != null && "ADMIN001".equalsIgnoreCase(teacher.getUser().getUserId());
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
            String roleStr = request.getAccessType().trim().toUpperCase();
            if (roleStr.equals("ADMIN") || roleStr.equals("TEACHER")) {
                teacher.setAccessType(roleStr);
                user.setRole(Role.valueOf(roleStr));
            }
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
        List<Long> studentIds = students.stream().map(Student::getId).toList();
        Map<Long, List<StudentDTO.BatchSummary>> batchesByStudentId = new HashMap<>();
        for (StudentBatch sb : this.studentBatchRepository.findByStudentIdIn(studentIds)) {
            batchesByStudentId.computeIfAbsent(sb.getStudent().getId(), k -> new ArrayList<>()).add(StudentDTO.BatchSummary.builder().id(sb.getBatch().getId()).name(sb.getBatch().getName()).build());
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
            return TeacherDTO.builder()
                    .id(teacher.getId())
                    .name(teacher.getFullName())
                    .employeeId(teacher.getEmployeeId())
                    .email(teacher.getEmail())
                    .gender(teacher.getGender() != null ? teacher.getGender() : "-")
                    .assignedSectionsCount(count)
                    .assignmentsTooltip(tooltip)
                    .assignmentsDescription(tooltip)
                    .resolvedSectionIds(resolvedIds)
                    .active(teacher.isActive())
                    .accessType(teacher.getAccessType() != null ? teacher.getAccessType() : "TEACHER")
                    .departmentName(teacher.getDesignation() != null ? teacher.getDesignation() : "N/A")
                    .createdAt(teacher.getUser() != null && teacher.getUser().getCreatedAt() != null ? teacher.getUser().getCreatedAt().toString() : "N/A")
                    .updatedAt(teacher.getUser() != null && teacher.getUser().getUpdatedAt() != null ? teacher.getUser().getUpdatedAt().toString() : "N/A")
                    .lastLogin("N/A")
                    .build();
        }).collect(Collectors.toList());
    }

    @Cacheable(value={"departments"})
    public List<Department> getAllDepartments() {
        return this.departmentRepository.findAll();
    }

    public Page<Department> getAllDepartments(Pageable pageable) {
        return this.departmentRepository.findAll(pageable);
    }

    @CacheEvict(value={"departments"}, allEntries=true)
    @Transactional
    public Department addDepartment(String name, String departmentCode) {
        String trimmedCode;
        String trimmedName;
        String string = trimmedName = name != null ? name.trim() : "";
        if (trimmedName.isEmpty()) {
            throw new CustomException("Department name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        String string2 = trimmedCode = departmentCode != null ? departmentCode.trim() : "";
        if (trimmedCode.isEmpty()) {
            throw new CustomException("Department code cannot be empty", HttpStatus.BAD_REQUEST);
        }
        if (this.departmentRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new CustomException("Department already exists", HttpStatus.BAD_REQUEST);
        }
        if (this.departmentRepository.existsByDepartmentCodeIgnoreCase(trimmedCode)) {
            throw new CustomException("Department code already exists", HttpStatus.BAD_REQUEST);
        }
        Department department = Department.builder().name(trimmedName).departmentCode(trimmedCode).active(true).build();
        Department saved = (Department)this.departmentRepository.save(department);
        this.auditService.logAction("Department Added: " + trimmedName + " (" + trimmedCode + ")");
        return saved;
    }

    @CacheEvict(value={"departments"}, allEntries=true)
    @Transactional
    public Department updateDepartment(Long id, String name, String departmentCode) {
        String trimmedCode;
        String trimmedName;
        String string = trimmedName = name != null ? name.trim() : "";
        if (trimmedName.isEmpty()) {
            throw new CustomException("Department name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        String string2 = trimmedCode = departmentCode != null ? departmentCode.trim() : "";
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
    public Department activeepartment(Long id, boolean active) {
        Department department = (Department)this.departmentRepository.findById(id).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        department.setActive(!active);
        Department saved = (Department)this.departmentRepository.save(department);
        this.auditService.logAction("Department " + (active ? "active" : "Restored") + ": " + department.getName());
        return saved;
    }

    @Cacheable(value={"batches"})
    public List<Batch> getAllBatches() {
        return this.batchRepository.findAll();
    }

    public Page<Batch> getAllBatches(Pageable pageable) {
        return this.batchRepository.findAll(pageable);
    }

    public List<BatchDTO> getBatchesDetailed(String statusFilter) {
        List<Batch> batches = new ArrayList<>(this.batchRepository.findAll());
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
        boolean duplicate;
        Batch batch = (Batch)this.batchRepository.findById(id).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new CustomException("Batch name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        boolean bl = duplicate = batchYear != null ? this.batchRepository.existsByNameIgnoreCaseAndBatchYearAndIdNot(trimmed, batchYear, id) : this.batchRepository.existsByNameIgnoreCaseAndBatchYearIsNullAndIdNot(trimmed, id);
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
        boolean bl = exists = batchYear != null ? this.batchRepository.existsByNameIgnoreCaseAndBatchYear(trimmed, batchYear) : this.batchRepository.existsByNameIgnoreCaseAndBatchYearIsNull(trimmed);
        if (exists) {
            throw new CustomException("Batch with that name and year already exists", HttpStatus.BAD_REQUEST);
        }
        Batch batch = Batch.builder().name(trimmed).batchYear(batchYear).note(note).active(true).build();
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
        boolean duplicate;
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new CustomException("Batch name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        Batch batch = (Batch)this.batchRepository.findById(id).orElseThrow(() -> new CustomException("Batch not found", HttpStatus.NOT_FOUND));
        boolean bl = duplicate = batch.getBatchYear() != null ? this.batchRepository.existsByNameIgnoreCaseAndBatchYearAndIdNot(trimmed, batch.getBatchYear(), id) : this.batchRepository.existsByNameIgnoreCaseAndBatchYearIsNullAndIdNot(trimmed, id);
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

    public AdminAnalyticsResponse getAdminAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Long batchId, Session session) {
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
                continue;
            }
            if (s != Status.A) continue;
            todayAbsent += count;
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
                continue;
            }
            if (s != Status.A) continue;
            weeklyAbsent += count;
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
                continue;
            }
            if (s != Status.A) continue;
            monthlyAbsent += count;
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
                continue;
            }
            if (s == Status.A) {
                totalAbsent += count;
                continue;
            }
            if (s != Status.A) continue;
            totalLeave += count;
        }
        double totalPresentPct = totalStudents > 0L ? (double)todayPresent / (double)totalStudents * 100.0 : 0.0;
        double d = totalAbsentPct = totalStudents > 0L ? (double)todayAbsent / (double)totalStudents * 100.0 : 0.0;
        if (totalPresentPct + totalAbsentPct > 100.0) {
            double excess = totalPresentPct + totalAbsentPct - 100.0;
            totalAbsentPct -= excess;
        }
        return AdminAnalyticsResponse.builder().totalStudents(totalStudents).totalTeachers(totalTeachers).totalDepartments(totalDepartments).totalBatches(totalBatches).todayAttendancePercentage(todayPct).weeklyAttendancePercentage(weeklyPct).monthlyAttendancePercentage(monthlyPct).totalPresentPct(totalPresentPct).totalAbsentPct(totalAbsentPct).todayPresent(todayPresent).todayAbsent(todayAbsent).todayLeave(todayLeave).totalPresent(totalPresent).totalAbsent(totalAbsent).totalLeave(totalLeave).totalEveningEnabled(this.studentRepository.countEveningEnabled()).totalEveningDisabled(this.studentRepository.countEveningDisabled()).build();
    }

    public List<DepartmentAnalyticsResponse> getDepartmentAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long batchId, Session session) {
        List<Department> departments = this.departmentRepository.findAll();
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
            long leave = counts.getOrDefault(Status.A, 0L);
            long totalAtt = present + absent + leave;
            result.add(DepartmentAnalyticsResponse.builder().name(dept.getName()).presentPercentage(this.calculatePercentage(present, absent)).absentPercentage(this.calculatePercentage(absent, present)).leavePercentage(this.calculatePercentage(leave, present + absent)).totalStudents(totalStu).presentCount(present).absentCount(absent).leaveCount(leave).build());
        }
        return result;
    }

    public List<BatchAnalyticsResponse> getBatchAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Session session) {
        List<Batch> batches = this.batchRepository.findAll();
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
            long leave = counts.getOrDefault(Status.A, 0L);
            long totalAtt = present + absent + leave;
            result.add(BatchAnalyticsResponse.builder().name(batch.getName()).totalStudents(totalStu).presentCount(present).absentCount(absent).leaveCount(leave).presentPercentage(this.calculatePercentage(present, absent)).absentPercentage(this.calculatePercentage(absent, present)).leavePercentage(this.calculatePercentage(leave, present + absent)).build());
        }
        return result;
    }

    public List<SessionAnalyticsResponse> getDailySessionAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Long batchId, Session session) {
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
            long leave = counts.getOrDefault(Status.A, 0L);
            long total = present + absent + leave;
            result.add(SessionAnalyticsResponse.builder().sessionName(ses.name()).presentCount(present).absentCount(absent).leaveCount(leave).attendancePercentage(this.calculatePercentage(present, absent)).build());
        }
        return result;
    }

    public List<WeeklyTrendResponse> getWeeklyTrendAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Long batchId, Session session) {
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
            long leave = counts.getOrDefault(Status.A, 0L);
            long total = present + absent + leave;
            result.add(WeeklyTrendResponse.builder().date(dt).dayOfWeek(dt.getDayOfWeek().name()).presentCount(present).absentCount(absent).leaveCount(leave).attendancePercentage(this.calculatePercentage(present, absent)).build());
            dt = dt.plusDays(1L);
        }
        return result;
    }

    public MonthlyAnalyticsResponse getMonthlyAnalytics(LocalDate startDate, LocalDate endDate, Integer year, Long departmentId, Long batchId, Session session) {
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
                present += count.longValue();
                continue;
            }
            if (s == Status.A) {
                absent = count;
                continue;
            }
            if (s != Status.A) continue;
            leave = count;
        }
        long total = present + absent + leave;
        return MonthlyAnalyticsResponse.builder().averageAttendancePercentage(this.calculatePercentage(present, absent)).presentCount(present).absentCount(absent).leaveCount(leave).build();
    }

    /** Accepts P / PRESENT, A / ABSENT, OD / ON_DUTY (case-insensitive). Blank means no status filter. */
    public static Status parseStatus(String raw) {
        if (raw == null || raw.isBlank()) return null;
        switch (raw.trim().toUpperCase()) {
            case "P": case "PRESENT": return Status.P;
            case "A": case "ABSENT": return Status.A;
            case "OD": case "ON_DUTY": case "ON DUTY": return Status.OD;
            default: throw new CustomException("Unknown attendance status: " + raw, HttpStatus.BAD_REQUEST);
        }
    }

    /** First and last day of a calendar month. Rejects month outside 1..12. */
    public static LocalDate[] monthRange(int month, int year) {
        if (month < 1 || month > 12) throw new CustomException("Month must be between 1 and 12.", HttpStatus.BAD_REQUEST);
        LocalDate first = LocalDate.of(year, month, 1);
        return new LocalDate[] { first, first.withDayOfMonth(first.lengthOfMonth()) };
    }

    /**
     * Single filter used by every report. Every filter is applied on the server.
     * Department and section use the snapshot stored with each attendance row (history never follows
     * a student's later move). Batch uses the student's current batch memberships (student_batch).
     */
    public List<AttendanceResponse> filterAttendance(LocalDate from, LocalDate to, Session session,
                                                     Long departmentId, Long sectionId, Long batchId,
                                                     Integer academicYear, Boolean eveningEnabled, Status status) {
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
        return searchAttendance(studentName, registerNumber, departmentId, batchId, sectionId, date, date, null, session, status, eveningClassEnabled, pageable);
    }

    public Page<AttendanceResponse> searchAttendance(String studentName, String registerNumber, Long departmentId, Long batchId, Long sectionId, LocalDate fromDate, LocalDate toDate, Integer academicYear, Session session, Status status, Boolean eveningClassEnabled, Pageable pageable) {
        Specification<Attendance> spec = (root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<Predicate>();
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
            if (academicYear != null) {
                predicates.add(cb.equal(studentJoin.get("academicYear"), academicYear));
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
            if (fromDate != null && toDate != null) {
                if (fromDate.equals(toDate)) {
                    predicates.add(cb.equal(root.get("date"), fromDate));
                } else {
                    predicates.add(cb.between(root.get("date"), fromDate, toDate));
                }
            } else if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), fromDate));
            } else if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("date"), toDate));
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
        student.setActive(false);
        this.studentRepository.save(student);
        this.auditService.logAction("Student Soft Deleted (Deactivated): " + student.getRegisterNumber());
    }

    @Transactional
    public void deleteTeacher(Long id) {
        Teacher teacher = (Teacher)this.teacherRepository.findById(id).orElseThrow(() -> new CustomException("Teacher not found", HttpStatus.NOT_FOUND));
        if (teacher.getUser() != null) {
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
        Department dept = (Department)this.departmentRepository.findById(id).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        long activeStudents = this.studentRepository.countByDepartmentIdAndActiveTrue(id);
        long activeTeachers = this.teacherRepository.countByActiveTrue();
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
        Department dept = (Department)this.departmentRepository.findById(id).orElseThrow(() -> new CustomException("Department not found", HttpStatus.NOT_FOUND));
        dept.setActive(true);
        this.departmentRepository.save(dept);
        this.auditService.logAction("Department Restored (Reactivated): " + dept.getName());
    }

    @CacheEvict(value={"batches"}, allEntries=true)
    @Transactional
    public void restoreBatch(Long id) {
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
        return this.sectionRepository.findByDepartmentId(departmentId);
    }

    @Transactional
    public Section addSection(Long departmentId, String name) {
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

        // Validate time format for session starts and ends (HH:mm)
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
        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))) {
            isTeacher = true;
            String username = auth.getName();
            User user = this.userRepository.findByUserIdIgnoreCase(username).orElse(null);
            if (user != null) {
                Teacher teacher = this.teacherRepository.findByUserId(user.getId()).orElse(null);
                if (teacher != null) {
                    teacherSectionIds = this.teacherSectionAccessRepository.findByTeacher(teacher).stream()
                            .map(tsa -> tsa.getSection().getId())
                            .collect(Collectors.toSet());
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

        final boolean teacherMode = isTeacher;
        final Set<Long> assignedSections = teacherSectionIds;
        final LocalDate targetDate = date;
        final Session targetSession = session;

        // Base selection spec: active students matching filters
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

        // Unmarked spec: students from baseSpec where NOT EXISTS attendance record for (targetDate, targetSession)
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

        // Admin with All Departments and All Sections: message per Section 13.2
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
