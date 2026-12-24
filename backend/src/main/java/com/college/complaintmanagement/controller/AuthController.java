package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.dto.RegistrationRequest;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.service.DepartmentService;
import com.college.complaintmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final DepartmentService departmentService;

    public AuthController(UserService userService, DepartmentService departmentService) {
        this.userService = userService;
        this.departmentService = departmentService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/admin-login")
    public String adminLogin() {
        return "auth/admin-login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registrationRequest", new RegistrationRequest());
        model.addAttribute("academicDepartments", departmentService.findAllActiveAcademicDepartments());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationRequest") RegistrationRequest request,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("academicDepartments", departmentService.findAllActiveAcademicDepartments());
            return "auth/register";
        }
        try {
            userService.registerPublicUser(request);
            redirect.addFlashAttribute("success", "Registration successful. You may now sign in with your email and password.");
            return "redirect:/login";
        } catch (InvalidOperationException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("academicDepartments", departmentService.findAllActiveAcademicDepartments());
            return "auth/register";
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String resetPassword(@RequestParam String email,
                                @RequestParam String resetCode,
                                @RequestParam String newPassword,
                                @RequestParam String confirmPassword,
                                RedirectAttributes redirect) {
        try {
            userService.resetPasswordWithToken(email, resetCode, newPassword, confirmPassword);
            redirect.addFlashAttribute("success", "Your password has been reset. Please sign in.");
            return "redirect:/login";
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/forgot-password";
        }
    }
}
