package jjcet.attendance.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import jjcet.attendance.entity.AuditLog;
import jjcet.attendance.repository.AuditLogRepository;
import jjcet.attendance.security.ClientIpResolver;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private final AuditLogRepository auditLogRepository;

    public String getCurrentUserEmail() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                return auth.getName();
            }
        }
        catch (Exception e) {
            log.warn("Could not retrieve user email: {}", (Object)e.getMessage());
        }
        return "SYSTEM";
    }

    public void logAction(String action) {
        this.logAction(action, null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(String action, String entityName) {
        String email = this.getCurrentUserEmail();
        String ip = this.getClientIp();
        String device = this.getDeviceType();
        String role = this.getCurrentUserRole();
        String safeAction = action == null ? "" : (action.length() > 195 ? action.substring(0, 192) + "..." : action);
        String safeEntity = entityName != null && entityName.length() > 100 ? entityName.substring(0, 97) + "..." : entityName;
        log.info("AUDIT | action='{}' | entity='{}' | user={} | role={} | ip={} | device={}", new Object[]{safeAction, safeEntity, email, role, ip, device});
        AuditLog.AuditLogBuilder builder = AuditLog.builder().userEmail(email).userId(email).action(safeAction).timestamp(LocalDateTime.now()).ipAddress(ip);
        builder.entityName(safeEntity);
        builder.role(role);
        builder.deviceType(device);
        try {
            AuditLog prev;
            Optional<AuditLog> lastLog = this.auditLogRepository.findTopByUserIdAndActionOrderByTimestampDesc(email, safeAction);
            if (lastLog.isPresent() && (prev = lastLog.get()).getTimestamp() != null && Duration.between(prev.getTimestamp(), LocalDateTime.now()).toMillis() < 2000L && (safeEntity == null || safeEntity.equals(prev.getEntityName()))) {
                log.info("Skipping duplicate audit log: action='{}' by user='{}'", (Object)safeAction, (Object)email);
                return;
            }
        }
        catch (Exception lastLog) {

        }
        try {
            this.auditLogRepository.save(builder.build());
        }
        catch (Exception e) {
            log.warn("Failed to persist audit log: {}", (Object)e.getMessage());
        }
    }

    private String getCurrentUserRole() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getAuthorities() != null && !auth.getAuthorities().isEmpty()) {
                return auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(a -> a.startsWith("ROLE_"))
                        .findFirst()
                        .orElse(((GrantedAuthority)auth.getAuthorities().iterator().next()).getAuthority());
            }
        }
        catch (Exception exception) {

        }
        return "UNKNOWN";
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                return ClientIpResolver.resolve(attributes.getRequest());
            }
        }
        catch (Exception e) {
            log.warn("Could not retrieve client IP: {}", (Object)e.getMessage());
        }
        return "UNKNOWN";
    }

    private String getDeviceType() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                String ua = attributes.getRequest().getHeader("User-Agent");
                if (ua == null) {
                    return "UNKNOWN";
                }
                if ((ua = ua.toLowerCase()).contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
                    return "MOBILE";
                }
                if (ua.contains("tablet") || ua.contains("ipad")) {
                    return "TABLET";
                }
                return "DESKTOP";
            }
        }
        catch (Exception exception) {

        }
        return "UNKNOWN";
    }

    @Generated
    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }
}
