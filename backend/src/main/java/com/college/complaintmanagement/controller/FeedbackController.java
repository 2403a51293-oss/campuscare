package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.dto.FeedbackRequest;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.FeedbackService;
import com.college.complaintmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final UserService userService;

    public FeedbackController(FeedbackService feedbackService, UserService userService) {
        this.feedbackService = feedbackService;
        this.userService = userService;
    }

    @PostMapping("/user/complaints/{id}/feedback")
    public String submitFeedback(@PathVariable Long id,
                                 @Valid @ModelAttribute("feedbackRequest") FeedbackRequest request,
                                 BindingResult result,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Please select a rating between 1 and 5 stars.");
            return "redirect:/user/complaints/" + id;
        }
        try {
            User user = userService.getById(principal.getId());
            feedbackService.submitFeedback(id, request, user);
            redirect.addFlashAttribute("success", "Thank you for your feedback!");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/user/complaints/" + id;
    }

    @GetMapping("/admin/feedback")
    public String adminFeedbackList(@RequestParam(defaultValue = "0") int page,
                                    @AuthenticationPrincipal CustomUserDetails principal,
                                    Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("feedbackPage", feedbackService.findAll(PageRequest.of(page, 15)));
        model.addAttribute("averageRating", feedbackService.getAverageRating());
        model.addAttribute("deptRatings", feedbackService.getDepartmentRatings());
        model.addAttribute("lowRated", feedbackService.findLowRated(2));
        model.addAttribute("activeNav", "feedback");
        return "admin/feedback";
    }
}
