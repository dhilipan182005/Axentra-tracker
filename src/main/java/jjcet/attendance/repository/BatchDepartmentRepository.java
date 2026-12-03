/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package jjcet.attendance.repository;

import java.util.List;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.BatchDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BatchDepartmentRepository
extends JpaRepository<BatchDepartment, Long> {
    public List<BatchDepartment> findByBatch(Batch var1);

    public List<BatchDepartment> findByBatchId(Long var1);

    public List<BatchDepartment> findByDepartmentId(Long var1);

    public void deleteByBatch(Batch var1);
}
