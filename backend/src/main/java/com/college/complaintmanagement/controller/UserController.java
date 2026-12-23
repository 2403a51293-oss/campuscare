package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.dto.ComplaintRequest;
import com.college.complaintmanagement.dto.FeedbackRequest;
import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.enums.Priority;
import com.college.complaintmanagement.exception.FileStorageException;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.exception.ResourceNotFoundException;
import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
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
@RequestMapping("/user")
public class UserController {

    private static final String SUBMISSION_TOKEN_KEY = "COMPLAINT_SUBMIT_TOKEN";

    private final UserService userService;
    private final ComplaintService complaintService;
    private final DepartmentService departmentService;
    private final ReportService reportService;
    private final NotificationService notificationService;
    private final FeedbackService feedbackService;

    public UserController(UserService userService,
                          ComplaintService complaintService,
                          DepartmentService departmentService,
                          ReportService reportService,
                          NotificationService notificationService,
                          FeedbackService feedbackService) {
        this.userService = userService;
        this.complaintService = complaintService;
        this.departmentService = departmentService;
        this.reportService = reportService;
        this.notificationService = notificationService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User user = userService.getById(principal.getId());
        model.addAttribute("user", user);
        model.addAttribute("stats", reportService.getUserDashboardStats(user.getId()));
        model.addAttribute("recentComplaints", complaintService.findRecentUserComplaints(user.getId()));
        model.addAttribute("recentNotifications", notificationService.recent(user.getId()));
        model.addAttribute("activeNav", "dashboard");
        return "user/dashboard";
    }

    @GetMapping("/complaints/new")
    public String newComplaintForm(@AuthenticationPrincipal CustomUserDetails principal,
                                   HttpSession session, Model model) {
        String token = UUID.randomUUID().toString();
        session.setAttribute(SUBMISSION_TOKEN_KEY, token);
        ComplaintRequest req = new ComplaintRequest();
        req.setSubmissionToken(token);

        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("complaintRequest", req);
        populateFormLookups(model);
        model.addAttribute("activeNav", "submit");
        return "user/complaint-form";
    }

    @PostMapping("/complaints")
    public String submitComplaint(@Valid @ModelAttribute("complaintRequest") ComplaintRequest request,
                                  BindingResult result,
                                  @RequestParam(value = "images", required = false) List<MultipartFile> images,
                                  @AuthenticationPrincipal CustomUserDetails principal,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirect) {
        User user = userService.getById(principal.getId());
        String expectedToken = (String) session.getAttribute(SUBMISSION_TOKEN_KEY);
        if (expectedToken != null && request.getSubmissionToken() != null
                && !expectedToken.equals(request.getSubmissionToken())) {
            redirect.addFlashAttribute("error", "Duplicate or expired form submission detected. Please check your complaints list.");
            return "redirect:/user/complaints";
        }
        if (result.hasErrors()) {
            model.addAttribute("user", user);
            populateFormLookups(model);
            model.addAttribute("activeNav", "submit");
            return "user/complaint-form";
        }
        try {
            Complaint saved = complaintService.submitComplaint(request, images, user);
            session.removeAttribute(SUBMISSION_TOKEN_KEY);
            redirect.addFlashAttribute("success", "Complaint submitted successfully. Reference Number: " + saved.getComplaintNumber());
            return "redirect:/user/complaints/" + saved.getId();
        } catch (InvalidOperationException | FileStorageException ex) {
            model.addAttribute("user", user);
            model.addAttribute("error", ex.getMessage());
            populateFormLookups(model);
            model.addAttribute("activeNav", "submit");
            return "user/complaint-form";
        }
    }

    @GetMapping("/complaints")
    public String myComplaints(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) ComplaintStatus status,
                               @RequestParam(defaultValue = "0") int page,
                               @AuthenticationPrincipal CustomUserDetails principal,
                               Model model) {
        User user = userService.getById(principal.getId());
        var complaintsPage = complaintService.findUserComplaints(
            user.getId(), keyword, status, PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "createdAt")));
        model.addAttribute("user", user);
        model.addAttribute("complaintsPage", complaintsPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("activeNav", status == ComplaintStatus.RESOLVED ? "resolved" : "complaints");
        return "user/complaints-list";
    }

    @GetMapping("/complaints/{id}")
    public String complaintDetail(@PathVariable Long id,
                                  @AuthenticationPrincipal CustomUserDetails principal,
                                  Model model) {
        User user = userService.getById(principal.getId());
        Complaint complaint = complaintService.getAuthorizedComplaint(id, user);
        model.addAttribute("user", user);
        model.addAttribute("complaint", complaint);
        model.addAttribute("attachments", complaintService.getAttachments(id));
        model.addAttribute("historyList", complaintService.getHistory(id));
        model.addAttribute("comments", complaintService.getVisibleComments(id, user));
        model.addAttribute("feedbackOpt", feedbackService.findByComplaintId(id).orElse(null));
        model.addAttribute("feedbackRequest", new FeedbackRequest());
        model.addAttribute("activeNav", "complaints");
        return "user/complaint-detail";
    }

    @GetMapping("/track")
    public String trackPage(@RequestParam(required = false) String complaintNumber,
                            @AuthenticationPrincipal CustomUserDetails principal,
                            Model model) {
        User user = userService.getById(principal.getId());
        model.addAttribute("user", user);
        model.addAttribute("activeNav", "track");
        if (complaintNumber != null && !complaintNumber.isBlank()) {
            try {
                Complaint c = complaintService.trackByNumberForUser(complaintNumber, user);
                return "redirect:/user/complaints/" + c.getId();
            } catch (ResourceNotFoundException | InvalidOperationException ex) {
                model.addAttribute("error", ex.getMessage());
                model.addAttribute("complaintNumber", complaintNumber);
            }
        }
        return "user/track";
    }

    @PostMapping("/complaints/{id}/confirm")
    public String confirmResolution(@PathVariable Long id,
                                    @AuthenticationPrincipal CustomUserDetails principal,
                                    RedirectAttributes redirect) {
        try {
            complaintService.confirmResolutionAndClose(id, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Resolution confirmed and complaint closed.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/user/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/reopen")
    public String reopenComplaint(@PathVariable Long id,
                                  @RequestParam String reason,
                                  @AuthenticationPrincipal CustomUserDetails principal,
                                  RedirectAttributes redirect) {
        try {
            complaintService.reopenComplaint(id, userService.getById(principal.getId()), reason);
            redirect.addFlashAttribute("success", "Complaint reopened. An administrator has been notified.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/user/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @RequestParam String commentText,
                             @AuthenticationPrincipal CustomUserDetails principal,
                             RedirectAttributes redirect) {
        try {
            complaintService.addComment(id, userService.getById(principal.getId()), commentText, false);
            redirect.addFlashAttribute("success", "Comment added.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/user/complaints/" + id;
    }

    private void populateFormLookups(Model model) {
        model.addAttribute("categories", departmentService.findAllActiveCategories());
        model.addAttribute("departments", departmentService.findAllActive());
        model.addAttribute("priorities", Priority.values());
    }
}
