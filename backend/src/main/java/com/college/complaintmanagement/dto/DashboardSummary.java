package com.college.complaintmanagement.dto;

public class DashboardSummary {
    private long totalUsers;
    private long totalEmployees;
    private long totalDepartments;
    private long totalComplaints;
    private long todaysComplaints;
    private long submittedComplaints;
    private long underReviewComplaints;
    private long assignedComplaints;
    private long inProgressComplaints;
    private long resolvedComplaints;
    private long closedComplaints;
    private long rejectedComplaints;
    private long reopenedComplaints;
    private long overdueComplaints;
    private double resolutionPercentage;
    private double averageResolutionHours;
    private double averageFeedbackRating;

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalEmployees() { return totalEmployees; }
    public void setTotalEmployees(long totalEmployees) { this.totalEmployees = totalEmployees; }
    public long getTotalDepartments() { return totalDepartments; }
    public void setTotalDepartments(long totalDepartments) { this.totalDepartments = totalDepartments; }
    public long getTotalComplaints() { return totalComplaints; }
    public void setTotalComplaints(long totalComplaints) { this.totalComplaints = totalComplaints; }
    public long getTodaysComplaints() { return todaysComplaints; }
    public void setTodaysComplaints(long todaysComplaints) { this.todaysComplaints = todaysComplaints; }
    public long getSubmittedComplaints() { return submittedComplaints; }
    public void setSubmittedComplaints(long submittedComplaints) { this.submittedComplaints = submittedComplaints; }
    public long getUnderReviewComplaints() { return underReviewComplaints; }
    public void setUnderReviewComplaints(long underReviewComplaints) { this.underReviewComplaints = underReviewComplaints; }
    public long getAssignedComplaints() { return assignedComplaints; }
    public void setAssignedComplaints(long assignedComplaints) { this.assignedComplaints = assignedComplaints; }
    public long getInProgressComplaints() { return inProgressComplaints; }
    public void setInProgressComplaints(long inProgressComplaints) { this.inProgressComplaints = inProgressComplaints; }
    public long getResolvedComplaints() { return resolvedComplaints; }
    public void setResolvedComplaints(long resolvedComplaints) { this.resolvedComplaints = resolvedComplaints; }
    public long getClosedComplaints() { return closedComplaints; }
    public void setClosedComplaints(long closedComplaints) { this.closedComplaints = closedComplaints; }
    public long getRejectedComplaints() { return rejectedComplaints; }
    public void setRejectedComplaints(long rejectedComplaints) { this.rejectedComplaints = rejectedComplaints; }
    public long getReopenedComplaints() { return reopenedComplaints; }
    public void setReopenedComplaints(long reopenedComplaints) { this.reopenedComplaints = reopenedComplaints; }
    public long getOverdueComplaints() { return overdueComplaints; }
    public void setOverdueComplaints(long overdueComplaints) { this.overdueComplaints = overdueComplaints; }
    public double getResolutionPercentage() { return resolutionPercentage; }
    public void setResolutionPercentage(double resolutionPercentage) { this.resolutionPercentage = resolutionPercentage; }
    public double getAverageResolutionHours() { return averageResolutionHours; }
    public void setAverageResolutionHours(double averageResolutionHours) { this.averageResolutionHours = averageResolutionHours; }
    public double getAverageFeedbackRating() { return averageFeedbackRating; }
    public void setAverageFeedbackRating(double averageFeedbackRating) { this.averageFeedbackRating = averageFeedbackRating; }
}
