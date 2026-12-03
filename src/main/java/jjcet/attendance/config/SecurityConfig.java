/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.Module
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.fasterxml.jackson.databind.SerializationFeature
 *  com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
 *  jakarta.servlet.Filter
 *  lombok.Generated
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.http.HttpMethod
 *  org.springframework.security.authentication.AuthenticationManager
 *  org.springframework.security.authentication.AuthenticationProvider
 *  org.springframework.security.authentication.dao.DaoAuthenticationProvider
 *  org.springframework.security.config.Customizer
 *  org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
 *  org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
 *  org.springframework.security.config.annotation.web.builders.HttpSecurity
 *  org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer$AuthorizedUrl
 *  org.springframework.security.config.http.SessionCreationPolicy
 *  org.springframework.security.core.userdetails.UserDetailsService
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.security.web.SecurityFilterChain
 *  org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
 */
package jjcet.attendance.config;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.Filter;
import jjcet.attendance.dto.response.ErrorResponse;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.security.CustomUserDetailsService;
import jjcet.attendance.security.JwtFilter;
import jjcet.attendance.security.JwtUtil;
import jjcet.attendance.security.RateLimitFilter;
import jjcet.attendance.security.SessionTimeoutFilter;
import lombok.Generated;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionTimeoutFilter sessionTimeoutFilter;
    private final RateLimitFilter rateLimitFilter;
    private ObjectMapper objectMapper = new ObjectMapper().registerModule((Module)new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private CustomUserDetailsService userDetailsService() {
        return new CustomUserDetailsService(this.userRepository);
    }

    @Bean
    public JwtFilter jwtFilter() {
        return new JwtFilter(this.jwtUtil, this.userDetailsService());
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider((UserDetailsService)this.userDetailsService());
        provider.setPasswordEncoder(this.passwordEncoder);
        provider.setHideUserNotFoundExceptions(true);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable()).sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).headers(headers -> headers.xssProtection(Customizer.withDefaults()).contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'; script-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://cdnjs.cloudflare.com; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com https://cdnjs.cloudflare.com; font-src 'self' https://fonts.gstatic.com data:; img-src 'self' data:; frame-ancestors 'self';")).frameOptions(frame -> frame.sameOrigin()).httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000L)).cacheControl(cache -> cache.disable())).authorizeHttpRequests(auth -> ((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)((AuthorizeHttpRequestsConfigurer.AuthorizedUrl)auth.requestMatchers(HttpMethod.OPTIONS, new String[]{"/**"})).permitAll().requestMatchers(new String[]{"/", "/*.html", "/css/**", "/js/**", "/assets/**", "/favicon.ico", "/api/auth/login", "/api/auth/logout", "/api/auth/forgot-password", "/api/auth/reset-password", "/actuator/health", "/health", "/h2-console/**"})).permitAll().requestMatchers(HttpMethod.GET, new String[]{"/api/admin/departments", "/api/admin/departments/**", "/api/admin/batches", "/api/admin/sections", "/api/admin/settings", "/api/admin/settings/**", "/api/admin/attendance/unmarked"})).hasAnyRole(new String[]{"ADMIN", "TEACHER"}).requestMatchers(new String[]{"/api/admin/roles/**"})).hasRole("ADMIN").requestMatchers(new String[]{"/api/admin/**"})).hasRole("ADMIN").requestMatchers(new String[]{"/api/teacher/**"})).hasAnyRole(new String[]{"ADMIN", "TEACHER"}).requestMatchers(new String[]{"/api/attendance/**"})).hasAnyRole(new String[]{"ADMIN", "TEACHER"}).anyRequest()).authenticated()).authenticationProvider(this.authenticationProvider()).addFilterBefore((Filter)this.rateLimitFilter, UsernamePasswordAuthenticationFilter.class).addFilterBefore((Filter)jwtFilter, UsernamePasswordAuthenticationFilter.class).addFilterAfter((Filter)this.sessionTimeoutFilter, JwtFilter.class).exceptionHandling(ex -> ex.authenticationEntryPoint((req, res, e) -> {
            res.setStatus(401);
            res.setContentType("application/json");
            ErrorResponse err = ErrorResponse.builder().status(401).error("Unauthorized").code("AUTHENTICATION_REQUIRED").message("Authentication required. Please log in.").path(req.getRequestURI()).build();
            res.getWriter().write(this.objectMapper.writeValueAsString((Object)err));
        }).accessDeniedHandler((req, res, e) -> {
            res.setStatus(403);
            res.setContentType("application/json");
            ErrorResponse err = ErrorResponse.builder().status(403).error("Forbidden").code("ACCESS_DENIED").message("You do not have permission to access this resource.").path(req.getRequestURI()).build();
            res.getWriter().write(this.objectMapper.writeValueAsString((Object)err));
        }));
        return (SecurityFilterChain)http.build();
    }

    @Generated
    public SecurityConfig(JwtUtil jwtUtil, UserRepository userRepository, PasswordEncoder passwordEncoder, SessionTimeoutFilter sessionTimeoutFilter, RateLimitFilter rateLimitFilter) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionTimeoutFilter = sessionTimeoutFilter;
        this.rateLimitFilter = rateLimitFilter;
    }
}
