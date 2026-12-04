package jjcet.attendance.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jjcet.attendance.dto.request.LoginRequest;
import jjcet.attendance.dto.response.AuthResponse;
import jjcet.attendance.dto.response.OrganizationConfigDto;
import jjcet.attendance.entity.AdminPermission;
import jjcet.attendance.entity.CoAdminPermission;
import jjcet.attendance.entity.Organization;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.CoAdminPermissionRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final CoAdminPermissionRepository coAdminPermissionRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final OrganizationService organizationService;
    private final CoAdminScopeService coAdminScopeService;
    private final TeacherScopeResolutionService teacherScopeResolutionService;
    private final AttendanceRepository attendanceRepository;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    public AuthService(
            UserRepository userRepository,
            TeacherRepository teacherRepository,
            CoAdminPermissionRepository coAdminPermissionRepository,
            JwtUtil jwtUtil,
            PasswordEncoder passwordEncoder,
            AuditService auditService,
            OrganizationService organizationService,
            CoAdminScopeService coAdminScopeService,
            TeacherScopeResolutionService teacherScopeResolutionService,
            AttendanceRepository attendanceRepository) {
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.coAdminPermissionRepository = coAdminPermissionRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.organizationService = organizationService;
        this.coAdminScopeService = coAdminScopeService;
        this.teacherScopeResolutionService = teacherScopeResolutionService;
        this.attendanceRepository = attendanceRepository;
    }

    public AuthResponse login(LoginRequest request) {
        log.info("Authentication request received for identifier: {}", request.getIdentifier());
        String identifier = this.require(request.getIdentifier(), "Identifier required").trim();
        String password = request.getPassword();
        boolean isDemoAccount = "demo".equalsIgnoreCase(identifier) || "demo@axentra.io".equalsIgnoreCase(identifier);

        User user = identifier.contains("@")
                ? this.userRepository.findByEmailIgnoreCase(identifier).orElse(null)
                : this.userRepository.findByUserIdIgnoreCase(identifier).orElse(null);

        if (user == null) {
            log.warn("Invalid credentials for identifier: {}", identifier);
            this.auditService.logAction("Login Failed: Unknown identifier '" + identifier + "'");
            throw new CustomException("Invalid user ID/email address or password.", HttpStatus.UNAUTHORIZED);
        }
        if (!user.isActive()) {
            throw new CustomException("Account disabled", HttpStatus.FORBIDDEN);
        }

        if (isDemoAccount) {
            int purged = this.attendanceRepository.deleteAllDemoTempAttendance();
            if (purged > 0) {
                log.info("Cleared {} stale temporary demo attendance record(s) before Demo Viewer login.", purged);
            }
        }

        if (!isDemoAccount) {
            if (password == null || password.isBlank()) {
                throw new CustomException("Invalid user ID/email address or password.", HttpStatus.UNAUTHORIZED);
            }
            if (user.getLockoutTime() != null) {
                long lockDuration = Duration.between(user.getLockoutTime(), LocalDateTime.now()).toMinutes();
                if (lockDuration < 15L) {
                    throw new CustomException("Account locked. Try again in " + (15L - lockDuration) + " minutes", HttpStatus.LOCKED);
                }
                user.setFailedLoginAttempts(0);
                user.setLockoutTime(null);
                this.userRepository.save(user);
            }
            if (!this.passwordEncoder.matches(password, user.getPassword())) {
                user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                if (user.getFailedLoginAttempts() >= 5) {
                    user.setLockoutTime(LocalDateTime.now());
                    this.userRepository.save(user);
                    this.auditService.logAction("Account Locked: '" + identifier + "' after 5 failed login attempts");
                    throw new CustomException("Your account is temporarily locked due to multiple unsuccessful sign-in attempts. Please try again later.", HttpStatus.LOCKED);
                }
                this.userRepository.save(user);
                log.warn("Invalid credentials for identifier: {}", identifier);
                this.auditService.logAction("Login Failed: Incorrect password for '" + identifier + "'");
                throw new CustomException("Invalid user ID/email address or password.", HttpStatus.UNAUTHORIZED);
            }
            if (user.getFailedLoginAttempts() > 0) {
                user.setFailedLoginAttempts(0);
                user.setLockoutTime(null);
                this.userRepository.save(user);
            }
        }

        Long teacherId = null;
        Teacher teacher = this.teacherRepository.findByUserId(user.getId()).orElse(null);
        if (teacher != null && (user.getRole() == Role.USER || (user.getRole() == Role.CO_ADMIN && user.isOperatorModeEnabled()))) {
            teacherId = teacher.getId();
        }

        List<String> permissions = resolvePermissions(user);
        Organization org = this.organizationService.getActiveOrganization();
        String roleDisplayName = org.getRoleDisplayName(user.getRole());

        String token = this.jwtUtil.generateToken(
                user.getUserId(),
                user.getRole().name(),
                teacherId,
                user.isOperatorModeEnabled(),
                permissions
        );
        this.auditService.logAction("Login Successful");

        return AuthResponse.builder()
                .success(true)
                .token(token)
                .userId(user.getId())
                .teacherId(teacherId)
                .name(user.getFullName())
                .userIdStr(user.getUserId())
                .role(user.getRole())
                .roleDisplayName(roleDisplayName)
                .operatorModeEnabled(user.isOperatorModeEnabled())
                .permissions(permissions)
                .expiresIn(this.jwtExpiration / 1000L)
                .build();
    }

    public List<String> resolvePermissions(User user) {
        if (user.getRole() == Role.ADMIN) {
            return Arrays.stream(AdminPermission.values()).map(Enum::name).toList();
        }
        if (user.getRole() == Role.CO_ADMIN) {
            return this.coAdminPermissionRepository.findByUserId(user.getId()).stream()
                    .filter(p -> p.getPermissionKey() != null)
                    .map(p -> p.getPermissionKey().name())
                    .toList();
        }
        return List.of();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCurrentProfile(String userId) {
        User user = getUserByUserId(userId);
        Organization org = this.organizationService.getActiveOrganization();
        OrganizationConfigDto orgDto = this.organizationService.toDto(org);
        List<String> permissions = resolvePermissions(user);
        Teacher teacher = this.teacherRepository.findByUserId(user.getId()).orElse(null);

        List<Long> resolvedTeacherSectionIds = new ArrayList<>();
        if (teacher != null) {
            resolvedTeacherSectionIds = this.teacherScopeResolutionService.getResolvedSectionIds(teacher);
        }

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("id", user.getId());
        profile.put("userId", user.getUserId());
        profile.put("username", user.getUserId());
        profile.put("name", user.getFullName());
        profile.put("fullName", user.getFullName());
        profile.put("email", user.getEmail());
        profile.put("role", user.getRole().name());
        profile.put("roleDisplayName", org.getRoleDisplayName(user.getRole()));
        profile.put("active", user.isActive());
        profile.put("operatorModeEnabled", user.isOperatorModeEnabled());
        profile.put("teacherId", teacher != null ? teacher.getId() : null);
        profile.put("permissions", permissions);
        profile.put("adminScopes", user.getRole() == Role.CO_ADMIN ? this.coAdminScopeService.getScopeDtos(user.getId()) : List.of());
        profile.put("teacherScopes", resolvedTeacherSectionIds);
        profile.put("organization", orgDto);
        return profile;
    }

    private String require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message, HttpStatus.BAD_REQUEST);
        }
        return value;
    }

    @Transactional
    public int cleanupDemoTempAttendance() {
        int removed = this.attendanceRepository.deleteAllDemoTempAttendance();
        log.info("Cleaned up {} temporary demo attendance record(s).", removed);
        return removed;
    }

    @Transactional
    public void changePassword(String userId, String currentPassword, String newPassword) {
        User user = getUserByUserId(userId);
        if ("demo".equalsIgnoreCase(user.getUserId())) {
            throw new CustomException("The Demo Viewer account password cannot be changed.", HttpStatus.FORBIDDEN);
        }
        if (currentPassword == null || currentPassword.isBlank() || !this.passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new CustomException("Current password is incorrect.", HttpStatus.FORBIDDEN);
        }
        if (newPassword == null || newPassword.trim().length() < 8) {
            throw new CustomException("New password must be at least 8 characters long.", HttpStatus.BAD_REQUEST);
        }
        user.setPassword(this.passwordEncoder.encode(newPassword.trim()));
        this.userRepository.save(user);
        this.auditService.logAction("Password changed by user: " + user.getUserId());
    }

    public User getUserByUserId(String userId) {
        return this.userRepository.findByUserIdIgnoreCase(userId)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
    }
}
