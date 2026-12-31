package com.example.rapicon.Repository;

import com.example.rapicon.Models.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemSettingRepo extends JpaRepository<SystemSetting, Long> {

    SystemSetting findBySettingKey(String settingKey);
}
