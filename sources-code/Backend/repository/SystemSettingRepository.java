package jjcet.attendance.repository;

import java.util.Optional;
import jjcet.attendance.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemSettingRepository
extends JpaRepository<SystemSetting, String> {
    public Optional<SystemSetting> findBySettingKey(String var1);
}
