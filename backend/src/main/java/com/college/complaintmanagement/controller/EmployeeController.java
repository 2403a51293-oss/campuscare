package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.dto.ResolutionRequest;
import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.exception.FileStorageException;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employee")
public class EmployeeController {

    private final UserService userService;
    private final ComplaintService complaintService;
    private final EmployeeService employeeService;
    private final ReportService reportService;
    private final NotificationService notificationService;

    public EmployeeController(UserService userService,
                              ComplaintService complaintService,
                              EmployeeService employeeService,
                              ReportService reportService,
                              NotificationService notificationService) {
        this.userService = userService;
        this.complaintService = complaintService;
        this.employeeService = employeeService;
        this.reportService = reportService;
        this.notificationService = notificationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User emp = userService.getById(principal.getId());
        model.addAttribute("user", emp);
        model.addAttribute("stats", reportService.getEmployeeDashboardStats(emp.getId()));
        model.addAttribute("avgResolutionHours", employeeService.averageResolutionHours(emp.getId()));
        model.addAttribute("avgRating", employeeService.averageRating(emp.getId()));
        model.addAttribute("recentComplaints", complaintService.findRecentEmployeeComplaints(emp.getId()));
        model.addAttribute("recentNotifications", notificationService.recent(emp.getId()));
        model.addAttribute("activeNav", "dashboard");
        return "employee/dashboard";
    }

    @GetMapping("/complaints")
    public String assignedComplaints(@RequestParam(required = false) ComplaintStatus status,
                                     @RequestParam(required = false) Boolean overdue,
                                     @RequestParam(defaultValue = "0") int page,
                                     @AuthenticationPrincipal CustomUserDetails principal,
                                     Model model) {
        User emp = userService.getById(principal.getId());
        var complaintsPage = complaintService.findEmployeeComplaints(
            emp.getId(), status, overdue, PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "updatedAt")));
        model.addAttribute("user", emp);
        model.addAttribute("complaintsPage", complaintsPage);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("overdueOnly", overdue);
        model.addAttribute("activeNav", Boolean.TRUE.equals(overdue) ? "overdue" : (status != null ? status.name().toLowerCase() : "assigned"));
        return "employee/complaints-list";
    }

    @GetMapping("/complaints/{id}")
    public String complaintDetail(@PathVariable Long id,
                                  @AuthenticationPrincipal CustomUserDetails principal,
                                  Model model) {
        User emp = userService.getById(principal.getId());
        Complaint complaint = complaintService.getAuthorizedComplaint(id, emp);
        model.addAttribute("user", emp);
        model.addAttribute("complaint", complaint);
        model.addAttribute("attachments", complaintService.getAttachments(id));
        model.addAttribute("historyList", complaintService.getHistory(id));
        model.addAttribute("comments", complaintService.getVisibleComments(id, emp));
        model.addAttribute("resolutionRequest", new ResolutionRequest());
        model.addAttribute("activeNav", "assigned");
        return "employee/complaint-detail";
    }

    @PostMapping("/complaints/{id}/start")
    public String startWork(@PathVariable Long id,
                            @RequestParam(required = false) String remarks,
                            @AuthenticationPrincipal CustomUserDetails principal,
                            RedirectAttributes redirect) {
        try {
            complaintService.acceptAndStartWork(id, userService.getById(principal.getId()), remarks);
            redirect.addFlashAttribute("success", "Complaint accepted and marked In Progress.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/employee/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/progress")
    public String addProgress(@PathVariable Long id,
                              @RequestParam String progressNote,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              RedirectAttributes redirect) {
        try {
            complaintService.addProgressUpdate(id, userService.getById(principal.getId()), progressNote);
            redirect.addFlashAttribute("success", "Progress update posted.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/employee/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/resolve")
    public String resolveComplaint(@PathVariable Long id,
                                   @Valid @ModelAttribute("resolutionRequest") ResolutionRequest request,
                                   BindingResult result,
                                   @RequestParam(value = "proofImages", required = false) List<MultipartFile> proofImages,
                                   @AuthenticationPrincipal CustomUserDetails principal,
                                   RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Resolution remarks must be at least 10 characters.");
            return "redirect:/employee/complaints/" + id;
        }
        try {
            complaintService.resolveComplaint(id, request, proofImages, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Complaint marked as Resolved.");
        } catch (InvalidOperationException | FileStorageException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/employee/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/reassign-request")
    public String requestReassignment(@PathVariable Long id,
                                      @RequestParam String reason,
                                      @AuthenticationPrincipal CustomUserDetails principal,
                                      RedirectAttributes redirect) {
        try {
            complaintService.requestReassignment(id, userService.getById(principal.getId()), reason);
            redirect.addFlashAttribute("success", "Reassignment request sent to administrators.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/employee/complaints/" + id;
    }

    @GetMapping("/performance")
    public String performance(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User emp = userService.getById(principal.getId());
        model.addAttribute("user", emp);
        model.addAttribute("stats", reportService.getEmployeeDashboardStats(emp.getId()));
        model.addAttribute("avgResolutionHours", employeeService.averageResolutionHours(emp.getId()));
        model.addAttribute("avgRating", employeeService.averageRating(emp.getId()));
        model.addAttribute("perf", employeeService.getPerformanceMetrics(emp.getId()));
        model.addAttribute("activeNav", "performance");
        return "employee/performance";
    }
}
