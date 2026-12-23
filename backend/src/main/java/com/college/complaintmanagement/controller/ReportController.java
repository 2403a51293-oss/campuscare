package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.FeedbackService;
import com.college.complaintmanagement.service.ReportService;
import com.college.complaintmanagement.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/reports")
public class ReportController {

    private final ReportService reportService;
    private final FeedbackService feedbackService;
    private final UserService userService;

    public ReportController(ReportService reportService,
                            FeedbackService feedbackService,
                            UserService userService) {
        this.reportService = reportService;
        this.feedbackService = feedbackService;
        this.userService = userService;
    }

    @GetMapping
    public String reports(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("summary", reportService.getAdminDashboardSummary());
        model.addAttribute("monthlyTrend", reportService.getMonthlyTrend(12));
        model.addAttribute("deptBreakdown", reportService.getDepartmentBreakdown());
        model.addAttribute("categoryBreakdown", reportService.getCategoryBreakdown());
        model.addAttribute("statusBreakdown", reportService.getStatusBreakdown());
        model.addAttribute("priorityBreakdown", reportService.getPriorityBreakdown());
        model.addAttribute("deptRatings", feedbackService.getDepartmentRatings());
        model.addAttribute("activeNav", "reports");
        return "reports/index";
    }
}
