package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.dto.AssignmentRequest;
import com.college.complaintmanagement.dto.ComplaintRequest;
import com.college.complaintmanagement.dto.ResolutionRequest;
import com.college.complaintmanagement.entity.*;
import com.college.complaintmanagement.enums.*;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.exception.ResourceNotFoundException;
import com.college.complaintmanagement.exception.UnauthorizedAccessException;
import com.college.complaintmanagement.repository.*;
import com.college.complaintmanagement.service.AuditService;
import com.college.complaintmanagement.service.ComplaintService;
import com.college.complaintmanagement.service.FileStorageService;
import com.college.complaintmanagement.service.NotificationService;
import com.college.complaintmanagement.util.ComplaintNumberGenerator;
import com.college.complaintmanagement.util.FileValidationUtil;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ComplaintServiceImpl implements ComplaintService {

    private static final List<ComplaintStatus> NON_OVERDUE_TERMINAL = List.of(
        ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED, ComplaintStatus.REJECTED
    );

    private final ComplaintRepository complaintRepository;
    private final ComplaintCategoryRepository categoryRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final ComplaintAttachmentRepository attachmentRepository;
    private final ComplaintAssignmentRepository assignmentRepository;
    private final ComplaintHistoryRepository historyRepository;
    private final ComplaintCommentRepository commentRepository;
    private final ComplaintNumberGenerator numberGenerator;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public ComplaintServiceImpl(ComplaintRepository complaintRepository,
                                ComplaintCategoryRepository categoryRepository,
                                DepartmentRepository departmentRepository,
                                UserRepository userRepository,
                                ComplaintAttachmentRepository attachmentRepository,
                                ComplaintAssignmentRepository assignmentRepository,
                                ComplaintHistoryRepository historyRepository,
                                ComplaintCommentRepository commentRepository,
                                ComplaintNumberGenerator numberGenerator,
                                FileStorageService fileStorageService,
                                NotificationService notificationService,
                                AuditService auditService) {
        this.complaintRepository = complaintRepository;
        this.categoryRepository = categoryRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.attachmentRepository = attachmentRepository;
        this.assignmentRepository = assignmentRepository;
        this.historyRepository = historyRepository;
        this.commentRepository = commentRepository;
        this.numberGenerator = numberGenerator;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public Complaint submitComplaint(ComplaintRequest request, List<MultipartFile> images, User user) {
        ComplaintCategory category = categoryRepository.findById(request.getCategoryId())
            .filter(ComplaintCategory::isActive)
            .orElseThrow(() -> new InvalidOperationException("Selected complaint category is invalid."));
        Department department = departmentRepository.findById(request.getDepartmentId())
            .filter(Department::isActive)
            .orElseThrow(() -> new InvalidOperationException("Selected department is invalid."));

        List<MultipartFile> validImages = filterNonEmptyFiles(images);
        if (validImages.size() > FileValidationUtil.MAX_IMAGES_PER_COMPLAINT) {
            throw new InvalidOperationException("Maximum 5 images are allowed per complaint.");
        }

        String number = numberGenerator.nextNumber();
        Complaint complaint = new Complaint(
            number,
            request.getTitle().trim(),
            category,
            department,
            user,
            request.getPriority(),
            request.getBuilding().trim(),
            request.getRoomNumber() != null ? request.getRoomNumber().trim() : null,
            request.getExactLocation().trim(),
            request.getDescription().trim()
        );
        int slaHours = Math.min(department.getDefaultSlaHours(), request.getPriority().getDefaultSlaHours());
        complaint.setExpectedResolutionDate(LocalDateTime.now().plusHours(slaHours));

        List<String> storedFiles = new ArrayList<>();
        try {
            Complaint saved = complaintRepository.save(complaint);
            for (MultipartFile img : validImages) {
                String storedName = fileStorageService.storeImage(img, "complaints");
                storedFiles.add(storedName);
                attachmentRepository.save(new ComplaintAttachment(
                    saved, user, AttachmentType.SUBMISSION,
                    img.getOriginalFilename(), storedName,
                    img.getContentType(), img.getSize()
                ));
            }
            historyRepository.save(new ComplaintHistory(
                saved, null, ComplaintStatus.SUBMITTED, user, "Complaint submitted by " + user.getFullName()
            ));

            notificationService.notify(user, saved, NotificationType.COMPLAINT_SUBMITTED,
                "Complaint Submitted",
                "Your complaint " + number + " has been submitted and is awaiting review.",
                "/user/complaints/" + saved.getId());
            notificationService.notifyAllAdmins(saved, NotificationType.COMPLAINT_SUBMITTED,
                "New Complaint Submitted",
                "Complaint " + number + " (" + category.getName() + ") was submitted by " + user.getFullName() + ".",
                "/admin/complaints/" + saved.getId());

            auditService.log(user, "COMPLAINT_SUBMITTED", "Complaint", String.valueOf(saved.getId()),
                "Submitted " + number, null);
            return saved;
        } catch (RuntimeException ex) {
            storedFiles.forEach(f -> fileStorageService.deleteQuietly(f, "complaints"));
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Complaint getAuthorizedComplaint(Long id, User currentUser) {
        Complaint complaint = complaintRepository.findWithDetailsById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        verifyAccess(complaint, currentUser);
        return complaint;
    }

    @Override
    @Transactional(readOnly = true)
    public Complaint trackByNumberForUser(String complaintNumber, User currentUser) {
        if (complaintNumber == null || complaintNumber.isBlank()) {
            throw new InvalidOperationException("Please enter a complaint reference number.");
        }
        Complaint complaint = complaintRepository.findByComplaintNumberIgnoreCase(complaintNumber.trim())
            .orElseThrow(() -> new ResourceNotFoundException("No complaint found with reference number: " + complaintNumber.trim()));
        verifyAccess(complaint, currentUser);
        return complaint;
    }

    private void verifyAccess(Complaint complaint, User currentUser) {
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        if (currentUser.getRole() == Role.USER && complaint.getUser().getId().equals(currentUser.getId())) {
            return;
        }
        if (currentUser.getRole() == Role.EMPLOYEE && complaint.getAssignedEmployee() != null
                && complaint.getAssignedEmployee().getId().equals(currentUser.getId())) {
            return;
        }
        throw new UnauthorizedAccessException("You are not authorized to access this complaint.");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Complaint> findUserComplaints(Long userId, String keyword, ComplaintStatus status, Pageable pageable) {
        Specification<Complaint> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("user").get("id"), userId));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("complaintNumber")), pattern),
                    cb.like(cb.lower(root.get("title")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return complaintRepository.findAll(spec, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Complaint> findRecentUserComplaints(Long userId) {
        return complaintRepository.findTop5ByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Complaint> findEmployeeComplaints(Long employeeId, ComplaintStatus status, Boolean overdue, Pageable pageable) {
        Specification<Complaint> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("assignedEmployee").get("id"), employeeId));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (Boolean.TRUE.equals(overdue)) {
                predicates.add(cb.isTrue(root.get("overdue")));
                predicates.add(cb.not(root.get("status").in(NON_OVERDUE_TERMINAL)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return complaintRepository.findAll(spec, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Complaint> findRecentEmployeeComplaints(Long employeeId) {
        return complaintRepository.findTop5ByAssignedEmployeeIdOrderByUpdatedAtDesc(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Complaint> searchAllComplaints(String keyword, Long departmentId, Long employeeId, Long categoryId,
                                               Priority priority, ComplaintStatus status, LocalDateTime from,
                                               LocalDateTime to, Boolean overdue, Pageable pageable) {
        Specification<Complaint> spec = buildAdminSpec(keyword, departmentId, employeeId, categoryId,
            priority, status, from, to, overdue);
        return complaintRepository.findAll(spec, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Complaint> findAllForExport(String keyword, Long departmentId, Long employeeId, Long categoryId,
                                            Priority priority, ComplaintStatus status, LocalDateTime from, LocalDateTime to) {
        Specification<Complaint> spec = buildAdminSpec(keyword, departmentId, employeeId, categoryId,
            priority, status, from, to, null);
        return complaintRepository.findAll(spec, PageRequest.of(0, 5000, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
    }

    private Specification<Complaint> buildAdminSpec(String keyword, Long departmentId, Long employeeId, Long categoryId,
                                                    Priority priority, ComplaintStatus status, LocalDateTime from,
                                                    LocalDateTime to, Boolean overdue) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("complaintNumber")), pattern),
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("user").get("fullName")), pattern),
                    cb.like(cb.lower(root.get("user").get("email")), pattern)
                ));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }
            if (employeeId != null) {
                predicates.add(cb.equal(root.get("assignedEmployee").get("id"), employeeId));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            }
            if (Boolean.TRUE.equals(overdue)) {
                predicates.add(cb.isTrue(root.get("overdue")));
                predicates.add(cb.not(root.get("status").in(NON_OVERDUE_TERMINAL)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    @Transactional
    public void markUnderReview(Long complaintId, User admin, String remarks) {
        Complaint complaint = getComplaintOrThrow(complaintId);
        transitionStatus(complaint, ComplaintStatus.UNDER_REVIEW, admin,
            remarks != null && !remarks.isBlank() ? remarks.trim() : "Marked under administrative review");
        notificationService.notify(complaint.getUser(), complaint, NotificationType.COMPLAINT_REVIEWED,
            "Complaint Under Review",
            "Complaint " + complaint.getComplaintNumber() + " is now under review.",
            "/user/complaints/" + complaint.getId());
    }

    @Override
    @Transactional
    public void assignComplaint(Long complaintId, AssignmentRequest request, User admin) {
        Complaint complaint = getComplaintOrThrow(complaintId);
        Department department = departmentRepository.findById(request.getDepartmentId())
            .filter(Department::isActive)
            .orElseThrow(() -> new InvalidOperationException("Selected department is invalid or inactive."));
        User employee = userRepository.findWithDepartmentsById(request.getEmployeeId())
            .orElseThrow(() -> new ResourceNotFoundException("Selected employee not found."));

        if (employee.getRole() != Role.EMPLOYEE || !employee.isActive()) {
            throw new InvalidOperationException("Cannot assign complaint to an inactive or non-employee account.");
        }
        if (employee.getDepartment() == null || !employee.getDepartment().getId().equals(department.getId())) {
            throw new InvalidOperationException("Selected employee does not belong to the chosen department.");
        }

        boolean isReassignment = complaint.getAssignedEmployee() != null;
        if (!complaint.getStatus().canTransitionTo(ComplaintStatus.ASSIGNED)) {
            throw new InvalidOperationException("Cannot assign complaint in status: " + complaint.getStatus().getDisplayName());
        }

        assignmentRepository.findFirstByComplaintIdAndActiveTrueOrderByAssignedAtDesc(complaintId)
            .ifPresent(prev -> {
                prev.setActive(false);
                assignmentRepository.save(prev);
            });

        complaint.setDepartment(department);
        complaint.setAssignedEmployee(employee);
        if (request.getPriority() != null) {
            complaint.setPriority(request.getPriority());
        }
        if (request.getExpectedResolutionDate() != null) {
            complaint.setExpectedResolutionDate(request.getExpectedResolutionDate());
        } else if (complaint.getExpectedResolutionDate() == null) {
            complaint.setExpectedResolutionDate(LocalDateTime.now().plusHours(department.getDefaultSlaHours()));
        }

        String remarkText = request.getRemarks() != null && !request.getRemarks().isBlank()
            ? request.getRemarks().trim()
            : (isReassignment ? "Reassigned to " : "Assigned to ") + employee.getFullName() + " (" + department.getName() + ")";

        assignmentRepository.save(new ComplaintAssignment(complaint, department, employee, admin, remarkText));
        transitionStatus(complaint, ComplaintStatus.ASSIGNED, admin, remarkText);

        NotificationType notifType = isReassignment ? NotificationType.COMPLAINT_REASSIGNED : NotificationType.COMPLAINT_ASSIGNED;
        notificationService.notify(employee, complaint, notifType,
            isReassignment ? "Complaint Reassigned" : "New Complaint Assigned",
            "Complaint " + complaint.getComplaintNumber() + " has been assigned to you.",
            "/employee/complaints/" + complaint.getId());
        notificationService.notify(complaint.getUser(), complaint, notifType,
            "Complaint Assigned",
            "Complaint " + complaint.getComplaintNumber() + " has been assigned to " + department.getName() + ".",
            "/user/complaints/" + complaint.getId());

        auditService.log(admin, isReassignment ? "COMPLAINT_REASSIGNED" : "COMPLAINT_ASSIGNED",
            "Complaint", String.valueOf(complaint.getId()), remarkText, null);
    }

    @Override
    @Transactional
    public void rejectComplaint(Long complaintId, String reason, User admin) {
        if (reason == null || reason.trim().length() < 5) {
            throw new InvalidOperationException("A rejection reason of at least 5 characters is required.");
        }
        Complaint complaint = getComplaintOrThrow(complaintId);
        complaint.setRejectionReason(reason.trim());
        transitionStatus(complaint, ComplaintStatus.REJECTED, admin, "Rejected: " + reason.trim());

        notificationService.notify(complaint.getUser(), complaint, NotificationType.COMPLAINT_REJECTED,
            "Complaint Rejected",
            "Complaint " + complaint.getComplaintNumber() + " was rejected. Reason: " + reason.trim(),
            "/user/complaints/" + complaint.getId());
        auditService.log(admin, "COMPLAINT_REJECTED", "Complaint", String.valueOf(complaintId), reason.trim(), null);
    }

    @Override
    @Transactional
    public void resolveComplaintByAdmin(Long complaintId, User admin, String resolutionRemarks) {
        if (resolutionRemarks == null || resolutionRemarks.trim().length() < 10) {
            throw new InvalidOperationException("Resolution remarks must be at least 10 characters.");
        }
        Complaint complaint = getComplaintOrThrow(complaintId);
        if (!complaint.getStatus().canTransitionTo(ComplaintStatus.RESOLVED)) {
            throw new InvalidOperationException("This complaint cannot be resolved from its current status.");
        }
        complaint.setResolutionRemarks(resolutionRemarks.trim());
        complaint.setResolvedAt(LocalDateTime.now());
        complaint.setOverdue(false);
        transitionStatus(complaint, ComplaintStatus.RESOLVED, admin,
            "Resolved by administrator: " + resolutionRemarks.trim());
        notificationService.notify(complaint.getUser(), complaint, NotificationType.COMPLAINT_RESOLVED,
            "Complaint Resolved",
            "Complaint " + complaint.getComplaintNumber() + " has been marked as resolved by the administrator.",
            "/user/complaints/" + complaint.getId());
        auditService.log(admin, "COMPLAINT_RESOLVED", "Complaint", String.valueOf(complaintId),
            "Resolved by administrator: " + resolutionRemarks.trim(), null);
    }

    @Override
    @Transactional
    public void closeComplaintByAdmin(Long complaintId, User admin, String remarks) {
        Complaint complaint = getComplaintOrThrow(complaintId);
        complaint.setClosedAt(LocalDateTime.now());
        transitionStatus(complaint, ComplaintStatus.CLOSED, admin,
            remarks != null && !remarks.isBlank() ? remarks.trim() : "Closed by administrator");
        notificationService.notify(complaint.getUser(), complaint, NotificationType.COMPLAINT_CLOSED,
            "Complaint Closed",
            "Complaint " + complaint.getComplaintNumber() + " has been closed.",
            "/user/complaints/" + complaint.getId());
    }

    @Override
    @Transactional
    public void acceptAndStartWork(Long complaintId, User employee, String remarks) {
        Complaint complaint = getEmployeeComplaintOrThrow(complaintId, employee);
        transitionStatus(complaint, ComplaintStatus.IN_PROGRESS, employee,
            remarks != null && !remarks.isBlank() ? remarks.trim() : "Work started by " + employee.getFullName());

        notificationService.notify(complaint.getUser(), complaint, NotificationType.WORK_STARTED,
            "Work Started",
            employee.getFullName() + " has started working on complaint " + complaint.getComplaintNumber() + ".",
            "/user/complaints/" + complaint.getId());
    }

    @Override
    @Transactional
    public void addProgressUpdate(Long complaintId, User employee, String progressNote) {
        if (progressNote == null || progressNote.trim().isEmpty()) {
            throw new InvalidOperationException("Progress note cannot be empty.");
        }
        Complaint complaint = getEmployeeComplaintOrThrow(complaintId, employee);
        commentRepository.save(new ComplaintComment(complaint, employee, progressNote.trim(), false));

        notificationService.notify(complaint.getUser(), complaint, NotificationType.PROGRESS_UPDATED,
            "Progress Update",
            "New update on " + complaint.getComplaintNumber() + ": " + progressNote.trim(),
            "/user/complaints/" + complaint.getId());
    }

    @Override
    @Transactional
    public void resolveComplaint(Long complaintId, ResolutionRequest request, List<MultipartFile> proofImages, User employee) {
        Complaint complaint = getEmployeeComplaintOrThrow(complaintId, employee);
        List<MultipartFile> validImages = filterNonEmptyFiles(proofImages);
        if (validImages.size() > FileValidationUtil.MAX_IMAGES_PER_COMPLAINT) {
            throw new InvalidOperationException("Maximum 5 resolution proof images are allowed.");
        }

        List<String> storedFiles = new ArrayList<>();
        try {
            complaint.setResolutionRemarks(request.getResolutionRemarks().trim());
            complaint.setResolvedAt(LocalDateTime.now());
            complaint.setOverdue(false);
            transitionStatus(complaint, ComplaintStatus.RESOLVED, employee,
                "Resolved: " + request.getResolutionRemarks().trim());

            for (MultipartFile img : validImages) {
                String stored = fileStorageService.storeImage(img, "complaints");
                storedFiles.add(stored);
                attachmentRepository.save(new ComplaintAttachment(
                    complaint, employee, AttachmentType.RESOLUTION_PROOF,
                    img.getOriginalFilename(), stored, img.getContentType(), img.getSize()
                ));
            }

            notificationService.notify(complaint.getUser(), complaint, NotificationType.COMPLAINT_RESOLVED,
                "Complaint Resolved",
                "Complaint " + complaint.getComplaintNumber() + " has been marked as resolved. Please confirm or provide feedback.",
                "/user/complaints/" + complaint.getId());
            notificationService.notifyAllAdmins(complaint, NotificationType.COMPLAINT_RESOLVED,
                "Complaint Resolved",
                complaint.getComplaintNumber() + " was resolved by " + employee.getFullName() + ".",
                "/admin/complaints/" + complaint.getId());
            auditService.log(employee, "COMPLAINT_RESOLVED", "Complaint", String.valueOf(complaintId),
                "Resolved " + complaint.getComplaintNumber(), null);
        } catch (RuntimeException ex) {
            storedFiles.forEach(f -> fileStorageService.deleteQuietly(f, "complaints"));
            throw ex;
        }
    }

    @Override
    @Transactional
    public void requestReassignment(Long complaintId, User employee, String reason) {
        if (reason == null || reason.trim().length() < 5) {
            throw new InvalidOperationException("Please provide a reason for reassignment request.");
        }
        Complaint complaint = getEmployeeComplaintOrThrow(complaintId, employee);
        commentRepository.save(new ComplaintComment(
            complaint, employee, "[Reassignment Request] " + reason.trim(), true));
        notificationService.notifyAllAdmins(complaint, NotificationType.COMPLAINT_REASSIGNED,
            "Reassignment Requested",
            employee.getFullName() + " requested reassignment for " + complaint.getComplaintNumber() + ".",
            "/admin/complaints/" + complaint.getId());
    }

    @Override
    @Transactional
    public void confirmResolutionAndClose(Long complaintId, User user) {
        Complaint complaint = getComplaintOrThrow(complaintId);
        if (!complaint.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Only the complaint owner can confirm resolution.");
        }
        complaint.setClosedAt(LocalDateTime.now());
        transitionStatus(complaint, ComplaintStatus.CLOSED, user, "Resolution confirmed and closed by user");
        notificationService.notifyAllAdmins(complaint, NotificationType.COMPLAINT_CLOSED,
            "Complaint Closed by User",
            complaint.getComplaintNumber() + " was confirmed and closed by " + user.getFullName() + ".",
            "/admin/complaints/" + complaint.getId());
    }

    @Override
    @Transactional
    public void reopenComplaint(Long complaintId, User user, String reason) {
        if (reason == null || reason.trim().length() < 10) {
            throw new InvalidOperationException("Please provide a reason (at least 10 characters) to reopen this complaint.");
        }
        Complaint complaint = getComplaintOrThrow(complaintId);
        if (!complaint.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Only the complaint owner can reopen this complaint.");
        }
        complaint.setReopenCount(complaint.getReopenCount() + 1);
        complaint.setResolvedAt(null);
        transitionStatus(complaint, ComplaintStatus.REOPENED, user, "Reopened by user: " + reason.trim());

        notificationService.notifyAllAdmins(complaint, NotificationType.COMPLAINT_REOPENED,
            "Complaint Reopened",
            complaint.getComplaintNumber() + " was reopened by " + user.getFullName() + ".",
            "/admin/complaints/" + complaint.getId());
        if (complaint.getAssignedEmployee() != null) {
            notificationService.notify(complaint.getAssignedEmployee(), complaint, NotificationType.COMPLAINT_REOPENED,
                "Complaint Reopened",
                complaint.getComplaintNumber() + " was reopened. Reason: " + reason.trim(),
                "/employee/complaints/" + complaint.getId());
        }
        auditService.log(user, "COMPLAINT_REOPENED", "Complaint", String.valueOf(complaintId), reason.trim(), null);
    }

    @Override
    @Transactional
    public void addComment(Long complaintId, User author, String text, boolean internalNote) {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidOperationException("Comment cannot be empty.");
        }
        Complaint complaint = getAuthorizedComplaint(complaintId, author);
        boolean allowInternal = internalNote && (author.getRole() == Role.ADMIN || author.getRole() == Role.EMPLOYEE);
        commentRepository.save(new ComplaintComment(complaint, author, text.trim(), allowInternal));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintAttachment> getAttachments(Long complaintId) {
        return attachmentRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintAttachment getAuthorizedAttachment(Long complaintId, Long attachmentId, User currentUser) {
        Complaint complaint = getAuthorizedComplaint(complaintId, currentUser);
        return attachmentRepository.findByIdAndComplaintId(attachmentId, complaint.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Attachment not found."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintHistory> getHistory(Long complaintId) {
        return historyRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintAssignment> getAssignments(Long complaintId) {
        return assignmentRepository.findByComplaintIdOrderByAssignedAtDesc(complaintId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintComment> getVisibleComments(Long complaintId, User currentUser) {
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.EMPLOYEE) {
            return commentRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId);
        }
        return commentRepository.findByComplaintIdAndInternalNoteFalseOrderByCreatedAtAsc(complaintId);
    }

    @Override
    @Transactional
    public int detectAndMarkOverdue() {
        List<Complaint> overdueList = complaintRepository.findNewlyOverdue(LocalDateTime.now(), NON_OVERDUE_TERMINAL);
        for (Complaint c : overdueList) {
            c.setOverdue(true);
            c.setEscalated(true);
            complaintRepository.save(c);
            notificationService.notifyAllAdmins(c, NotificationType.COMPLAINT_OVERDUE,
                "Overdue Complaint Escalated",
                "Complaint " + c.getComplaintNumber() + " has exceeded its resolution deadline.",
                "/admin/complaints/" + c.getId());
            if (c.getAssignedEmployee() != null) {
                notificationService.notify(c.getAssignedEmployee(), c, NotificationType.COMPLAINT_OVERDUE,
                    "Complaint Overdue",
                    "Assigned complaint " + c.getComplaintNumber() + " is now overdue.",
                    "/employee/complaints/" + c.getId());
            }
        }
        return overdueList.size();
    }

    @Override
    @Transactional(readOnly = true)
    public int sendDueSoonReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Complaint> dueSoon = complaintRepository.findDueSoon(now, now.plusHours(6), NON_OVERDUE_TERMINAL);
        for (Complaint c : dueSoon) {
            if (c.getAssignedEmployee() != null) {
                notificationService.notify(c.getAssignedEmployee(), c, NotificationType.COMPLAINT_OVERDUE,
                    "Resolution Deadline Approaching",
                    "Complaint " + c.getComplaintNumber() + " is due within 6 hours.",
                    "/employee/complaints/" + c.getId());
            }
        }
        return dueSoon.size();
    }

    private void transitionStatus(Complaint complaint, ComplaintStatus target, User actor, String remarks) {
        ComplaintStatus current = complaint.getStatus();
        if (!current.canTransitionTo(target)) {
            throw new InvalidOperationException("Invalid status transition from "
                + current.getDisplayName() + " to " + target.getDisplayName() + ".");
        }
        complaint.setStatus(target);
        complaintRepository.save(complaint);
        historyRepository.save(new ComplaintHistory(complaint, current, target, actor, remarks));
    }

    private Complaint getComplaintOrThrow(Long id) {
        return complaintRepository.findWithDetailsById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
    }

    private Complaint getEmployeeComplaintOrThrow(Long complaintId, User employee) {
        Complaint complaint = getComplaintOrThrow(complaintId);
        if (complaint.getAssignedEmployee() == null || !complaint.getAssignedEmployee().getId().equals(employee.getId())) {
            throw new UnauthorizedAccessException("This complaint is not assigned to you.");
        }
        return complaint;
    }

    private List<MultipartFile> filterNonEmptyFiles(List<MultipartFile> files) {
        if (files == null) {
            return List.of();
        }
        return files.stream().filter(f -> f != null && !f.isEmpty()).toList();
    }
}
