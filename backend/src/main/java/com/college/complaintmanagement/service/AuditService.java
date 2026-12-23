package com.college.complaintmanagement.service;

import com.college.complaintmanagement.entity.AuditLog;
import com.college.complaintmanagement.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditService {
    void log(User actor, String action, String entityType, String entityId, String details, String ipAddress);
    Page<AuditLog> search(String action, String keyword, Pageable pageable);
}
