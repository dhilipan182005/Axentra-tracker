/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package jjcet.attendance.repository;

import java.util.List;
import java.util.Optional;
import jjcet.attendance.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository
extends JpaRepository<AuditLog, Long> {
    public List<AuditLog> findAllByOrderByTimestampDesc();

    public Optional<AuditLog> findTopByUserIdAndActionOrderByTimestampDesc(String var1, String var2);
}
