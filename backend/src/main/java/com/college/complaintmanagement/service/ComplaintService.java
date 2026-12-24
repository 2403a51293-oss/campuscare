package com.college.complaintmanagement.service;

import com.college.complaintmanagement.dto.AssignmentRequest;
import com.college.complaintmanagement.dto.ComplaintRequest;
import com.college.complaintmanagement.dto.ResolutionRequest;
import com.college.complaintmanagement.entity.*;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.enums.Priority;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ComplaintService {
    Complaint submitComplaint(ComplaintRequest request, List<MultipartFile> images, User user);
    Complaint getAuthorizedComplaint(Long id, User currentUser);
    Complaint trackByNumberForUser(String complaintNumber, User currentUser);
    Page<Complaint> findUserComplaints(Long userId, String keyword, ComplaintStatus status, Pageable pageable);
    List<Complaint> findRecentUserComplaints(Long userId);
    Page<Complaint> findEmployeeComplaints(Long employeeId, ComplaintStatus status, Boolean overdue, Pageable pageable);
    List<Complaint> findRecentEmployeeComplaints(Long employeeId);
    Page<Complaint> searchAllComplaints(String keyword, Long departmentId, Long employeeId, Long categoryId,
                                        Priority priority, ComplaintStatus status, LocalDateTime from,
                                        LocalDateTime to, Boolean overdue, Pageable pageable);
    List<Complaint> findAllForExport(String keyword, Long departmentId, Long employeeId, Long categoryId,
                                     Priority priority, ComplaintStatus status, LocalDateTime from, LocalDateTime to);
    void markUnderReview(Long complaintId, User admin, String remarks);
    void assignComplaint(Long complaintId, AssignmentRequest request, User admin);
    void rejectComplaint(Long complaintId, String reason, User admin);
    void closeComplaintByAdmin(Long complaintId, User admin, String remarks);
    void resolveComplaintByAdmin(Long complaintId, User admin, String resolutionRemarks);
    void acceptAndStartWork(Long complaintId, User employee, String remarks);
    void addProgressUpdate(Long complaintId, User employee, String progressNote);
    void resolveComplaint(Long complaintId, ResolutionRequest request, List<MultipartFile> proofImages, User employee);
    void requestReassignment(Long complaintId, User employee, String reason);
    void confirmResolutionAndClose(Long complaintId, User user);
    void reopenComplaint(Long complaintId, User user, String reason);
    void addComment(Long complaintId, User author, String text, boolean internalNote);
    List<ComplaintAttachment> getAttachments(Long complaintId);
    ComplaintAttachment getAuthorizedAttachment(Long complaintId, Long attachmentId, User currentUser);
    List<ComplaintHistory> getHistory(Long complaintId);
    List<ComplaintAssignment> getAssignments(Long complaintId);
    List<ComplaintComment> getVisibleComments(Long complaintId, User currentUser);
    int detectAndMarkOverdue();
    int sendDueSoonReminders();
}
