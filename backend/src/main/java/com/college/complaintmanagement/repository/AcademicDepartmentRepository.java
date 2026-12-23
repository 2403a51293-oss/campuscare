package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.AcademicDepartment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicDepartmentRepository extends JpaRepository<AcademicDepartment, Long> {
    List<AcademicDepartment> findByActiveTrueOrderByNameAsc();
    List<AcademicDepartment> findAllByOrderByNameAsc();
    Optional<AcademicDepartment> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByNameIgnoreCase(String name);
}
