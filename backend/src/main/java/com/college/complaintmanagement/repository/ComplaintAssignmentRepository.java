package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.ComplaintAssignment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintAssignmentRepository extends JpaRepository<ComplaintAssignment, Long> {
    @EntityGraph(attributePaths = {"department", "employee", "assignedBy"})
    List<ComplaintAssignment> findByComplaintIdOrderByAssignedAtDesc(Long complaintId);

    Optional<ComplaintAssignment> findFirstByComplaintIdAndActiveTrueOrderByAssignedAtDesc(Long complaintId);
}
