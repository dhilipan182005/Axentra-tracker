package jjcet.attendance.security;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SessionTimeoutFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(SessionTimeoutFilter.class);
    private static final ConcurrentHashMap<String, LocalDateTime> lastActivityMap = new ConcurrentHashMap<>();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        if (request.getRequestURI().endsWith("/auth/logout")) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal().toString())) {
                lastActivityMap.remove(auth.getName());
            }
            response.setHeader("Clear-Site-Data", "\"storage\"");
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal().toString())) {
            String userId = auth.getName();
            long timeoutMinutes = 30L;
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime lastActive = lastActivityMap.get(userId);
            if (lastActive != null) {
                long minutesElapsed = Duration.between(lastActive, now).toMinutes();
                if (minutesElapsed >= timeoutMinutes) {
                    log.info("Session expired for user: {} due to inactivity ({} mins)", userId, minutesElapsed);
                    lastActivityMap.remove(userId);
                    SecurityContextHolder.clearContext();
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.setHeader("Clear-Site-Data", "\"storage\"");
                    response.getWriter().write("{\"success\": false, \"status\": 401, \"message\": \"Session expired due to inactivity.\", \"code\": \"SESSION_EXPIRED\"}");
                    return;
                }
            }
            lastActivityMap.put(userId, now);
        }
        filterChain.doFilter(servletRequest, servletResponse);
    }
}
