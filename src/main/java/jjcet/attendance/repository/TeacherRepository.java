/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.JpaSpecificationExecutor
 *  org.springframework.stereotype.Repository
 */
package jjcet.attendance.repository;

import java.util.Optional;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherRepository
extends JpaRepository<Teacher, Long>,
JpaSpecificationExecutor<Teacher> {
    public long countByActiveTrue();

    public Optional<Teacher> findByEmployeeIdIgnoreCase(String var1);

    public boolean existsByEmployeeIdIgnoreCase(String var1);

    public boolean existsByEmailIgnoreCase(String var1);

    public Optional<Teacher> findByEmailIgnoreCaseAndActiveTrue(String var1);

    public Optional<Teacher> findByUserId(Long var1);

    public Page<Teacher> findAllByOrderByIdDesc(Pageable var1);

    public long countByDepartment(Department var1);
}
