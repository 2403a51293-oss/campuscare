package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.dto.DepartmentRequest;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.DepartmentService;
import com.college.complaintmanagement.service.EmployeeService;
import com.college.complaintmanagement.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;
    private final UserService userService;

    public DepartmentController(DepartmentService departmentService,
                                EmployeeService employeeService,
                                UserService userService) {
        this.departmentService = departmentService;
        this.employeeService = employeeService;
        this.userService = userService;
    }

    @GetMapping("/departments")
    public String departments(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("academicDepartments", departmentService.findAllAcademicDepartments());
        model.addAttribute("departmentRequest", new DepartmentRequest());
        model.addAttribute("activeNav", "departments");
        return "admin/departments";
    }

    @PostMapping("/departments/create")
    public String createDepartment(@Valid @ModelAttribute("departmentRequest") DepartmentRequest request,
                                   BindingResult result,
                                   @AuthenticationPrincipal CustomUserDetails principal,
                                   RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Please enter valid department details.");
            return "redirect:/admin/departments";
        }
        try {
            departmentService.createDepartment(request, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Department created successfully.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/departments";
    }

    @PostMapping("/departments/{id}/update")
    public String updateDepartment(@PathVariable Long id,
                                   @Valid @ModelAttribute DepartmentRequest request,
                                   BindingResult result,
                                   @AuthenticationPrincipal CustomUserDetails principal,
                                   RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Invalid department details.");
            return "redirect:/admin/departments";
        }
        try {
            departmentService.updateDepartment(id, request, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Department updated.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/departments";
    }

    @PostMapping("/departments/{id}/toggle")
    public String toggleDepartment(@PathVariable Long id,
                                   @AuthenticationPrincipal CustomUserDetails principal,
                                   RedirectAttributes redirect) {
        try {
            departmentService.toggleDepartmentStatus(id, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Department status updated.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/departments";
    }

    @PostMapping("/academic-departments/create")
    public String createAcademicDepartment(@RequestParam String code,
                                           @RequestParam String name,
                                           @AuthenticationPrincipal CustomUserDetails principal,
                                           RedirectAttributes redirect) {
        try {
            departmentService.createAcademicDepartment(code, name, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Academic department added.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/departments";
    }

    @GetMapping("/categories")
    public String categories(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        model.addAttribute("categories", departmentService.findAllCategories());
        model.addAttribute("departments", departmentService.findAllActive());
        model.addAttribute("activeNav", "categories");
        return "admin/categories";
    }

    @PostMapping("/categories/create")
    public String createCategory(@RequestParam String name,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) Long defaultDepartmentId,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirect) {
        try {
            departmentService.createCategory(name, description, defaultDepartmentId, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Category created.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/update")
    public String updateCategory(@PathVariable Long id,
                                 @RequestParam String name,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) Long defaultDepartmentId,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirect) {
        try {
            departmentService.updateCategory(id, name, description, defaultDepartmentId, userService.getById(principal.getId()));
            redirect.addFlashAttribute("success", "Category updated.");
        } catch (InvalidOperationException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/toggle")
    public String toggleCategory(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirect) {
        departmentService.toggleCategoryStatus(id, userService.getById(principal.getId()));
        redirect.addFlashAttribute("success", "Category status updated.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/api/departments/{deptId}/employees")
    @ResponseBody
    public List<Map<String, Object>> employeesByDepartment(@PathVariable Long deptId) {
        List<User> list = employeeService.findActiveEmployeesByDepartment(deptId);
        Map<Long, Long> workloads = employeeService.activeWorkloadByEmployeeIds(list);
        return list.stream()
            .map(e -> Map.<String, Object>of(
                "id", e.getId(),
                "fullName", e.getFullName(),
                "designation", e.getDesignation() != null ? e.getDesignation() : "Staff",
                "workload", workloads.getOrDefault(e.getId(), 0L)
            )).toList();
    }
}
