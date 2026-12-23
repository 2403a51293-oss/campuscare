package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    @Query("SELECT a FROM AuditLog a WHERE (:action IS NULL OR a.action = :action) " +
           "AND (:keyword IS NULL OR LOWER(COALESCE(a.actorEmail, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(COALESCE(a.details, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY a.createdAt DESC")
    Page<AuditLog> search(@Param("action") String action, @Param("keyword") String keyword, Pageable pageable);
}
