/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.EntityGraph
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.JpaSpecificationExecutor
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 *  org.springframework.stereotype.Repository
 */
package jjcet.attendance.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository
extends JpaRepository<Student, Long>,
JpaSpecificationExecutor<Student> {
    @Query(value="SELECT COUNT(s) FROM Student s WHERE s.active = true AND (:academicYear IS NULL OR s.academicYear = :academicYear) AND (:departmentId IS NULL OR s.department.id = :departmentId) AND (:batchId IS NULL OR EXISTS (SELECT 1 FROM StudentBatch sb WHERE sb.student = s AND sb.batch.id = :batchId))")
    public long countByActiveTrue(@Param(value="academicYear") Integer var1, @Param(value="departmentId") Long var2, @Param(value="batchId") Long var3);

    public long countByActiveTrueAndDepartmentId(Long var1);

    public long countByActiveTrueAndSectionIdIn(Collection<Long> var1);

    @Query(value="SELECT COUNT(s) FROM Student s WHERE s.active = true AND s.eveningClassEnabled = true")
    public long countEveningEnabled();

    @Query(value="SELECT COUNT(s) FROM Student s WHERE s.active = true AND (s.eveningClassEnabled = false OR s.eveningClassEnabled IS NULL)")
    public long countEveningDisabled();

    public Optional<Student> findByRegisterNumberIgnoreCase(String var1);

    public boolean existsByRegisterNumberIgnoreCase(String var1);

    public Page<Student> findAll(Pageable var1);

    public long countByDepartment(Department var1);

    public long countByDepartmentAndAcademicYear(Department var1, Integer var2);

    @Query(value="SELECT s.department.id, COUNT(s) FROM Student s WHERE s.active = true AND (:academicYear IS NULL OR s.academicYear = :academicYear) GROUP BY s.department.id")
    public List<Object[]> countStudentsPerDepartment(@Param(value="academicYear") Integer var1);

    public List<Student> findByDepartmentId(Long var1);

    public long countByDepartmentIdAndActiveTrue(Long var1);

    @Query(value="SELECT s FROM Student s WHERE s.department.id = :deptId AND s.active = true AND (:query IS NULL OR LOWER(s.studentName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :query, '%')))")
    public List<Student> searchByDepartmentAndQuery(@Param(value="deptId") Long var1, @Param(value="query") String var2);

    public boolean existsByDepartmentId(Long var1);

    public boolean existsByDepartmentIdAndActiveTrue(Long var1);

    @EntityGraph(attributePaths={"department", "section"})
    public List<Student> findByActiveTrue();

    @EntityGraph(attributePaths={"department", "section"})
    @Query(value="SELECT s FROM Student s WHERE s.active = true AND (LOWER(s.studentName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :query, '%')))")
    public List<Student> searchAllByQuery(@Param(value="query") String var1);
}
