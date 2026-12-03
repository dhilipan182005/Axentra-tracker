/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.servlet.Filter
 *  jakarta.servlet.FilterChain
 *  jakarta.servlet.ServletException
 *  jakarta.servlet.ServletRequest
 *  jakarta.servlet.ServletResponse
 *  jakarta.servlet.http.HttpServletRequest
 *  jakarta.servlet.http.HttpServletResponse
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.security.core.Authentication
 *  org.springframework.security.core.context.SecurityContextHolder
 *  org.springframework.stereotype.Component
 */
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
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SessionTimeoutFilter
implements Filter {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SessionTimeoutFilter.class);
    private static final ConcurrentHashMap<String, LocalDateTime> lastActivityMap = new ConcurrentHashMap();

    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        String userId;
        Authentication auth;
        HttpServletRequest request = (HttpServletRequest)servletRequest;
        HttpServletResponse response = (HttpServletResponse)servletResponse;
        if (request.getRequestURI().endsWith("/auth/logout")) {
            auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                userId = auth.getName();
                lastActivityMap.remove(userId);
            }
            response.setHeader("Clear-Site-Data", "\"storage\"");
        }
        if ((auth = SecurityContextHolder.getContext().getAuthentication()) != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal().toString())) {
            long minutesElapsed;
            userId = auth.getName();
            long timeoutMinutes = 30L;
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime lastActive = lastActivityMap.get(userId);
            if (lastActive != null && (minutesElapsed = Duration.between(lastActive, now).toMinutes()) >= timeoutMinutes) {
                log.info("Session expired for user: {} due to inactivity ({} mins)", (Object)userId, (Object)minutesElapsed);
                lastActivityMap.remove(userId);
                SecurityContextHolder.clearContext();
                response.setStatus(401);
                response.setContentType("application/json");
                response.setHeader("Clear-Site-Data", "\"storage\"");
                response.getWriter().write("{\"success\": false, \"status\": 401, \"message\": \"Session expired due to inactivity.\", \"code\": \"SESSION_EXPIRED\"}");
                return;
            }
            lastActivityMap.put(userId, now);
        }
        filterChain.doFilter(servletRequest, servletResponse);
    }

    @Generated
    public SessionTimeoutFilter() {
    }
}
