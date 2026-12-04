package jjcet.attendance.controller;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.Map;
import jjcet.attendance.dto.request.ForgotPasswordRequest;
import jjcet.attendance.dto.request.LoginRequest;
import jjcet.attendance.dto.request.ResetPasswordRequest;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.dto.response.AuthResponse;
import jjcet.attendance.service.AuditService;
import jjcet.attendance.service.AuthService;
import jjcet.attendance.service.PasswordResetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;
    private final AuditService auditService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, AuditService auditService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.auditService = auditService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping(value = "/login", consumes = "application/json")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) throws Exception {
        log.info("Incoming login request for identifier: {}", request.getIdentifier());
        try {
            AuthResponse data = this.authService.login(request);
            return ResponseEntity.ok(data);
        } catch (Exception ex) {
            log.warn("Login failed for identifier: {} - reason: {}", request.getIdentifier(), ex.getMessage());
            throw ex;
        }
    }

    @PostMapping(value = "/login", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<AuthResponse> loginForm(
            @RequestParam(name = "identifier", required = false) String identifierParam,
            @RequestParam(name = "username", required = false) String usernameParam,
            @RequestParam(name = "userId", required = false) String userIdParam,
            @RequestParam(name = "password", required = false) String password) throws Exception {
        String identifier = (identifierParam != null && !identifierParam.isBlank()) ? identifierParam
                : (usernameParam != null && !usernameParam.isBlank() ? usernameParam : userIdParam);
        LoginRequest request = new LoginRequest();
        request.setIdentifier(identifier);
        request.setPassword(password);
        return this.login(request);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        String identifier = request != null ? request.getIdentifier() : null;
        this.passwordResetService.processForgotPassword(identifier);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("If the account exists, a reset link has been sent to the registered email.")
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        this.passwordResetService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Password updated. Please sign in.")
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(Authentication authentication) {
        String principalName = authentication != null ? authentication.getName() : null;
        log.info("Logging out current user: {}", principalName != null ? principalName : "anonymous");
        if (principalName != null && "demo".equalsIgnoreCase(principalName)) {
            this.authService.cleanupDemoTempAttendance();
        }
        this.auditService.logAction("Logout Successful");
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Logout successful")
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            Authentication authentication,
            @RequestBody Map<String, String> body) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.<Void>builder().success(false).message("Not authenticated").build());
        }
        String currentPassword = body != null ? body.get("currentPassword") : null;
        String newPassword = body != null ? body.get("newPassword") : null;
        this.authService.changePassword(authentication.getName(), currentPassword, newPassword);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Password updated successfully.")
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.<Map<String, Object>>builder().success(false).message("Not authenticated").build());
        }
        Map<String, Object> profile = this.authService.getCurrentProfile(authentication.getName());
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("User profile fetched")
                .data(profile)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
