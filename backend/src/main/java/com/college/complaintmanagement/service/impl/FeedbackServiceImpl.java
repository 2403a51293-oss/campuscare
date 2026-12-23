package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.dto.FeedbackRequest;
import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.entity.Feedback;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.enums.NotificationType;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.exception.ResourceNotFoundException;
import com.college.complaintmanagement.exception.UnauthorizedAccessException;
import com.college.complaintmanagement.repository.ComplaintRepository;
import com.college.complaintmanagement.repository.FeedbackRepository;
import com.college.complaintmanagement.service.AuditService;
import com.college.complaintmanagement.service.FeedbackService;
import com.college.complaintmanagement.service.NotificationService;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public FeedbackServiceImpl(FeedbackRepository feedbackRepository,
                               ComplaintRepository complaintRepository,
                               NotificationService notificationService,
                               AuditService auditService) {
        this.feedbackRepository = feedbackRepository;
        this.complaintRepository = complaintRepository;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public Feedback submitFeedback(Long complaintId, FeedbackRequest request, User user) {
        Complaint complaint = complaintRepository.findWithDetailsById(complaintId)
            .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        if (!complaint.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("You can only submit feedback for your own complaints.");
        }
        if (complaint.getStatus() != ComplaintStatus.RESOLVED && complaint.getStatus() != ComplaintStatus.CLOSED) {
            throw new InvalidOperationException("Feedback can only be submitted after complaint resolution.");
        }
        if (feedbackRepository.existsByComplaintId(complaintId)) {
            throw new InvalidOperationException("Feedback has already been submitted for this complaint.");
        }

        Feedback feedback = new Feedback(
            complaint,
            user,
            request.getRating(),
            request.getComments() != null ? request.getComments().trim() : null,
            request.isSatisfied()
        );
        Feedback saved = feedbackRepository.save(feedback);

        notificationService.notifyAllAdmins(complaint, NotificationType.FEEDBACK_SUBMITTED,
            "Feedback Submitted",
            "User rated " + complaint.getComplaintNumber() + " (" + request.getRating() + "/5 stars).",
            "/admin/complaints/" + complaint.getId());
        if (complaint.getAssignedEmployee() != null) {
            notificationService.notify(complaint.getAssignedEmployee(), complaint, NotificationType.FEEDBACK_SUBMITTED,
                "Feedback Received",
                "You received " + request.getRating() + "/5 stars on " + complaint.getComplaintNumber() + ".",
                "/employee/complaints/" + complaint.getId());
        }
        auditService.log(user, "FEEDBACK_SUBMITTED", "Feedback", String.valueOf(saved.getId()),
            "Rating " + request.getRating() + "/5 for " + complaint.getComplaintNumber(), null);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Feedback> findByComplaintId(Long complaintId) {
        return feedbackRepository.findByComplaintId(complaintId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Feedback> findAll(Pageable pageable) {
        return feedbackRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Feedback> findLowRated(int maxRating) {
        return feedbackRepository.findByRatingLessThanEqualOrderByCreatedAtDesc(maxRating);
    }

    @Override
    @Transactional(readOnly = true)
    public double getAverageRating() {
        Double avg = feedbackRepository.findAverageRating();
        return avg == null ? 0.0 : Math.round(avg * 10.0) / 10.0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getDepartmentRatings() {
        return feedbackRepository.findAverageRatingByDepartment();
    }
}
