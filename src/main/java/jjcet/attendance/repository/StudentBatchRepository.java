/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 *  org.springframework.stereotype.Repository
 */
package jjcet.attendance.repository;

import java.util.Collection;
import java.util.List;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.StudentBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentBatchRepository
extends JpaRepository<StudentBatch, Long> {
    public List<StudentBatch> findByStudent(Student var1);

    public List<StudentBatch> findByStudentIdIn(Collection<Long> var1);

    public List<StudentBatch> findByBatch(Batch var1);

    public List<StudentBatch> findByBatchId(Long var1);

    public boolean existsByStudentAndBatch(Student var1, Batch var2);

    public long countByBatchIdAndStudentActiveTrue(Long var1);

    @Query(value="SELECT sb.batch.id, COUNT(DISTINCT sb.student) FROM StudentBatch sb WHERE sb.student.active = true AND (:academicYear IS NULL OR sb.student.academicYear = :academicYear) GROUP BY sb.batch.id")
    public List<Object[]> countActiveStudentsPerBatch(@Param(value="academicYear") Integer var1);
}
