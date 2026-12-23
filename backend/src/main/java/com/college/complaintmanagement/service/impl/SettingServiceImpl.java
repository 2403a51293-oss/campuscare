package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.entity.ApplicationSetting;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.exception.ResourceNotFoundException;
import com.college.complaintmanagement.repository.ApplicationSettingRepository;
import com.college.complaintmanagement.service.AuditService;
import com.college.complaintmanagement.service.SettingService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettingServiceImpl implements SettingService {

    private final ApplicationSettingRepository settingRepository;
    private final AuditService auditService;

    public SettingServiceImpl(ApplicationSettingRepository settingRepository, AuditService auditService) {
        this.settingRepository = settingRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationSetting> findAll() {
        return settingRepository.findAll();
    }

    @Override
    @Transactional
    public void updateSetting(String key, String value, User admin) {
        ApplicationSetting setting = settingRepository.findBySettingKey(key)
            .orElseThrow(() -> new ResourceNotFoundException("Setting not found: " + key));
        setting.setSettingValue(value.trim());
        settingRepository.save(setting);
        auditService.log(admin, "SETTING_UPDATED", "ApplicationSetting", String.valueOf(setting.getId()),
            key + " = " + value.trim(), null);
    }
}
