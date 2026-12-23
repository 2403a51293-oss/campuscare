package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.DepartmentService;
import com.college.complaintmanagement.service.ReportService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final DepartmentService departmentService;
    private final ReportService reportService;

    public HomeController(DepartmentService departmentService, ReportService reportService) {
        this.departmentService = departmentService;
        this.reportService = reportService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", departmentService.findAllActiveCategories());
        model.addAttribute("departments", departmentService.findAllActive());
        model.addAttribute("stats", reportService.getPublicLandingStats());
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboardRedirect(@AuthenticationPrincipal CustomUserDetails principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        return switch (principal.getRoleName()) {
            case "ROLE_ADMIN" -> "redirect:/admin/dashboard";
            case "ROLE_EMPLOYEE" -> "redirect:/employee/dashboard";
            default -> "redirect:/user/dashboard";
        };
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/403";
    }
}
