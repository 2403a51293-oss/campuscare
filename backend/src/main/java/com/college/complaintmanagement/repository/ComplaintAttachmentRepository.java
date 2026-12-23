package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.ComplaintAttachment;
import com.college.complaintmanagement.enums.AttachmentType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintAttachmentRepository extends JpaRepository<ComplaintAttachment, Long> {
    @EntityGraph(attributePaths = {"uploadedBy"})
    List<ComplaintAttachment> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);
    List<ComplaintAttachment> findByComplaintIdAndAttachmentTypeOrderByCreatedAtAsc(Long complaintId, AttachmentType type);
    Optional<ComplaintAttachment> findByIdAndComplaintId(Long id, Long complaintId);
}
