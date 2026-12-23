package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.entity.Notification;
import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.NotificationService;
import com.college.complaintmanagement.service.UserService;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @AuthenticationPrincipal CustomUserDetails principal,
                       Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("notificationsPage", notificationService.list(principal.getId(), PageRequest.of(page, 15)));
        model.addAttribute("activeNav", "notifications");
        return "notifications/list";
    }

    @GetMapping("/unread-summary")
    @ResponseBody
    public Map<String, Object> unreadSummary(@AuthenticationPrincipal CustomUserDetails principal) {
        long count = notificationService.unreadCount(principal.getId());
        List<Map<String, Object>> items = notificationService.recent(principal.getId()).stream()
            .map(n -> Map.<String, Object>of(
                "id", n.getId(),
                "title", n.getTitle(),
                "message", n.getMessage(),
                "targetUrl", n.getTargetUrl() != null ? n.getTargetUrl() : "/notifications",
                "read", n.isRead(),
                "createdAt", n.getCreatedAt().toString()
            )).toList();
        return Map.of("unreadCount", count, "items", items);
    }

    @PostMapping("/{id}/read")
    public String markRead(@PathVariable Long id,
                           @RequestParam(required = false) String redirectUrl,
                           @AuthenticationPrincipal CustomUserDetails principal) {
        notificationService.markAsRead(id, principal.getId());
        if (redirectUrl != null && redirectUrl.startsWith("/") && !redirectUrl.startsWith("//")) {
            return "redirect:" + redirectUrl;
        }
        return "redirect:/notifications";
    }

    @PostMapping("/mark-all-read")
    public String markAllRead(@AuthenticationPrincipal CustomUserDetails principal) {
        notificationService.markAllAsRead(principal.getId());
        return "redirect:/notifications";
    }
}
