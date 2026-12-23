package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.entity.AuditLog;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.repository.AuditLogRepository;
import com.college.complaintmanagement.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional
    public void log(User actor, String action, String entityType, String entityId, String details, String ipAddress) {
        String email = actor != null ? actor.getEmail() : "SYSTEM";
        auditLogRepository.save(new AuditLog(actor, email, action, entityType, entityId, details, ipAddress));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> search(String action, String keyword, Pageable pageable) {
        String cleanAction = (action == null || action.isBlank()) ? null : action.trim();
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return auditLogRepository.search(cleanAction, cleanKeyword, pageable);
    }
}
