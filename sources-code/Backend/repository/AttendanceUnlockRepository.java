package jjcet.attendance.repository;

import java.time.LocalDate;
import java.util.Optional;
import jjcet.attendance.entity.AttendanceUnlock;
import jjcet.attendance.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttendanceUnlockRepository
extends JpaRepository<AttendanceUnlock, Long> {
    public Optional<AttendanceUnlock> findByDateAndSession(LocalDate var1, Session var2);
}
