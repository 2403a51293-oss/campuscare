package com.college.complaintmanagement.service;

import com.college.complaintmanagement.dto.DashboardSummary;
import java.util.List;
import java.util.Map;

public interface ReportService {
    DashboardSummary getAdminDashboardSummary();
    Map<String, Long> getUserDashboardStats(Long userId);
    Map<String, Long> getEmployeeDashboardStats(Long employeeId);
    Map<String, Long> getPublicLandingStats();
    List<Object[]> getDepartmentBreakdown();
    List<Object[]> getCategoryBreakdown();
    List<Object[]> getStatusBreakdown();
    List<Object[]> getPriorityBreakdown();
    List<Map<String, Object>> getMonthlyTrend(int months);
}
