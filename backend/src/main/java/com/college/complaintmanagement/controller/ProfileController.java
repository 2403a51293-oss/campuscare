package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.dto.PasswordChangeRequest;
import com.college.complaintmanagement.dto.ProfileUpdateRequest;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.exception.FileStorageException;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.FileStorageService;
import com.college.complaintmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final FileStorageService fileStorageService;

    public ProfileController(UserService userService, FileStorageService fileStorageService) {
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String viewProfile(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User user = userService.getById(principal.getId());
        ProfileUpdateRequest profileReq = new ProfileUpdateRequest();
        profileReq.setFullName(user.getFullName());
        profileReq.setMobileNumber(user.getMobileNumber());

        model.addAttribute("user", user);
        model.addAttribute("profileRequest", profileReq);
        model.addAttribute("passwordRequest", new PasswordChangeRequest());
        model.addAttribute("activeNav", "profile");
        return "profile/index";
    }

    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute("profileRequest") ProfileUpdateRequest request,
                                BindingResult result,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                Model model,
                                RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("user", userService.getById(principal.getId()));
            model.addAttribute("passwordRequest", new PasswordChangeRequest());
            model.addAttribute("activeNav", "profile");
            return "profile/index";
        }
        userService.updateProfile(principal.getId(), request);
        redirect.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/profile";
    }

    @PostMapping("/image")
    public String updateImage(@RequestParam("image") MultipartFile image,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              RedirectAttributes redirect) {
        try {
            userService.updateProfileImage(principal.getId(), image);
            redirect.addFlashAttribute("success", "Profile image updated.");
        } catch (FileStorageException | InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePassword(@Valid @ModelAttribute("passwordRequest") PasswordChangeRequest request,
                                 BindingResult result,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Please fill in all password fields (minimum 8 characters).");
            return "redirect:/profile";
        }
        try {
            userService.changePassword(principal.getId(), request);
            redirect.addFlashAttribute("success", "Password changed successfully.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @GetMapping("/avatar")
    @ResponseBody
    public ResponseEntity<Resource> viewAvatar(@AuthenticationPrincipal CustomUserDetails principal) {
        User user = userService.getById(principal.getId());
        if (user.getProfileImage() == null) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = fileStorageService.loadAsResource(user.getProfileImage(), "profiles");
        MediaType type = user.getProfileImage().endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(resource);
    }
}
