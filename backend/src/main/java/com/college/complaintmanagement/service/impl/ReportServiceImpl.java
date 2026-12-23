package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.dto.DashboardSummary;
import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.enums.Role;
import com.college.complaintmanagement.repository.ComplaintRepository;
import com.college.complaintmanagement.repository.DepartmentRepository;
import com.college.complaintmanagement.repository.FeedbackRepository;
import com.college.complaintmanagement.repository.UserRepository;
import com.college.complaintmanagement.service.ReportService;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl implements ReportService {

    private static final List<ComplaintStatus> TERMINAL_OR_COMPLETED = List.of(
        ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED, ComplaintStatus.REJECTED
    );

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final FeedbackRepository feedbackRepository;

    public ReportServiceImpl(ComplaintRepository complaintRepository,
                             UserRepository userRepository,
                             DepartmentRepository departmentRepository,
                             FeedbackRepository feedbackRepository) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummary getAdminDashboardSummary() {
        DashboardSummary s = new DashboardSummary();
        s.setTotalUsers(userRepository.countByRole(Role.USER));
        s.setTotalEmployees(userRepository.countByRole(Role.EMPLOYEE));
        s.setTotalDepartments(departmentRepository.count());

        long total = complaintRepository.count();
        s.setTotalComplaints(total);

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        s.setTodaysComplaints(complaintRepository.countByCreatedAtBetween(startOfDay, LocalDateTime.now()));
        s.setSubmittedComplaints(complaintRepository.countByStatus(ComplaintStatus.SUBMITTED));
        s.setUnderReviewComplaints(complaintRepository.countByStatus(ComplaintStatus.UNDER_REVIEW));
        s.setAssignedComplaints(complaintRepository.countByStatus(ComplaintStatus.ASSIGNED));
        s.setInProgressComplaints(complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS));
        long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED);
        long closed = complaintRepository.countByStatus(ComplaintStatus.CLOSED);
        s.setResolvedComplaints(resolved);
        s.setClosedComplaints(closed);
        s.setRejectedComplaints(complaintRepository.countByStatus(ComplaintStatus.REJECTED));
        s.setReopenedComplaints(complaintRepository.countByStatus(ComplaintStatus.REOPENED));
        s.setOverdueComplaints(complaintRepository.countByOverdueTrueAndStatusNotIn(TERMINAL_OR_COMPLETED));

        long completedTotal = resolved + closed;
        s.setResolutionPercentage(total == 0 ? 0.0 : Math.round((completedTotal * 1000.0) / total) / 10.0);

        List<Complaint> resolvedList = complaintRepository.findAllResolvedWithTimestamps();
        if (!resolvedList.isEmpty()) {
            double totalHours = resolvedList.stream()
                .filter(c -> c.getResolvedAt() != null && c.getCreatedAt() != null)
                .mapToDouble(c -> Duration.between(c.getCreatedAt(), c.getResolvedAt()).toMinutes() / 60.0)
                .sum();
            s.setAverageResolutionHours(Math.round((totalHours / resolvedList.size()) * 10.0) / 10.0);
        }

        Double avgRating = feedbackRepository.findAverageRating();
        s.setAverageFeedbackRating(avgRating == null ? 0.0 : Math.round(avgRating * 10.0) / 10.0);
        return s;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getUserDashboardStats(Long userId) {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("total", complaintRepository.countByUserId(userId));
        map.put("submitted", complaintRepository.countByUserIdAndStatus(userId, ComplaintStatus.SUBMITTED));
        map.put("assigned", complaintRepository.countByUserIdAndStatus(userId, ComplaintStatus.ASSIGNED));
        map.put("inProgress", complaintRepository.countByUserIdAndStatus(userId, ComplaintStatus.IN_PROGRESS));
        map.put("resolved", complaintRepository.countByUserIdAndStatus(userId, ComplaintStatus.RESOLVED));
        map.put("rejected", complaintRepository.countByUserIdAndStatus(userId, ComplaintStatus.REJECTED));
        map.put("closed", complaintRepository.countByUserIdAndStatus(userId, ComplaintStatus.CLOSED));
        return map;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getEmployeeDashboardStats(Long employeeId) {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("total", complaintRepository.countByAssignedEmployeeId(employeeId));
        map.put("assigned", complaintRepository.countByAssignedEmployeeIdAndStatus(employeeId, ComplaintStatus.ASSIGNED));
        map.put("inProgress", complaintRepository.countByAssignedEmployeeIdAndStatus(employeeId, ComplaintStatus.IN_PROGRESS));
        map.put("resolved", complaintRepository.countByAssignedEmployeeIdAndStatus(employeeId, ComplaintStatus.RESOLVED)
            + complaintRepository.countByAssignedEmployeeIdAndStatus(employeeId, ComplaintStatus.CLOSED));
        map.put("overdue", complaintRepository.countByAssignedEmployeeIdAndOverdueTrueAndStatusNotIn(
            employeeId, TERMINAL_OR_COMPLETED));
        return map;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getPublicLandingStats() {
        long total = complaintRepository.count();
        long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED)
            + complaintRepository.countByStatus(ComplaintStatus.CLOSED);
        long departments = departmentRepository.count();
        long resolutionRate = total == 0 ? 0 : Math.round((resolved * 100.0) / total);
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("totalComplaints", total);
        stats.put("resolvedComplaints", resolved);
        stats.put("departments", departments);
        stats.put("resolutionRate", resolutionRate);
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getDepartmentBreakdown() {
        return complaintRepository.countGroupByDepartment();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getCategoryBreakdown() {
        return complaintRepository.countGroupByCategory();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getStatusBreakdown() {
        return complaintRepository.countGroupByStatus();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getPriorityBreakdown() {
        return complaintRepository.countGroupByPriority();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMonthlyTrend(int months) {
        List<Map<String, Object>> trend = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");
        YearMonth current = YearMonth.now();
        for (int i = months - 1; i >= 0; i--) {
            YearMonth ym = current.minusMonths(i);
            LocalDateTime start = ym.atDay(1).atStartOfDay();
            LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);
            long count = complaintRepository.countByCreatedAtBetween(start, end);
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("label", ym.format(fmt));
            point.put("count", count);
            trend.add(point);
        }
        return trend;
    }
}
