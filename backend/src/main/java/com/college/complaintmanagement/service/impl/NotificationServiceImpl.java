package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.entity.Notification;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.AccountStatus;
import com.college.complaintmanagement.enums.NotificationType;
import com.college.complaintmanagement.enums.Role;
import com.college.complaintmanagement.exception.ResourceNotFoundException;
import com.college.complaintmanagement.repository.NotificationRepository;
import com.college.complaintmanagement.repository.UserRepository;
import com.college.complaintmanagement.service.NotificationService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void notify(User recipient, Complaint complaint, NotificationType type,
                       String title, String message, String targetUrl) {
        if (recipient == null) {
            return;
        }
        notificationRepository.save(new Notification(recipient, complaint, type, title, message, targetUrl));
    }

    @Override
    @Transactional
    public void notifyAllAdmins(Complaint complaint, NotificationType type,
                                String title, String message, String targetUrl) {
        List<User> admins = userRepository.findByRoleAndAccountStatusOrderByFullNameAsc(Role.ADMIN, AccountStatus.ACTIVE);
        for (User admin : admins) {
            notificationRepository.save(new Notification(admin, complaint, type, title, message, targetUrl));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> recent(Long userId) {
        return notificationRepository.findTop8ByRecipientIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Notification> list(Long userId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findByIdAndRecipientId(notificationId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }
}
