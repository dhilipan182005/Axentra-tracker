/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.http.HttpStatus
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.stereotype.Service
 */
package jjcet.attendance.service;

import java.time.Duration;
import java.time.LocalDateTime;
import jjcet.attendance.dto.request.LoginRequest;
import jjcet.attendance.dto.response.AuthResponse;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.security.JwtUtil;
import jjcet.attendance.service.AuditService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    @Value(value="${jwt.expiration:86400000}")
    private long jwtExpiration;

    public AuthResponse login(LoginRequest request) {
        Teacher teacher;
        log.info("Authentication request received for identifier: {}", (Object)request.getIdentifier());
        String identifier = this.require(request.getIdentifier(), "Identifier required").trim();
        String password = this.require(request.getPassword(), "Password required");
        User user = null;
        user = identifier.contains("@") ? (User)this.userRepository.findByEmailIgnoreCase(identifier).orElse(null) : (User)this.userRepository.findByUserIdIgnoreCase(identifier).orElse(null);
        if (user == null) {
            log.warn("Invalid credentials for identifier: {}", (Object)identifier);
            this.auditService.logAction("Login Failed: Unknown identifier '" + identifier + "'");
            throw new CustomException("Invalid user ID/email address or password.", HttpStatus.UNAUTHORIZED);
        }
        if (!user.isActive()) {
            throw new CustomException("Account disabled", HttpStatus.FORBIDDEN);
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
        if (!this.passwordEncoder.matches((CharSequence)password, user.getPassword())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= 5) {
                user.setLockoutTime(LocalDateTime.now());
                this.userRepository.save(user);
                this.auditService.logAction("Account Locked: '" + identifier + "' after 5 failed login attempts");
                throw new CustomException("Your account is temporarily locked due to multiple unsuccessful sign-in attempts. Please try again later.", HttpStatus.LOCKED);
            }
            this.userRepository.save(user);
            log.warn("Invalid credentials for identifier: {}", (Object)identifier);
            this.auditService.logAction("Login Failed: Incorrect password for '" + identifier + "'");
            throw new CustomException("Invalid user ID/email address or password.", HttpStatus.UNAUTHORIZED);
        }
        if (user.getFailedLoginAttempts() > 0) {
            user.setFailedLoginAttempts(0);
            user.setLockoutTime(null);
            this.userRepository.save(user);
        }
        Long teacherId = null;
        if (user.getRole() == Role.TEACHER && (teacher = (Teacher)this.teacherRepository.findByUserId(user.getId()).orElse(null)) != null) {
            teacherId = teacher.getId();
        }
        String token = this.jwtUtil.generateToken(user.getUserId(), user.getRole().name(), teacherId);
        this.auditService.logAction("Login Successful");
        return AuthResponse.builder().success(true).token(token).userId(user.getId()).teacherId(teacherId).name(user.getFullName()).userIdStr(user.getUserId()).role(user.getRole()).expiresIn(this.jwtExpiration / 1000L).build();
    }

    private String normalizeUserId(String userId) {
        return userId.trim().toUpperCase();
    }

    private String require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message, HttpStatus.BAD_REQUEST);
        }
        return value;
    }

    public User getUserByUserId(String userId) {
        return this.userRepository.findByUserIdIgnoreCase(userId).orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
    }

    @Generated
    public AuthService(UserRepository userRepository, TeacherRepository teacherRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }
}
