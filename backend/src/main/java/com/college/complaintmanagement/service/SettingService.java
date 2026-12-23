package com.college.complaintmanagement.service;

import com.college.complaintmanagement.entity.ApplicationSetting;
import com.college.complaintmanagement.entity.User;
import java.util.List;

public interface SettingService {
    List<ApplicationSetting> findAll();
    void updateSetting(String key, String value, User admin);
}
