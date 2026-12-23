package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.college.complaintmanagement.controller")
public class GlobalModelAttributes {

    private final NotificationService notificationService;

    public GlobalModelAttributes(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @ModelAttribute("unreadNotifications")
    public long unreadNotifications(@AuthenticationPrincipal CustomUserDetails principal) {
        if (principal == null) {
            return 0L;
        }
        return notificationService.unreadCount(principal.getId());
    }
}
