package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.ApplicationSetting;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationSettingRepository extends JpaRepository<ApplicationSetting, Long> {
    Optional<ApplicationSetting> findBySettingKey(String settingKey);
}
