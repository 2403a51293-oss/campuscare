package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.dto.DepartmentRequest;
import com.college.complaintmanagement.entity.AcademicDepartment;
import com.college.complaintmanagement.entity.ComplaintCategory;
import com.college.complaintmanagement.entity.Department;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.exception.ResourceNotFoundException;
import com.college.complaintmanagement.repository.AcademicDepartmentRepository;
import com.college.complaintmanagement.repository.ComplaintCategoryRepository;
import com.college.complaintmanagement.repository.ComplaintRepository;
import com.college.complaintmanagement.repository.DepartmentRepository;
import com.college.complaintmanagement.repository.UserRepository;
import com.college.complaintmanagement.service.AuditService;
import com.college.complaintmanagement.service.DepartmentService;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final AcademicDepartmentRepository academicDepartmentRepository;
    private final ComplaintCategoryRepository categoryRepository;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository,
                                 AcademicDepartmentRepository academicDepartmentRepository,
                                 ComplaintCategoryRepository categoryRepository,
                                 ComplaintRepository complaintRepository,
                                 UserRepository userRepository,
                                 AuditService auditService) {
        this.departmentRepository = departmentRepository;
        this.academicDepartmentRepository = academicDepartmentRepository;
        this.categoryRepository = categoryRepository;
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Department> findAllActive() {
        return departmentRepository.findByActiveTrueOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Department getById(Long id) {
        return departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
    }

    @Override
    @Transactional
    public Department createDepartment(DepartmentRequest request, User admin) {
        String code = request.getCode().trim().toUpperCase(Locale.ROOT);
        String name = request.getName().trim();
        if (departmentRepository.existsByCodeIgnoreCase(code)) {
            throw new InvalidOperationException("Department code already exists.");
        }
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new InvalidOperationException("Department name already exists.");
        }
        Department dept = new Department(code, name,
            request.getDescription() != null ? request.getDescription().trim() : null,
            request.getDefaultSlaHours());
        Department saved = departmentRepository.save(dept);
        auditService.log(admin, "DEPARTMENT_CREATED", "Department", String.valueOf(saved.getId()),
            "Created department " + name, null);
        return saved;
    }

    @Override
    @Transactional
    public Department updateDepartment(Long id, DepartmentRequest request, User admin) {
        Department dept = getById(id);
        dept.setCode(request.getCode().trim().toUpperCase(Locale.ROOT));
        dept.setName(request.getName().trim());
        dept.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        dept.setDefaultSlaHours(request.getDefaultSlaHours());
        Department saved = departmentRepository.save(dept);
        auditService.log(admin, "DEPARTMENT_UPDATED", "Department", String.valueOf(id),
            "Updated department " + dept.getName(), null);
        return saved;
    }

    @Override
    @Transactional
    public void toggleDepartmentStatus(Long id, User admin) {
        Department dept = getById(id);
        if (dept.isActive() && userRepository.countByDepartmentIdAndAccountStatus(id, com.college.complaintmanagement.enums.AccountStatus.ACTIVE) > 0) {
            throw new InvalidOperationException("Reassign or deactivate active employees in this department before deactivating it.");
        }
        dept.setActive(!dept.isActive());
        departmentRepository.save(dept);
        auditService.log(admin, "DEPARTMENT_STATUS_TOGGLED", "Department", String.valueOf(id),
            "Set department active=" + dept.isActive(), null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AcademicDepartment> findAllActiveAcademicDepartments() {
        return academicDepartmentRepository.findByActiveTrueOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AcademicDepartment> findAllAcademicDepartments() {
        return academicDepartmentRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional
    public AcademicDepartment createAcademicDepartment(String code, String name, User admin) {
        String cleanCode = code.trim().toUpperCase(Locale.ROOT);
        String cleanName = name.trim();
        if (academicDepartmentRepository.existsByCodeIgnoreCase(cleanCode)
                || academicDepartmentRepository.existsByNameIgnoreCase(cleanName)) {
            throw new InvalidOperationException("Academic department already exists.");
        }
        AcademicDepartment saved = academicDepartmentRepository.save(new AcademicDepartment(cleanCode, cleanName));
        auditService.log(admin, "ACADEMIC_DEPT_CREATED", "AcademicDepartment", String.valueOf(saved.getId()),
            "Created academic department " + cleanName, null);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintCategory> findAllActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintCategory> findAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintCategory getCategoryById(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Complaint category not found."));
    }

    @Override
    @Transactional
    public ComplaintCategory createCategory(String name, String description, Long defaultDeptId, User admin) {
        String cleanName = name.trim();
        if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new InvalidOperationException("Category already exists.");
        }
        Department defaultDept = defaultDeptId != null ? getById(defaultDeptId) : null;
        ComplaintCategory saved = categoryRepository.save(
            new ComplaintCategory(cleanName, description != null ? description.trim() : null, defaultDept));
        auditService.log(admin, "CATEGORY_CREATED", "ComplaintCategory", String.valueOf(saved.getId()),
            "Created category " + cleanName, null);
        return saved;
    }

    @Override
    @Transactional
    public ComplaintCategory updateCategory(Long id, String name, String description, Long defaultDeptId, User admin) {
        ComplaintCategory cat = getCategoryById(id);
        cat.setName(name.trim());
        cat.setDescription(description != null ? description.trim() : null);
        cat.setDefaultDepartment(defaultDeptId != null ? getById(defaultDeptId) : null);
        ComplaintCategory saved = categoryRepository.save(cat);
        auditService.log(admin, "CATEGORY_UPDATED", "ComplaintCategory", String.valueOf(id),
            "Updated category " + saved.getName(), null);
        return saved;
    }

    @Override
    @Transactional
    public void toggleCategoryStatus(Long id, User admin) {
        ComplaintCategory category = getCategoryById(id);
        category.setActive(!category.isActive());
        categoryRepository.save(category);
        auditService.log(admin, "CATEGORY_STATUS_TOGGLED", "ComplaintCategory", String.valueOf(id),
            "Set category active=" + category.isActive(), null);
    }
}
