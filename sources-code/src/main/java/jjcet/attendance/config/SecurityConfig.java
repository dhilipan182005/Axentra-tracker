package jjcet.attendance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jjcet.attendance.dto.response.ErrorResponse;
import jjcet.attendance.repository.CoAdminPermissionRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.security.CustomUserDetailsService;
import jjcet.attendance.security.JwtFilter;
import jjcet.attendance.security.JwtUtil;
import jjcet.attendance.security.RateLimitFilter;
import jjcet.attendance.security.SessionTimeoutFilter;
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
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final CoAdminPermissionRepository coAdminPermissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionTimeoutFilter sessionTimeoutFilter;
    private final RateLimitFilter rateLimitFilter;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public SecurityConfig(
            JwtUtil jwtUtil,
            UserRepository userRepository,
            CoAdminPermissionRepository coAdminPermissionRepository,
            PasswordEncoder passwordEncoder,
            SessionTimeoutFilter sessionTimeoutFilter,
            RateLimitFilter rateLimitFilter) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.coAdminPermissionRepository = coAdminPermissionRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionTimeoutFilter = sessionTimeoutFilter;
        this.rateLimitFilter = rateLimitFilter;
    }

    private CustomUserDetailsService userDetailsService() {
        return new CustomUserDetailsService(this.userRepository, this.coAdminPermissionRepository);
    }

    @Bean
    public JwtFilter jwtFilter() {
        return new JwtFilter(this.jwtUtil, this.userDetailsService());
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(this.userDetailsService());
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
        http.cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers
                        .xssProtection(Customizer.withDefaults())
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self'; script-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://cdnjs.cloudflare.com; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com https://cdnjs.cloudflare.com; font-src 'self' https://fonts.gstatic.com data:; img-src 'self' data:; frame-ancestors 'self';"))
                        .frameOptions(frame -> frame.sameOrigin())
                        .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000L))
                        .cacheControl(cache -> cache.disable()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/", "/*.html", "/css/**", "/js/**", "/assets/**", "/favicon.ico",
                                "/api/org/config",
                                "/api/auth/login", "/api/auth/logout", "/api/auth/forgot-password", "/api/auth/reset-password",
                                "/actuator/health", "/health", "/api/health", "/h2-console/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/admin/departments", "/api/admin/departments/**",
                                "/api/admin/batches", "/api/admin/batches/detailed",
                                "/api/admin/sections",
                                "/api/admin/settings", "/api/admin/settings/**",
                                "/api/admin/attendance/unmarked")
                        .hasAnyRole("ADMIN", "CO_ADMIN", "USER")
                        .requestMatchers("/api/admin/organization", "/api/admin/users/**", "/api/admin/roles/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/api/admin/**")
                        .hasAnyRole("ADMIN", "CO_ADMIN")
                        .requestMatchers("/api/teacher/**", "/api/user/**", "/api/attendance/**")
                        .hasAnyRole("ADMIN", "CO_ADMIN", "USER")
                        .anyRequest().authenticated())
                .authenticationProvider(this.authenticationProvider())
                .addFilterBefore(this.rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(this.sessionTimeoutFilter, JwtFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> {
                            res.setStatus(401);
                            res.setContentType("application/json");
                            ErrorResponse err = ErrorResponse.builder()
                                    .status(401)
                                    .error("Unauthorized")
                                    .code("AUTHENTICATION_REQUIRED")
                                    .message("Authentication required. Please log in.")
                                    .path(req.getRequestURI())
                                    .build();
                            res.getWriter().write(this.objectMapper.writeValueAsString(err));
                        })
                        .accessDeniedHandler((req, res, e) -> {
                            res.setStatus(403);
                            res.setContentType("application/json");
                            ErrorResponse err = ErrorResponse.builder()
                                    .status(403)
                                    .error("Forbidden")
                                    .code("ACCESS_DENIED")
                                    .message("You do not have permission to access this resource.")
                                    .path(req.getRequestURI())
                                    .build();
                            res.getWriter().write(this.objectMapper.writeValueAsString(err));
                        }));
        return http.build();
    }
}
