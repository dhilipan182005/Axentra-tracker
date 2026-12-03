/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.annotation.PostConstruct
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.context.annotation.Configuration
 */
package jjcet.attendance.config;

import jakarta.annotation.PostConstruct;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StartupValidator {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(StartupValidator.class);
    @Value(value="${jwt.secret:}")
    private String jwtSecret;
    @Value(value="${spring.datasource.url:}")
    private String dbUrl;

    @PostConstruct
    public void validateConfiguration() {
        log.info("=================================================");
        log.info("JJCET Attendance Management System \u2014 Local Server");
        log.info("Database URL: {}", (Object)this.dbUrl);
        log.info("JWT Auth Configured: {}", (Object)(this.jwtSecret != null && this.jwtSecret.length() >= 32 ? "YES (Secure)" : "DEFAULT DEV KEY"));
        log.info("=================================================");
    }
}
