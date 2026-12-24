package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.dto.AssignmentRequest;
import com.college.complaintmanagement.dto.EmployeeCreateRequest;
import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.AccountStatus;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.enums.Priority;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.*;
import com.college.complaintmanagement.util.CsvExportUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final EmployeeService employeeService;
    private final ComplaintService complaintService;
    private final DepartmentService departmentService;
    private final ReportService reportService;
    private final AuditService auditService;
    private final SettingService settingService;

    public AdminController(UserService userService,
                           EmployeeService employeeService,
                           ComplaintService complaintService,
                           DepartmentService departmentService,
                           ReportService reportService,
                           AuditService auditService,
                           SettingService settingService) {
        this.userService = userService;
        this.employeeService = employeeService;
        this.complaintService = complaintService;
        this.departmentService = departmentService;
        this.reportService = reportService;
        this.auditService = auditService;
        this.settingService = settingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("summary", reportService.getAdminDashboardSummary());
        model.addAttribute("monthlyTrend", reportService.getMonthlyTrend(6));
        model.addAttribute("deptBreakdown", reportService.getDepartmentBreakdown());
        model.addAttribute("categoryBreakdown", reportService.getCategoryBreakdown());
        model.addAttribute("statusBreakdown", reportService.getStatusBreakdown());
        model.addAttribute("priorityBreakdown", reportService.getPriorityBreakdown());
        model.addAttribute("recentComplaints", complaintService.searchAllComplaints(
            null, null, null, null, null, null, null, null, null,
            PageRequest.of(0, 6, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent());
        model.addAttribute("activeNav", "dashboard");
        return "admin/dashboard";
    }

    @GetMapping("/complaints")
    public String complaints(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Long departmentId,
                             @RequestParam(required = false) Long employeeId,
                             @RequestParam(required = false) Long categoryId,
                             @RequestParam(required = false) Priority priority,
                             @RequestParam(required = false) ComplaintStatus status,
                             @RequestParam(required = false) Boolean overdue,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                             @RequestParam(defaultValue = "0") int page,
                             @AuthenticationPrincipal CustomUserDetails principal,
                             Model model) {
        LocalDateTime from = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime to = toDate != null ? toDate.atTime(23, 59, 59) : null;

        Page<Complaint> complaintsPage = complaintService.searchAllComplaints(
            keyword, departmentId, employeeId, categoryId, priority, status, from, to, overdue,
            PageRequest.of(page, 12, Sort.by(Sort.Direction.DESC, "createdAt")));

        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("complaintsPage", complaintsPage);
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("categories", departmentService.findAllCategories());
        model.addAttribute("employees", employeeService.searchEmployees(null, null, PageRequest.of(0, 200)).getContent());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("employeeId", employeeId);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("overdueOnly", overdue);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("activeNav", Boolean.TRUE.equals(overdue) ? "overdue" : (status != null ? status.name().toLowerCase() : "complaints"));
        return "admin/complaints-list";
    }

    @GetMapping("/complaints/export")
    public void exportCsv(@RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Long departmentId,
                          @RequestParam(required = false) Long employeeId,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) Priority priority,
                          @RequestParam(required = false) ComplaintStatus status,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                          HttpServletResponse response) throws IOException {
        LocalDateTime from = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime to = toDate != null ? toDate.atTime(23, 59, 59) : null;
        List<Complaint> rows = complaintService.findAllForExport(keyword, departmentId, employeeId, categoryId, priority, status, from, to);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"complaints-export.csv\"");

        PrintWriter writer = response.getWriter();
        writer.println("Complaint Number,Title,Category,Department,Submitted By,Assigned Employee,Priority,Status,Overdue,Created At");
        for (Complaint c : rows) {
            writer.println(String.join(",",
                CsvExportUtil.escape(c.getComplaintNumber()),
                CsvExportUtil.escape(c.getTitle()),
                CsvExportUtil.escape(c.getCategory().getName()),
                CsvExportUtil.escape(c.getDepartment().getName()),
                CsvExportUtil.escape(c.getUser().getFullName()),
                CsvExportUtil.escape(c.getAssignedEmployee() != null ? c.getAssignedEmployee().getFullName() : "Unassigned"),
                CsvExportUtil.escape(c.getPriority().name()),
                CsvExportUtil.escape(c.getStatus().name()),
                CsvExportUtil.escape(c.isOverdue() ? "YES" : "NO"),
                CsvExportUtil.escape(c.getCreatedAt().toString())
            ));
        }
        writer.flush();
    }

    @GetMapping("/complaints/{id}")
    public String complaintDetail(@PathVariable Long id,
                                  @AuthenticationPrincipal CustomUserDetails principal,
                                  Model model) {
        User admin = userService.getById(principal.getId());
        Complaint complaint = complaintService.getAuthorizedComplaint(id, admin);
        List<User> deptEmployees = employeeService.findActiveEmployeesByDepartment(complaint.getDepartment().getId());
        Map<Long, Long> workloads = employeeService.activeWorkloadByEmployeeIds(deptEmployees);

        AssignmentRequest assignReq = new AssignmentRequest();
        assignReq.setDepartmentId(complaint.getDepartment().getId());
        assignReq.setPriority(complaint.getPriority());
        assignReq.setExpectedResolutionDate(complaint.getExpectedResolutionDate());

        model.addAttribute("user", admin);
        model.addAttribute("complaint", complaint);
        model.addAttribute("departments", departmentService.findAllActive());
        model.addAttribute("deptEmployees", deptEmployees);
        model.addAttribute("workloads", workloads);
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("assignmentRequest", assignReq);
        model.addAttribute("attachments", complaintService.getAttachments(id));
        model.addAttribute("historyList", complaintService.getHistory(id));
        model.addAttribute("assignments", complaintService.getAssignments(id));
        model.addAttribute("comments", complaintService.getVisibleComments(id, admin));
        model.addAttribute("activeNav", "complaints");
        return "admin/complaint-detail";
    }

    @PostMapping("/complaints/{id}/review")
    public String markReview(@PathVariable Long id,
                             @RequestParam(required = false) String remarks,
                             @AuthenticationPrincipal CustomUserDetails principal,
                             RedirectAttributes redirect) {
        try {
            complaintService.markUnderReview(id, userService.getById(principal.getId()), remarks);
            redirect.addFlashAttribute("success", "Complaint marked as Under Review.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/assign")
    public String assign(@PathVariable Long id,
                         @Valid @ModelAttribute("assignmentRequest") AssignmentRequest request,
                         BindingResult result,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Please select a valid department and active employee.");
            return "redirect:/admin/complaints/" + id;
        }
        try {
            complaintService.assignComplaint(id, request, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Complaint assigned successfully.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam String reason,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes redirect) {
        try {
            complaintService.rejectComplaint(id, reason, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Complaint rejected.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/resolve")
    public String resolve(@PathVariable Long id,
                          @RequestParam String resolutionRemarks,
                          @AuthenticationPrincipal CustomUserDetails principal,
                          RedirectAttributes redirect) {
        try {
            complaintService.resolveComplaintByAdmin(id, userService.getById(principal.getId()), resolutionRemarks);
            redirect.addFlashAttribute("success", "Complaint marked as resolved and the student has been notified.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/close")
    public String close(@PathVariable Long id,
                        @RequestParam(required = false) String remarks,
                        @AuthenticationPrincipal CustomUserDetails principal,
                        RedirectAttributes redirect) {
        try {
            complaintService.closeComplaintByAdmin(id, userService.getById(principal.getId()), remarks);
            redirect.addFlashAttribute("success", "Complaint closed.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @RequestParam String commentText,
                             @RequestParam(defaultValue = "false") boolean internalNote,
                             @AuthenticationPrincipal CustomUserDetails principal,
                             RedirectAttributes redirect) {
        try {
            complaintService.addComment(id, userService.getById(principal.getId()), commentText, internalNote);
            redirect.addFlashAttribute("success", internalNote ? "Internal note added." : "Comment added.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/complaints/" + id;
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String keyword,
                        @RequestParam(defaultValue = "0") int page,
                        @AuthenticationPrincipal CustomUserDetails principal,
                        Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("usersPage", userService.searchUsers(keyword, PageRequest.of(page, 12, Sort.by("fullName"))));
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeNav", "users");
        return "admin/users";
    }

    @PostMapping("/users/{id}/status")
    public String toggleUserStatus(@PathVariable Long id,
                                   @RequestParam AccountStatus status,
                                   @RequestParam(defaultValue = "/admin/users") String returnTo,
                                   @AuthenticationPrincipal CustomUserDetails principal,
                                   RedirectAttributes redirect) {
        try {
            userService.updateAccountStatus(id, status, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Account status updated to " + status.getDisplayName() + ".");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:" + (returnTo.startsWith("/admin/") ? returnTo : "/admin/users");
    }

    @PostMapping("/users/{id}/reset-token")
    public String issueResetToken(@PathVariable Long id,
                                  @RequestParam(defaultValue = "/admin/users") String returnTo,
                                  @AuthenticationPrincipal CustomUserDetails principal,
                                  RedirectAttributes redirect) {
        String code = userService.issuePasswordResetToken(id, userService.getById(principal.getId()));
        redirect.addFlashAttribute("success",
            "Temporary 30-minute password recovery code generated: " + code + " (share securely with the user).");
        return "redirect:" + (returnTo.startsWith("/admin/") ? returnTo : "/admin/users");
    }

    @GetMapping("/employees")
    public String employees(@RequestParam(required = false) Long departmentId,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "0") int page,
                            @AuthenticationPrincipal CustomUserDetails principal,
                            Model model) {
        Page<User> empPage = employeeService.searchEmployees(departmentId, keyword, PageRequest.of(page, 12, Sort.by("fullName")));
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("employeesPage", empPage);
        model.addAttribute("workloads", employeeService.activeWorkloadByEmployeeIds(empPage.getContent()));
        model.addAttribute("departments", departmentService.findAllActive());
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("employeeRequest", new EmployeeCreateRequest());
        model.addAttribute("activeNav", "employees");
        return "admin/employees";
    }

    @PostMapping("/employees/create")
    public String createEmployee(@Valid @ModelAttribute("employeeRequest") EmployeeCreateRequest request,
                                 BindingResult result,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Please fill in all required employee fields correctly.");
            return "redirect:/admin/employees";
        }
        try {
            employeeService.createEmployee(request, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Employee account created successfully.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/employees";
    }

    @PostMapping("/employees/{id}/update")
    public String updateEmployee(@PathVariable Long id,
                                 @Valid @ModelAttribute EmployeeCreateRequest request,
                                 BindingResult result,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Invalid employee details.");
            return "redirect:/admin/employees";
        }
        try {
            employeeService.updateEmployee(id, request, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Employee details updated.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/employees";
    }

    @GetMapping("/audit-logs")
    public String auditLogs(@RequestParam(required = false) String action,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "0") int page,
                            @AuthenticationPrincipal CustomUserDetails principal,
                            Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("logsPage", auditService.search(action, keyword, PageRequest.of(page, 20)));
        model.addAttribute("action", action);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeNav", "audit");
        return "admin/audit-logs";
    }

    @GetMapping("/settings")
    public String settings(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("settings", settingService.findAll());
        model.addAttribute("activeNav", "settings");
        return "admin/settings";
    }

    @PostMapping("/settings/update")
    public String updateSetting(@RequestParam String key,
                                @RequestParam String value,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirect) {
        settingService.updateSetting(key, value, userService.getById(principal.getId()));
        redirect.addFlashAttribute("success", "Setting updated.");
        return "redirect:/admin/settings";
    }
}
