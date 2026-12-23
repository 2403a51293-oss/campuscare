package com.college.complaintmanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaint_comments", indexes = @Index(name = "idx_comm_complaint", columnList = "complaint_id"))
public class ComplaintComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "comment_text", nullable = false, length = 2000)
    private String commentText;

    @Column(name = "internal_note", nullable = false)
    private boolean internalNote = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected ComplaintComment() {}

    public ComplaintComment(Complaint complaint, User author, String commentText, boolean internalNote) {
        this.complaint = complaint;
        this.author = author;
        this.commentText = commentText;
        this.internalNote = internalNote;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Complaint getComplaint() { return complaint; }
    public User getAuthor() { return author; }
    public String getCommentText() { return commentText; }
    public boolean isInternalNote() { return internalNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
