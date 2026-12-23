package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.AccountStatus;
import com.college.complaintmanagement.enums.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"academicDepartment", "department"})
    Optional<User> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"academicDepartment", "department"})
    Optional<User> findWithDepartmentsById(Long id);

    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCollegeIdIgnoreCase(String collegeId);
    boolean existsByEmployeeIdIgnoreCase(String employeeId);

    long countByRole(Role role);
    long countByRoleAndAccountStatus(Role role, AccountStatus status);
    long countByDepartmentId(Long departmentId);
    long countByDepartmentIdAndAccountStatus(Long departmentId, AccountStatus status);

    @EntityGraph(attributePaths = {"department"})
    List<User> findByRoleAndDepartmentIdAndAccountStatusOrderByFullNameAsc(Role role, Long departmentId, AccountStatus status);

    @EntityGraph(attributePaths = {"department"})
    List<User> findByRoleAndAccountStatusOrderByFullNameAsc(Role role, AccountStatus status);

    @EntityGraph(attributePaths = {"academicDepartment", "department"})
    @Query("SELECT u FROM User u WHERE u.role = :role " +
           "AND (:deptId IS NULL OR u.department.id = :deptId) " +
           "AND (:keyword IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(COALESCE(u.collegeId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(COALESCE(u.employeeId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<User> searchByRole(@Param("role") Role role,
                            @Param("deptId") Long deptId,
                            @Param("keyword") String keyword,
                            Pageable pageable);
}
