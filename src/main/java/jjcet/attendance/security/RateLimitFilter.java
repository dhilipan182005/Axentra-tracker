/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.servlet.FilterChain
 *  jakarta.servlet.ServletException
 *  jakarta.servlet.ServletRequest
 *  jakarta.servlet.ServletResponse
 *  jakarta.servlet.http.HttpServletRequest
 *  jakarta.servlet.http.HttpServletResponse
 *  org.springframework.http.HttpStatus
 *  org.springframework.stereotype.Component
 *  org.springframework.web.filter.OncePerRequestFilter
 */
package jjcet.attendance.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import jjcet.attendance.security.ClientIpResolver;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RateLimitFilter
extends OncePerRequestFilter {
    private final ConcurrentHashMap<String, RequestBucket> buckets = new ConcurrentHashMap();
    private static final int MAX_REQUESTS = 300;
    private static final long WINDOW_MS = 60000L;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        RequestBucket bucket;
        String clientIp = ClientIpResolver.resolve(request);
        RequestBucket requestBucket = bucket = this.buckets.computeIfAbsent(clientIp, k -> new RequestBucket());
        synchronized (requestBucket) {
            long now = System.currentTimeMillis();
            if (now - bucket.startTime > 60000L) {
                bucket.startTime = now;
                bucket.count = 0;
            }
            if (bucket.count >= 300) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Too many requests. Please try again later.\"}");
                return;
            }
            ++bucket.count;
        }
        filterChain.doFilter((ServletRequest)request, (ServletResponse)response);
    }

    private static class RequestBucket {
        long startTime = System.currentTimeMillis();
        int count = 0;

        private RequestBucket() {
        }
    }
}
