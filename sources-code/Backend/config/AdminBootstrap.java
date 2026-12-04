package jjcet.attendance.config;

import java.util.List;
import jjcet.attendance.entity.AdminPermission;
import jjcet.attendance.entity.CoAdminPermission;
import jjcet.attendance.entity.CoAdminScope;
import jjcet.attendance.entity.CoAdminScopeType;
import jjcet.attendance.entity.Organization;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.ScopeType;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.TeacherSectionAccess;
import jjcet.attendance.entity.User;
import jjcet.attendance.repository.CoAdminPermissionRepository;
import jjcet.attendance.repository.CoAdminScopeRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.service.OrganizationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class AdminBootstrap implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrganizationService organizationService;

    @Autowired(required = false)
    private CoAdminPermissionRepository coAdminPermissionRepository;
    @Autowired(required = false)
    private CoAdminScopeRepository coAdminScopeRepository;
    @Autowired(required = false)
    private SectionRepository sectionRepository;
    @Autowired(required = false)
    private TeacherSectionAccessRepository teacherSectionAccessRepository;

    @Value("${app.admin.id:ADMIN001}")
    private String adminId;
    @Value("${app.admin.password:Axentra@Admin2026}")
    private String adminPassword;
    @Value("${app.admin.name:System Admin}")
    private String adminName;
    @Value("${app.admin.email:administration@axentra.io}")
    private String adminEmail;

    public AdminBootstrap(
            UserRepository userRepository,
            TeacherRepository teacherRepository,
            PasswordEncoder passwordEncoder,
            OrganizationService organizationService) {
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
        this.organizationService = organizationService;
    }

    @Transactional
    @Override
    public void run(String... args) {
        log.info("Checking bootstrap administrator configuration...");
        if (this.adminId == null || this.adminId.trim().isEmpty()) {
            log.warn("app.admin.id is missing. Skipping bootstrap administrator creation.");
        } else if (this.adminPassword == null || this.adminPassword.trim().isEmpty()) {
            log.warn("app.admin.password is missing. Skipping bootstrap administrator creation.");
        } else {
            ensureBootstrapAdmin();
        }
        ensureDemoViewerAccount();
    }

    private void ensureBootstrapAdmin() {
        String normalizedAdminId = this.adminId.trim().toUpperCase();
        String normalizedEmail = this.adminEmail != null ? this.adminEmail.trim().toLowerCase() : null;
        try {
            User userById = this.userRepository.findByUserIdIgnoreCase(normalizedAdminId).orElse(null);
            User userByEmail = normalizedEmail != null ? this.userRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null) : null;
            if (userById != null && userByEmail != null && !userById.getId().equals(userByEmail.getId())) {
                log.error("Bootstrap conflict: app.admin.id belongs to one account, but app.admin.email belongs to another.");
                return;
            }
            User bootstrapAdmin = userById != null ? userById : userByEmail;
            if (bootstrapAdmin == null) {
                Organization org = this.organizationService.getActiveOrganization();
                User admin = User.builder()
                        .fullName(this.adminName != null ? this.adminName.trim() : "System Administrator")
                        .userId(normalizedAdminId)
                        .password(this.passwordEncoder.encode(this.adminPassword))
                        .email(normalizedEmail)
                        .role(Role.ADMIN)
                        .active(true)
                        .operatorModeEnabled(true)
                        .organization(org)
                        .failedLoginAttempts(0)
                        .build();
                this.userRepository.save(admin);
                log.info("Bootstrap administrator created successfully with ADMIN role.");
                this.ensureAdminHasTeacherRecord(admin, normalizedAdminId);
            } else {
                boolean updated = false;
                if (bootstrapAdmin.getRole() != Role.ADMIN) {
                    bootstrapAdmin.setRole(Role.ADMIN);
                    updated = true;
                }
                if (!bootstrapAdmin.isActive()) {
                    bootstrapAdmin.setActive(true);
                    updated = true;
                }
                String targetName = this.adminName != null && !this.adminName.isBlank() ? this.adminName.trim() : "System Admin";
                String currentName = bootstrapAdmin.getFullName() != null ? bootstrapAdmin.getFullName().trim() : "";
                if (currentName.isEmpty()
                        || currentName.toUpperCase().contains("ADMINISTRATOR")
                        || currentName.toUpperCase().contains("PLACEMENT CELL")) {
                    bootstrapAdmin.setFullName(targetName);
                    updated = true;
                }
                if (updated) {
                    this.userRepository.save(bootstrapAdmin);
                }
                this.ensureAdminHasTeacherRecord(bootstrapAdmin, normalizedAdminId);
            }
        } catch (DataIntegrityViolationException e) {
            if (!this.userRepository.existsByUserIdIgnoreCase(normalizedAdminId)) {
                throw e;
            }
            log.info("Bootstrap administrator already exists.");
        }
    }

    private void ensureDemoViewerAccount() {
        try {
            Organization org = this.organizationService.getActiveOrganization();
            User demo = this.userRepository.findByUserIdIgnoreCase("demo").orElse(null);
            if (demo == null) {
                demo = User.builder()
                        .fullName("Demo Viewer")
                        .userId("demo")
                        .email("demo@axentra.io")
                        .password(this.passwordEncoder.encode("DemoViewer@2026"))
                        .role(Role.CO_ADMIN)
                        .active(true)
                        .operatorModeEnabled(true)
                        .organization(org)
                        .failedLoginAttempts(0)
                        .build();
                demo = this.userRepository.save(demo);
            } else {
                boolean dirty = false;
                if (!demo.isActive()) {
                    demo.setActive(true);
                    dirty = true;
                }
                if (demo.getRole() != Role.CO_ADMIN) {
                    demo.setRole(Role.CO_ADMIN);
                    dirty = true;
                }
                if (!demo.isOperatorModeEnabled()) {
                    demo.setOperatorModeEnabled(true);
                    dirty = true;
                }
                if (dirty) {
                    demo = this.userRepository.save(demo);
                }
            }

            Teacher demoTeacher = this.teacherRepository.findByUserId(demo.getId()).orElse(null);
            if (demoTeacher == null && !this.teacherRepository.existsByEmployeeIdIgnoreCase("DEMO-VIEWER")) {
                demoTeacher = Teacher.builder()
                        .user(demo)
                        .employeeId("DEMO-VIEWER")
                        .fullName("Demo Viewer")
                        .email("demo@axentra.io")
                        .accessType(Role.CO_ADMIN.name())
                        .designation("Demo Viewer")
                        .active(true)
                        .build();
                demoTeacher = this.teacherRepository.save(demoTeacher);
            }

            if (this.coAdminPermissionRepository != null && this.coAdminPermissionRepository.findByUserId(demo.getId()).isEmpty()) {
                for (AdminPermission perm : List.of(
                        AdminPermission.VIEW_ANALYTICS,
                        AdminPermission.EXPORT_REPORTS,
                        AdminPermission.VIEW_AUDIT_LOGS,
                        AdminPermission.MARK_ATTENDANCE)) {
                    this.coAdminPermissionRepository.save(CoAdminPermission.builder()
                            .user(demo)
                            .permissionKey(perm)
                            .grantedBy("SYSTEM")
                            .build());
                }
            }

            if (this.coAdminScopeRepository != null && this.coAdminScopeRepository.findByUserId(demo.getId()).isEmpty()) {
                this.coAdminScopeRepository.save(CoAdminScope.builder()
                        .user(demo)
                        .scopeType(CoAdminScopeType.ALL)
                        .build());
            }

            if (demoTeacher != null && this.sectionRepository != null && this.teacherSectionAccessRepository != null
                    && this.teacherSectionAccessRepository.findByTeacher(demoTeacher).isEmpty()) {
                List<Section> sections = this.sectionRepository.findAll();
                for (Section s : sections) {
                    if (s.isActive()) {
                        TeacherSectionAccess tsa = new TeacherSectionAccess();
                        tsa.setTeacher(demoTeacher);
                        tsa.setScopeType(ScopeType.SECTION);
                        tsa.setScopeId(s.getId());
                        tsa.setSection(s);
                        this.teacherSectionAccessRepository.save(tsa);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not verify Demo Viewer account: {}", e.getMessage());
        }
    }

    private void ensureAdminHasTeacherRecord(User admin, String normalizedAdminId) {
        if (this.teacherRepository.findByUserId(admin.getId()).isPresent()) {
            return;
        }
        String employeeId = "ADMIN-" + normalizedAdminId;
        if (this.teacherRepository.existsByEmployeeIdIgnoreCase(employeeId)) {
            return;
        }
        Teacher adminTeacher = Teacher.builder()
                .user(admin)
                .employeeId(employeeId)
                .fullName(admin.getFullName())
                .email(admin.getEmail())
                .accessType("ADMIN")
                .designation("Administrator")
                .active(true)
                .build();
        this.teacherRepository.save(adminTeacher);
    }
}
