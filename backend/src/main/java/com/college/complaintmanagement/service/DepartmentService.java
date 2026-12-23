package com.college.complaintmanagement.service;

import com.college.complaintmanagement.dto.DepartmentRequest;
import com.college.complaintmanagement.entity.AcademicDepartment;
import com.college.complaintmanagement.entity.ComplaintCategory;
import com.college.complaintmanagement.entity.Department;
import com.college.complaintmanagement.entity.User;
import java.util.List;

public interface DepartmentService {
    List<Department> findAllActive();
    List<Department> findAll();
    Department getById(Long id);
    Department createDepartment(DepartmentRequest request, User admin);
    Department updateDepartment(Long id, DepartmentRequest request, User admin);
    void toggleDepartmentStatus(Long id, User admin);
    List<AcademicDepartment> findAllActiveAcademicDepartments();
    List<AcademicDepartment> findAllAcademicDepartments();
    AcademicDepartment createAcademicDepartment(String code, String name, User admin);
    List<ComplaintCategory> findAllActiveCategories();
    List<ComplaintCategory> findAllCategories();
    ComplaintCategory getCategoryById(Long id);
    ComplaintCategory createCategory(String name, String description, Long defaultDeptId, User admin);
    ComplaintCategory updateCategory(Long id, String name, String description, Long defaultDeptId, User admin);
    void toggleCategoryStatus(Long id, User admin);
}
