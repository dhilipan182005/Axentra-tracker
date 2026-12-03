/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package jjcet.attendance.repository;

import java.util.Optional;
import jjcet.attendance.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PasswordResetTokenRepository
extends JpaRepository<PasswordResetToken, Long> {
    public Optional<PasswordResetToken> findByTokenHash(String var1);
}
