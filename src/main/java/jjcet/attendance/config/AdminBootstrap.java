/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.boot.CommandLineRunner
 *  org.springframework.core.annotation.Order
 *  org.springframework.dao.DataIntegrityViolationException
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.stereotype.Component
 *  org.springframework.transaction.annotation.Transactional
 */
package jjcet.attendance.config;

import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.User;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.UserRepository;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(value=1)
public class AdminBootstrap
implements CommandLineRunner {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    @Value(value="${app.admin.id:ADMIN001}")
    private String adminId;
    @Value(value="${app.admin.password:Jjcet@PlacementCell}")
    private String adminPassword;
    @Value(value="${app.admin.name:Placement Cell Administrator}")
    private String adminName;
    @Value(value="${app.admin.email:administration@jjcet.ac.in}")
    private String adminEmail;

    @Transactional
    public void run(String ... args) {
        log.info("Checking bootstrap administrator configuration...");
        if (this.adminId == null || this.adminId.trim().isEmpty()) {
            log.warn("app.admin.id is missing. Skipping bootstrap administrator creation.");
            return;
        }
        if (this.adminPassword == null || this.adminPassword.trim().isEmpty()) {
            log.warn("app.admin.password is missing. Skipping bootstrap administrator creation.");
            return;
        }
        String normalizedAdminId = this.adminId.trim().toUpperCase();
        String normalizedEmail = this.adminEmail != null ? this.adminEmail.trim().toLowerCase() : null;
        try {
            User bootstrapAdmin;
            User userByEmail;
            User userById = this.userRepository.findByUserIdIgnoreCase(normalizedAdminId).orElse(null);
            User user = userByEmail = normalizedEmail != null ? (User)this.userRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null) : null;
            if (userById != null && userByEmail != null && !userById.getId().equals(userByEmail.getId())) {
                log.error("Bootstrap conflict: app.admin.id belongs to one account, but app.admin.email belongs to another. Manual intervention required.");
                return;
            }
            User user2 = bootstrapAdmin = userById != null ? userById : userByEmail;
            if (bootstrapAdmin == null) {
                User admin = User.builder().fullName(this.adminName != null ? this.adminName.trim() : "System Administrator").userId(normalizedAdminId).password(this.passwordEncoder.encode((CharSequence)this.adminPassword)).email(normalizedEmail).role(Role.ADMIN).active(true).failedLoginAttempts(0).build();
                this.userRepository.save(admin);
                log.info("Bootstrap administrator created successfully with ADMIN role.");
                this.ensureAdminHasTeacherRecord(admin, normalizedAdminId);
            } else {
                log.info("Bootstrap administrator already exists.");
                boolean updated = false;
                if (bootstrapAdmin.getRole() != Role.ADMIN) {
                    log.warn("Bootstrap administrator is missing ADMIN authority. Restoring authority...");
                    bootstrapAdmin.setRole(Role.ADMIN);
                    updated = true;
                }
                if (!bootstrapAdmin.isActive()) {
                    log.warn("Bootstrap administrator is deactivated. Restoring active status...");
                    bootstrapAdmin.setActive(true);
                    updated = true;
                }
                if (updated) {
                    this.userRepository.save(bootstrapAdmin);
                    log.info("Bootstrap administrator authority restored successfully.");
                } else {
                    log.info("Bootstrap administrator authority is intact.");
                }
                this.ensureAdminHasTeacherRecord(bootstrapAdmin, normalizedAdminId);
            }
        }
        catch (DataIntegrityViolationException e) {
            if (this.userRepository.existsByUserIdIgnoreCase(normalizedAdminId)) {
                log.info("Bootstrap administrator already exists (created concurrently).");
            }
            log.error("Failed to create bootstrap administrator due to database constraint violation.", (Throwable)e);
            throw e;
        }
        catch (Exception e) {
            log.error("Failed to execute bootstrap administrator creation.", (Throwable)e);
            throw e;
        }
    }

    private void ensureAdminHasTeacherRecord(User admin, String normalizedAdminId) {
        if (this.teacherRepository.findByUserId(admin.getId()).isPresent()) {
            return;
        }
        String employeeId = "ADMIN-" + normalizedAdminId;
        if (this.teacherRepository.existsByEmployeeIdIgnoreCase(employeeId)) {
            log.warn("Teacher employeeId {} already exists but isn't linked to the bootstrap admin's User row. Skipping auto-create to avoid a duplicate/unique-constraint conflict -- link it manually if needed.", (Object)employeeId);
            return;
        }
        Teacher adminTeacher = Teacher.builder().user(admin).employeeId(employeeId).fullName(admin.getFullName()).email(admin.getEmail()).accessType("ADMIN").designation("Administrator").active(true).build();
        this.teacherRepository.save(adminTeacher);
        log.info("Created linked Teacher record for bootstrap administrator (employeeId={}).", (Object)employeeId);
    }

    @Generated
    public AdminBootstrap(UserRepository userRepository, TeacherRepository teacherRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
    }
}
