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
import jjcet.attendance.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttendanceSessionRepository
extends JpaRepository<AttendanceSession, Long> {
    public Optional<AttendanceSession> findBySessionId(String var1);

    public List<AttendanceSession> findByTeacherId(Long var1);

    public List<AttendanceSession> findByStatus(AttendanceSession.SessionStatus var1);
}
