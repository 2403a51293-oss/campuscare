package com.college.complaintmanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false, unique = true)
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private int rating;

    @Column(length = 1500)
    private String comments;

    @Column(nullable = false)
    private boolean satisfied = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Feedback() {}

    public Feedback(Complaint complaint, User user, int rating, String comments, boolean satisfied) {
        this.complaint = complaint;
        this.user = user;
        this.rating = rating;
        this.comments = comments;
        this.satisfied = satisfied;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Complaint getComplaint() { return complaint; }
    public User getUser() { return user; }
    public int getRating() { return rating; }
    public String getComments() { return comments; }
    public boolean isSatisfied() { return satisfied; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
