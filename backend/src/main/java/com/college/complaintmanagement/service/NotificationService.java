package com.college.complaintmanagement.service;

import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.entity.Notification;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.NotificationType;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    void notify(User recipient, Complaint complaint, NotificationType type, String title, String message, String targetUrl);
    void notifyAllAdmins(Complaint complaint, NotificationType type, String title, String message, String targetUrl);
    long unreadCount(Long userId);
    List<Notification> recent(Long userId);
    Page<Notification> list(Long userId, Pageable pageable);
    void markAsRead(Long notificationId, Long userId);
    void markAllAsRead(Long userId);
}
