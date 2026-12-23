package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.enums.ComplaintStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {

    @Override
    @EntityGraph(attributePaths = {"category", "department", "user", "assignedEmployee"})
    Page<Complaint> findAll(Specification<Complaint> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "department", "user", "assignedEmployee"})
    Optional<Complaint> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"category", "department", "user", "assignedEmployee"})
    Optional<Complaint> findByComplaintNumberIgnoreCase(String complaintNumber);

    @EntityGraph(attributePaths = {"category", "department", "user", "assignedEmployee"})
    Page<Complaint> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "department", "user", "assignedEmployee"})
    List<Complaint> findTop5ByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"category", "department", "user", "assignedEmployee"})
    Page<Complaint> findByAssignedEmployeeIdOrderByUpdatedAtDesc(Long employeeId, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "department", "user", "assignedEmployee"})
    List<Complaint> findTop5ByAssignedEmployeeIdOrderByUpdatedAtDesc(Long employeeId);

    long countByUserId(Long userId);
    long countByUserIdAndStatus(Long userId, ComplaintStatus status);
    long countByAssignedEmployeeId(Long employeeId);
    long countByAssignedEmployeeIdAndStatus(Long employeeId, ComplaintStatus status);
    long countByAssignedEmployeeIdAndOverdueTrueAndStatusNotIn(Long employeeId, List<ComplaintStatus> excluded);
    long countByStatus(ComplaintStatus status);
    long countByDepartmentId(Long departmentId);
    long countByCategoryId(Long categoryId);
    long countByOverdueTrueAndStatusNotIn(List<ComplaintStatus> excluded);
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT c FROM Complaint c WHERE c.expectedResolutionDate IS NOT NULL " +
           "AND c.expectedResolutionDate < :now AND c.overdue = false " +
           "AND c.status NOT IN :terminalStatuses")
    List<Complaint> findNewlyOverdue(@Param("now") LocalDateTime now,
                                     @Param("terminalStatuses") List<ComplaintStatus> terminalStatuses);

    @Query("SELECT c FROM Complaint c WHERE c.expectedResolutionDate IS NOT NULL " +
           "AND c.expectedResolutionDate BETWEEN :start AND :end " +
           "AND c.status NOT IN :terminalStatuses")
    List<Complaint> findDueSoon(@Param("start") LocalDateTime start,
                                @Param("end") LocalDateTime end,
                                @Param("terminalStatuses") List<ComplaintStatus> terminalStatuses);

    @Query("SELECT c.department.name, COUNT(c) FROM Complaint c GROUP BY c.department.name ORDER BY COUNT(c) DESC")
    List<Object[]> countGroupByDepartment();

    @Query("SELECT c.category.name, COUNT(c) FROM Complaint c GROUP BY c.category.name ORDER BY COUNT(c) DESC")
    List<Object[]> countGroupByCategory();

    @Query("SELECT c.status, COUNT(c) FROM Complaint c GROUP BY c.status")
    List<Object[]> countGroupByStatus();

    @Query("SELECT c.priority, COUNT(c) FROM Complaint c GROUP BY c.priority")
    List<Object[]> countGroupByPriority();

    @Query("SELECT c FROM Complaint c WHERE c.resolvedAt IS NOT NULL")
    List<Complaint> findAllResolvedWithTimestamps();

    @Query("SELECT c FROM Complaint c WHERE c.assignedEmployee.id = :empId AND c.resolvedAt IS NOT NULL")
    List<Complaint> findResolvedByEmployee(@Param("empId") Long empId);
}
