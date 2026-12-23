package com.college.complaintmanagement.service;

import com.college.complaintmanagement.dto.FeedbackRequest;
import com.college.complaintmanagement.entity.Feedback;
import com.college.complaintmanagement.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FeedbackService {
    Feedback submitFeedback(Long complaintId, FeedbackRequest request, User user);
    Optional<Feedback> findByComplaintId(Long complaintId);
    Page<Feedback> findAll(Pageable pageable);
    List<Feedback> findLowRated(int maxRating);
    double getAverageRating();
    List<Object[]> getDepartmentRatings();
}
