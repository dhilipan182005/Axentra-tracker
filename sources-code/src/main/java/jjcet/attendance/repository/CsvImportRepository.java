package jjcet.attendance.repository;

import java.util.List;
import jjcet.attendance.entity.CsvImport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CsvImportRepository
extends JpaRepository<CsvImport, Long> {
    public List<CsvImport> findByFileHashOrderByCreatedAtDesc(String var1);
}
