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
import jjcet.attendance.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BatchRepository
extends JpaRepository<Batch, Long> {
    public long countByActiveTrue();

    public List<Batch> findByNameIgnoreCase(String var1);

    public List<Batch> findByNameIgnoreCaseAndActiveTrue(String var1);

    public Optional<Batch> findByNameIgnoreCaseAndBatchYear(String var1, Integer var2);

    public Optional<Batch> findByNameIgnoreCaseAndBatchYearIsNull(String var1);

    public boolean existsByNameIgnoreCaseAndBatchYear(String var1, Integer var2);

    public boolean existsByNameIgnoreCaseAndBatchYearIsNull(String var1);

    public boolean existsByNameIgnoreCaseAndBatchYearAndIdNot(String var1, Integer var2, Long var3);

    public boolean existsByNameIgnoreCaseAndBatchYearIsNullAndIdNot(String var1, Long var2);

    public List<Batch> findByActiveTrue();
}
