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
import jjcet.attendance.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepository
extends JpaRepository<Department, Long> {
    public long countByActiveTrue();

    public Optional<Department> findByNameIgnoreCase(String var1);

    public boolean existsByNameIgnoreCase(String var1);

    public List<Department> findByActiveTrue();

    public Optional<Department> findByDepartmentCode(String var1);

    public boolean existsByDepartmentCodeIgnoreCase(String var1);
}
