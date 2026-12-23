package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.ComplaintHistory;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintHistoryRepository extends JpaRepository<ComplaintHistory, Long> {
    @EntityGraph(attributePaths = {"performedBy"})
    List<ComplaintHistory> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);
}
