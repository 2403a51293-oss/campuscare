package com.college.complaintmanagement.service;

import com.college.complaintmanagement.dto.EmployeeCreateRequest;
import com.college.complaintmanagement.entity.User;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {
    User createEmployee(EmployeeCreateRequest request, User admin);
    User updateEmployee(Long id, EmployeeCreateRequest request, User admin);
    Page<User> searchEmployees(Long departmentId, String keyword, Pageable pageable);
    List<User> findActiveEmployeesByDepartment(Long departmentId);
    Map<Long, Long> activeWorkloadByEmployeeIds(List<User> employees);
    double averageResolutionHours(Long employeeId);
    double averageRating(Long employeeId);
    Map<String, Object> getPerformanceMetrics(Long employeeId);
}
