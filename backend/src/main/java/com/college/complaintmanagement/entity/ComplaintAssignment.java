package com.college.complaintmanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaint_assignments", indexes = @Index(name = "idx_assign_complaint", columnList = "complaint_id"))
public class ComplaintAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assigned_by_id", nullable = false)
    private User assignedBy;

    @Column(length = 1000)
    private String remarks;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private LocalDateTime assignedAt = LocalDateTime.now();

    protected ComplaintAssignment() {}

    public ComplaintAssignment(Complaint complaint, Department department, User employee, User assignedBy, String remarks) {
        this.complaint = complaint;
        this.department = department;
        this.employee = employee;
        this.assignedBy = assignedBy;
        this.remarks = remarks;
        this.active = true;
        this.assignedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Complaint getComplaint() { return complaint; }
    public Department getDepartment() { return department; }
    public User getEmployee() { return employee; }
    public User getAssignedBy() { return assignedBy; }
    public String getRemarks() { return remarks; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
}
