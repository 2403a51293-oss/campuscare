package com.college.complaintmanagement.enums;

public enum Priority {
    LOW("Low", 120, "badge-priority-low"),
    MEDIUM("Medium", 72, "badge-priority-medium"),
    HIGH("High", 24, "badge-priority-high"),
    URGENT("Urgent", 8, "badge-priority-urgent");

    private final String displayName;
    private final int defaultSlaHours;
    private final String badgeClass;

    Priority(String displayName, int defaultSlaHours, String badgeClass) {
        this.displayName = displayName;
        this.defaultSlaHours = defaultSlaHours;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDefaultSlaHours() {
        return defaultSlaHours;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
