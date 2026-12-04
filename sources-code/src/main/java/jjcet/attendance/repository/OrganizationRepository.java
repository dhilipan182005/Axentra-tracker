package jjcet.attendance.repository;

import java.util.Optional;
import jjcet.attendance.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    Optional<Organization> findByOrgCodeIgnoreCase(String orgCode);

    Optional<Organization> findFirstByActiveTrueOrderByIdAsc();
}
