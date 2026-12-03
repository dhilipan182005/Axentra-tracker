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
 *  org.springframework.transaction.annotation.Transactional
 */
package jjcet.attendance.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import jjcet.attendance.entity.PasswordResetToken;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.PasswordResetTokenRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.service.AuditService;
import jjcet.attendance.service.EmailService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordResetService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    @Value(value="${app.frontend-base-url:http://localhost:8080}")
    private String frontendBaseUrl;
    @Value(value="${app.admin-notify-email:administration@jjcet.ac.in}")
    private String adminNotifyEmail;
    private final ConcurrentHashMap<String, List<Long>> rateLimitMap = new ConcurrentHashMap();
    private static final long RATE_LIMIT_WINDOW_MS = 900000L;
    private static final int MAX_REQUESTS_PER_WINDOW = 3;
    private final SecureRandom secureRandom = new SecureRandom();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean checkRateLimit(String identifier) {
        long now = System.currentTimeMillis();
        String key = identifier.toLowerCase().trim();
        List<Long> timestamps = this.rateLimitMap.computeIfAbsent(key, k -> new ArrayList<>());
        synchronized (timestamps) {
            timestamps.removeIf(ts -> now - ts > 900000L);
            if (timestamps.size() >= 3) {
                return false;
            }
            timestamps.add(now);
            return true;
        }
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        }
        catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    @Transactional
    public void processForgotPassword(String identifier) {
        User user;
        String recipientEmail;
        if (identifier == null || identifier.isBlank()) {
            return;
        }
        String cleanId = identifier.trim();
        if (!this.checkRateLimit(cleanId)) {
            log.warn("Rate limit exceeded for forgot password identifier: {}", (Object)cleanId);
            return;
        }
        Optional<User> userOpt = this.userRepository.findByUserIdIgnoreCase(cleanId);
        if (userOpt.isEmpty()) {
            userOpt = this.userRepository.findByEmailIgnoreCase(cleanId.toLowerCase());
        }
        if (userOpt.isPresent() && userOpt.get().isActive() && (recipientEmail = (user = userOpt.get()).getEmail()) != null && !recipientEmail.isBlank()) {
            byte[] randomBytes = new byte[32];
            this.secureRandom.nextBytes(randomBytes);
            String rawToken = HexFormat.of().formatHex(randomBytes);
            String tokenHash = this.sha256(rawToken);
            PasswordResetToken token = PasswordResetToken.builder().user(user).tokenHash(tokenHash).expiresAt(LocalDateTime.now().plusMinutes(30L)).build();
            this.tokenRepository.save(token);
            String resetLink = this.frontendBaseUrl.replaceAll("/$", "") + "/reset-password.html?token=" + rawToken;
            String userSubject = "JJCET Attendance ERP - Password Reset Request";
            String userBody = "Dear " + user.getFullName() + ",\n\nA password reset was requested for your JJCET Attendance ERP account.\nUser ID: " + user.getUserId() + "\n\nPlease use the following link to reset your password (valid for 30 minutes):\n" + resetLink + "\n\nIf you did not request this, please contact the institution administration immediately.\n\nRegards,\nJJCET Attendance ERP Team";
            this.emailService.sendEmail(recipientEmail, userSubject, userBody);
            String adminSubject = "Notice: Password Reset Requested for User " + user.getUserId();
            String adminBody = "This is an automated notice that a password reset was requested for User ID: " + user.getUserId() + " at " + String.valueOf(LocalDateTime.now()) + ".\nNo credentials or reset links are included in this notice.";
            this.emailService.sendEmail(this.adminNotifyEmail, adminSubject, adminBody);
            this.auditService.logAction("Password Reset Requested for User ID: " + user.getUserId());
        }
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new CustomException("Invalid or expired reset token.", HttpStatus.BAD_REQUEST);
        }
        String tokenHash = this.sha256(rawToken.trim());
        PasswordResetToken token = this.tokenRepository.findByTokenHash(tokenHash).orElseThrow(() -> new CustomException("Invalid or expired reset token.", HttpStatus.BAD_REQUEST));
        if (token.getUsedAt() != null) {
            throw new CustomException("Reset token has already been used.", HttpStatus.BAD_REQUEST);
        }
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new CustomException("Reset token has expired.", HttpStatus.BAD_REQUEST);
        }
        User user = token.getUser();
        user.setPassword(this.passwordEncoder.encode((CharSequence)newPassword.trim()));
        user.setFailedLoginAttempts(0);
        user.setLockoutTime(null);
        this.userRepository.save(user);
        token.setUsedAt(LocalDateTime.now());
        this.tokenRepository.save(token);
        this.auditService.logAction("Password Reset Completed for User ID: " + user.getUserId());
    }

    @Generated
    public PasswordResetService(UserRepository userRepository, PasswordResetTokenRepository tokenRepository, EmailService emailService, PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }
}
