package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.ComplaintComment;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintCommentRepository extends JpaRepository<ComplaintComment, Long> {
    @EntityGraph(attributePaths = {"author"})
    List<ComplaintComment> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);

    @EntityGraph(attributePaths = {"author"})
    List<ComplaintComment> findByComplaintIdAndInternalNoteFalseOrderByCreatedAtAsc(Long complaintId);
}
