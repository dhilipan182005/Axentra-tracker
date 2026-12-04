package jjcet.attendance.repository;

import java.util.List;
import jjcet.attendance.entity.CoAdminScope;
import jjcet.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoAdminScopeRepository extends JpaRepository<CoAdminScope, Long> {
    List<CoAdminScope> findByUserId(Long userId);

    List<CoAdminScope> findByUser(User user);

    void deleteByUserId(Long userId);
}
