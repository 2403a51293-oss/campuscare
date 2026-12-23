package com.college.complaintmanagement.dto;

import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.enums.Priority;
import java.time.LocalDateTime;

public class ComplaintResponse {
    private Long id;
    private String complaintNumber;
    private String title;
    private String categoryName;
    private String departmentName;
    private String userName;
    private String assignedEmployeeName;
    private Priority priority;
    private ComplaintStatus status;
    private String building;
    private String roomNumber;
    private String exactLocation;
    private boolean overdue;
    private LocalDateTime expectedResolutionDate;
    private LocalDateTime createdAt;

    public static ComplaintResponse from(Complaint c) {
        ComplaintResponse r = new ComplaintResponse();
        r.id = c.getId();
        r.complaintNumber = c.getComplaintNumber();
        r.title = c.getTitle();
        r.categoryName = c.getCategory().getName();
        r.departmentName = c.getDepartment().getName();
        r.userName = c.getUser().getFullName();
        r.assignedEmployeeName = c.getAssignedEmployee() != null ? c.getAssignedEmployee().getFullName() : "Unassigned";
        r.priority = c.getPriority();
        r.status = c.getStatus();
        r.building = c.getBuilding();
        r.roomNumber = c.getRoomNumber();
        r.exactLocation = c.getExactLocation();
        r.overdue = c.isOverdue();
        r.expectedResolutionDate = c.getExpectedResolutionDate();
        r.createdAt = c.getCreatedAt();
        return r;
    }

    public Long getId() { return id; }
    public String getComplaintNumber() { return complaintNumber; }
    public String getTitle() { return title; }
    public String getCategoryName() { return categoryName; }
    public String getDepartmentName() { return departmentName; }
    public String getUserName() { return userName; }
    public String getAssignedEmployeeName() { return assignedEmployeeName; }
    public Priority getPriority() { return priority; }
    public ComplaintStatus getStatus() { return status; }
    public String getBuilding() { return building; }
    public String getRoomNumber() { return roomNumber; }
    public String getExactLocation() { return exactLocation; }
    public boolean isOverdue() { return overdue; }
    public LocalDateTime getExpectedResolutionDate() { return expectedResolutionDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
