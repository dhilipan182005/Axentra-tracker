/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.Valid
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.security.core.Authentication
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package jjcet.attendance.controller;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import jjcet.attendance.dto.request.ForgotPasswordRequest;
import jjcet.attendance.dto.request.LoginRequest;
import jjcet.attendance.dto.request.ResetPasswordRequest;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.dto.response.AuthResponse;
import jjcet.attendance.entity.User;
import jjcet.attendance.service.AuditService;
import jjcet.attendance.service.AuthService;
import jjcet.attendance.service.PasswordResetService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/auth"})
public class AuthController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;
    private final AuditService auditService;
    private final PasswordResetService passwordResetService;

    @PostMapping(value={"/login"}, consumes={"application/json"})
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) throws Exception {
        log.info("Incoming login request for identifier: {}", (Object)request.getIdentifier());
        try {
            AuthResponse data = this.authService.login(request);
            return ResponseEntity.ok(data);
        }
        catch (Exception ex) {
            log.warn("Login failed for identifier: {} - reason: {}", (Object)request.getIdentifier(), (Object)ex.getMessage());
            throw ex;
        }
    }

    @PostMapping(value={"/login"}, consumes={"application/x-www-form-urlencoded"})
    public ResponseEntity<AuthResponse> loginForm(@RequestParam(name="identifier", required=false) String identifierParam, @RequestParam(name="userId", required=false) String userIdParam, @RequestParam(value="password") String password) throws Exception {
        String identifier = identifierParam != null && !identifierParam.isBlank() ? identifierParam : userIdParam;
        LoginRequest request = new LoginRequest();
        request.setIdentifier(identifier);
        request.setPassword(password);
        return this.login(request);
    }

    @PostMapping(value={"/forgot-password"})
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        String identifier = request != null ? request.getIdentifier() : null;
        this.passwordResetService.processForgotPassword(identifier);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("If the account exists, a reset link has been sent to the registered email.").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/reset-password"})
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        this.passwordResetService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Password updated. Please sign in.").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/logout"})
    public ResponseEntity<ApiResponse<Void>> logout() {
        log.info("Logging out current user");
        this.auditService.logAction("Logout Successful");
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Logout successful").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping(value={"/me"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.UNAUTHORIZED).body(ApiResponse.builder().success(false).message("Not authenticated").build());
        }
        String userId = authentication.getName();
        User user = this.authService.getUserByUserId(userId);
        LinkedHashMap<String, Object> profile = new LinkedHashMap<String, Object>();
        profile.put("userId", user.getUserId());
        profile.put("name", user.getFullName());
        profile.put("email", user.getEmail());
        profile.put("role", user.getRole().name());
        profile.put("active", user.isActive());
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("User profile fetched").data(profile).timestamp(LocalDateTime.now()).build());
    }

    @Generated
    public AuthController(AuthService authService, AuditService auditService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.auditService = auditService;
        this.passwordResetService = passwordResetService;
    }
}
