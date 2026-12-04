package jjcet.attendance.repository;

import java.util.List;
import jjcet.attendance.entity.CoAdminPermission;
import jjcet.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoAdminPermissionRepository extends JpaRepository<CoAdminPermission, Long> {
    List<CoAdminPermission> findByUserId(Long userId);

    List<CoAdminPermission> findByUser(User user);

    void deleteByUserId(Long userId);
}
