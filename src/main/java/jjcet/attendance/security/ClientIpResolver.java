/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.servlet.http.HttpServletRequest
 */
package jjcet.attendance.security;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientIpResolver {
    private ClientIpResolver() {
    }

    public static String resolve(HttpServletRequest request) {
        if (request == null) {
            return "UNKNOWN";
        }
        String ip = ClientIpResolver.firstNonEmpty(request.getHeader("X-Forwarded-For"));
        if (ip == null) {
            ip = ClientIpResolver.firstNonEmpty(request.getHeader("Proxy-Client-IP"));
        }
        if (ip == null) {
            ip = ClientIpResolver.firstNonEmpty(request.getHeader("WL-Proxy-Client-IP"));
        }
        if (ip == null) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "UNKNOWN";
    }

    private static String firstNonEmpty(String value) {
        if (value == null || value.isEmpty() || "unknown".equalsIgnoreCase(value)) {
            return null;
        }
        return value;
    }
}
