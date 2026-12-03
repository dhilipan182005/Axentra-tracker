package jjcet.attendance.repository;

import java.util.List;
import jjcet.attendance.entity.AttendanceCorrectionRequest;
import jjcet.attendance.entity.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttendanceCorrectionRequestRepository extends JpaRepository<AttendanceCorrectionRequest, Long> {
    List<AttendanceCorrectionRequest> findByRequester(User requester, Sort sort);
    List<AttendanceCorrectionRequest> findByStatus(String status, Sort sort);
}
