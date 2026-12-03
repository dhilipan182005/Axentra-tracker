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
import jjcet.attendance.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectionRepository
extends JpaRepository<Section, Long> {
    public List<Section> findByActiveTrue();

    public List<Section> findByDepartmentId(Long var1);

    public List<Section> findByDepartmentIdAndActiveTrue(Long var1);

    public Optional<Section> findBySectionNameIgnoreCaseAndDepartmentId(String var1, Long var2);

    public boolean existsBySectionNameIgnoreCaseAndDepartmentId(String var1, Long var2);

    public boolean existsBySectionNameIgnoreCaseAndDepartmentIdAndIdNot(String var1, Long var2, Long var3);

    public long countByDepartmentId(Long var1);
}
