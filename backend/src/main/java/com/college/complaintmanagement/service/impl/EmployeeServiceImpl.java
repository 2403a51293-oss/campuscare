package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.dto.EmployeeCreateRequest;
import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.entity.Department;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.AccountStatus;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.enums.Priority;
import com.college.complaintmanagement.enums.Role;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.exception.ResourceNotFoundException;
import com.college.complaintmanagement.repository.ComplaintRepository;
import com.college.complaintmanagement.repository.DepartmentRepository;
import com.college.complaintmanagement.repository.FeedbackRepository;
import com.college.complaintmanagement.repository.UserRepository;
import com.college.complaintmanagement.service.AuditService;
import com.college.complaintmanagement.service.EmployeeService;
import java.time.Duration;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ComplaintRepository complaintRepository;
    private final FeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public EmployeeServiceImpl(UserRepository userRepository,
                               DepartmentRepository departmentRepository,
                               ComplaintRepository complaintRepository,
                               FeedbackRepository feedbackRepository,
                               PasswordEncoder passwordEncoder,
                               AuditService auditService) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.complaintRepository = complaintRepository;
        this.feedbackRepository = feedbackRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public User createEmployee(EmployeeCreateRequest request, User admin) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String empId = request.getEmployeeId().trim().toUpperCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new InvalidOperationException("Email address is already registered.");
        }
        if (userRepository.existsByEmployeeIdIgnoreCase(empId)) {
            throw new InvalidOperationException("Employee ID is already registered.");
        }
        if (request.getPassword() == null || request.getPassword().length() < 8) {
            throw new InvalidOperationException("Initial password must be at least 8 characters.");
        }

        Department dept = departmentRepository.findById(request.getDepartmentId())
            .filter(Department::isActive)
            .orElseThrow(() -> new InvalidOperationException("Selected department is invalid or inactive."));

        User emp = new User(
            request.getFullName().trim(),
            email,
            request.getMobileNumber().trim(),
            passwordEncoder.encode(request.getPassword()),
            Role.EMPLOYEE
        );
        emp.setEmployeeId(empId);
        emp.setDepartment(dept);
        emp.setDesignation(request.getDesignation().trim());
        emp.setAccountStatus(AccountStatus.ACTIVE);

        User saved = userRepository.save(emp);
        auditService.log(admin, "EMPLOYEE_CREATED", "User", String.valueOf(saved.getId()),
            "Created employee " + empId + " in department " + dept.getName(), null);
        return saved;
    }

    @Override
    @Transactional
    public User updateEmployee(Long id, EmployeeCreateRequest request, User admin) {
        User emp = userRepository.findWithDepartmentsById(id)
            .filter(u -> u.getRole() == Role.EMPLOYEE)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));

        Department dept = departmentRepository.findById(request.getDepartmentId())
            .orElseThrow(() -> new InvalidOperationException("Selected department is invalid."));

        emp.setFullName(request.getFullName().trim());
        emp.setMobileNumber(request.getMobileNumber().trim());
        emp.setDepartment(dept);
        emp.setDesignation(request.getDesignation().trim());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (request.getPassword().length() < 8) {
                throw new InvalidOperationException("Password must be at least 8 characters.");
            }
            emp.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        User saved = userRepository.save(emp);
        auditService.log(admin, "EMPLOYEE_UPDATED", "User", String.valueOf(id),
            "Updated employee " + emp.getEmployeeId(), null);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> searchEmployees(Long departmentId, String keyword, Pageable pageable) {
        String clean = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return userRepository.searchByRole(Role.EMPLOYEE, departmentId, clean, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findActiveEmployeesByDepartment(Long departmentId) {
        return userRepository.findByRoleAndDepartmentIdAndAccountStatusOrderByFullNameAsc(
            Role.EMPLOYEE, departmentId, AccountStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Long> activeWorkloadByEmployeeIds(List<User> employees) {
        Map<Long, Long> workload = new HashMap<>();
        for (User emp : employees) {
            long activeCount = complaintRepository.countByAssignedEmployeeIdAndStatus(emp.getId(), ComplaintStatus.ASSIGNED)
                + complaintRepository.countByAssignedEmployeeIdAndStatus(emp.getId(), ComplaintStatus.IN_PROGRESS);
            workload.put(emp.getId(), activeCount);
        }
        return workload;
    }

    @Override
    @Transactional(readOnly = true)
    public double averageResolutionHours(Long employeeId) {
        List<Complaint> resolved = complaintRepository.findResolvedByEmployee(employeeId);
        if (resolved.isEmpty()) {
            return 0.0;
        }
        double totalHours = resolved.stream()
            .filter(c -> c.getResolvedAt() != null && c.getCreatedAt() != null)
            .mapToDouble(c -> Duration.between(c.getCreatedAt(), c.getResolvedAt()).toMinutes() / 60.0)
            .sum();
        return Math.round((totalHours / resolved.size()) * 10.0) / 10.0;
    }

    @Override
    @Transactional(readOnly = true)
    public double averageRating(Long employeeId) {
        Double avg = feedbackRepository.findAverageRatingByEmployee(employeeId);
        return avg == null ? 0.0 : Math.round(avg * 10.0) / 10.0;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPerformanceMetrics(Long employeeId) {
        List<Complaint> resolved = complaintRepository.findResolvedByEmployee(employeeId);
        long activeCount = complaintRepository.countByAssignedEmployeeIdAndStatus(employeeId, ComplaintStatus.ASSIGNED)
            + complaintRepository.countByAssignedEmployeeIdAndStatus(employeeId, ComplaintStatus.IN_PROGRESS);
        long feedbackCount = feedbackRepository.countByComplaintAssignedEmployeeId(employeeId);

        long withinSlaTotal = resolved.stream()
            .filter(c -> !c.isOverdue() && (c.getExpectedResolutionDate() == null
                || (c.getResolvedAt() != null && !c.getResolvedAt().isAfter(c.getExpectedResolutionDate()))))
            .count();
        double slaRate = resolved.isEmpty() ? 0.0 : Math.round((withinSlaTotal * 1000.0 / resolved.size())) / 10.0;

        String slaBadge;
        if (resolved.isEmpty()) {
            slaBadge = "Pending Cases";
        } else if (slaRate >= 85.0) {
            slaBadge = "Top Quartile SLA";
        } else if (slaRate >= 70.0) {
            slaBadge = "On Track SLA";
        } else {
            slaBadge = "Needs Attention";
        }

        List<Complaint> allResolved = complaintRepository.findAllResolvedWithTimestamps();
        double overallAvgHours = 0.0;
        if (!allResolved.isEmpty()) {
            double sum = allResolved.stream()
                .filter(c -> c.getResolvedAt() != null && c.getCreatedAt() != null)
                .mapToDouble(c -> Duration.between(c.getCreatedAt(), c.getResolvedAt()).toMinutes() / 60.0)
                .sum();
            overallAvgHours = Math.round((sum / allResolved.size()) * 10.0) / 10.0;
        }

        YearMonth currentYm = YearMonth.now();
        List<YearMonth> months = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            months.add(currentYm.minusMonths(i));
        }
        List<String> monthlyLabels = new ArrayList<>();
        List<Long> monthlyValues = new ArrayList<>();
        for (YearMonth ym : months) {
            monthlyLabels.add(ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            long count = resolved.stream()
                .filter(c -> c.getResolvedAt() != null && YearMonth.from(c.getResolvedAt()).equals(ym))
                .count();
            monthlyValues.add(count);
        }
        String dateRangeLabel = months.get(0).getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            + " \u2013 "
            + months.get(months.size() - 1).getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            + " " + months.get(months.size() - 1).getYear();

        List<Map<String, Object>> prioritySla = new ArrayList<>();
        Priority[] order = {Priority.URGENT, Priority.HIGH, Priority.MEDIUM, Priority.LOW};
        Map<Priority, String> barColors = Map.of(
            Priority.URGENT, "#DC2626",
            Priority.HIGH, "#D97706",
            Priority.MEDIUM, "#2455E6",
            Priority.LOW, "#16A34A"
        );
        Map<Priority, String> textColors = Map.of(
            Priority.URGENT, "#DC2626",
            Priority.HIGH, "#B45309",
            Priority.MEDIUM, "#2455E6",
            Priority.LOW, "#667085"
        );
        for (Priority p : order) {
            List<Complaint> ofPriority = resolved.stream().filter(c -> c.getPriority() == p).toList();
            long totalP = ofPriority.size();
            long withinP = ofPriority.stream()
                .filter(c -> !c.isOverdue() && (c.getExpectedResolutionDate() == null
                    || (c.getResolvedAt() != null && !c.getResolvedAt().isAfter(c.getExpectedResolutionDate()))))
                .count();
            int pct = totalP == 0 ? 0 : (int) Math.round((withinP * 100.0) / totalP);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("label", p.name().charAt(0) + p.name().substring(1).toLowerCase(Locale.ENGLISH));
            row.put("withinSla", withinP);
            row.put("total", totalP);
            row.put("percent", pct);
            row.put("barColor", barColors.get(p));
            row.put("textColor", textColors.get(p));
            prioritySla.add(row);
        }

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("activeCount", activeCount);
        metrics.put("resolvedCount", resolved.size());
        metrics.put("slaRate", slaRate);
        metrics.put("slaBadge", slaBadge);
        metrics.put("feedbackCount", feedbackCount);
        metrics.put("overallAvgHours", overallAvgHours);
        metrics.put("dateRangeLabel", dateRangeLabel);
        metrics.put("monthlyLabels", monthlyLabels);
        metrics.put("monthlyValues", monthlyValues);
        metrics.put("prioritySla", prioritySla);
        return metrics;
    }
}
