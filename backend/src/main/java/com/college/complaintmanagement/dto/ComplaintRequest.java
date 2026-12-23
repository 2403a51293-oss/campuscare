package com.college.complaintmanagement.dto;

import com.college.complaintmanagement.enums.Priority;
import jakarta.validation.constraints.*;

public class ComplaintRequest {

    @NotBlank(message = "Complaint title is required")
    @Size(min = 5, max = 180, message = "Title must be between 5 and 180 characters")
    private String title;

    @NotNull(message = "Please select a complaint category")
    private Long categoryId;

    @NotNull(message = "Please select a department")
    private Long departmentId;

    @NotNull(message = "Please select a priority level")
    private Priority priority = Priority.MEDIUM;

    @NotBlank(message = "Building / Block is required")
    @Size(max = 100)
    private String building;

    @Size(max = 50)
    private String roomNumber;

    @NotBlank(message = "Exact location is required")
    @Size(max = 255)
    private String exactLocation;

    @NotBlank(message = "Detailed description is required")
    @Size(min = 20, max = 5000, message = "Description must be between 20 and 5000 characters")
    private String description;

    @AssertTrue(message = "Please confirm that the complaint details are accurate")
    private boolean confirmed;

    private String submissionToken;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getExactLocation() { return exactLocation; }
    public void setExactLocation(String exactLocation) { this.exactLocation = exactLocation; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isConfirmed() { return confirmed; }
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }
    public String getSubmissionToken() { return submissionToken; }
    public void setSubmissionToken(String submissionToken) { this.submissionToken = submissionToken; }
}
