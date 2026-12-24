package com.college.complaintmanagement.enums;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum ComplaintStatus {
    SUBMITTED("Submitted", "badge-submitted"),
    UNDER_REVIEW("Under Review", "badge-review"),
    ASSIGNED("Assigned", "badge-assigned"),
    IN_PROGRESS("In Progress", "badge-progress"),
    RESOLVED("Resolved", "badge-resolved"),
    CLOSED("Closed", "badge-closed"),
    REJECTED("Rejected", "badge-rejected"),
    REOPENED("Reopened", "badge-reopened");

    private static final Map<ComplaintStatus, Set<ComplaintStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(ComplaintStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(SUBMITTED, EnumSet.of(UNDER_REVIEW, ASSIGNED, RESOLVED, REJECTED));
        ALLOWED_TRANSITIONS.put(UNDER_REVIEW, EnumSet.of(ASSIGNED, RESOLVED, REJECTED));
        ALLOWED_TRANSITIONS.put(ASSIGNED, EnumSet.of(IN_PROGRESS, ASSIGNED, REJECTED));
        ALLOWED_TRANSITIONS.put(IN_PROGRESS, EnumSet.of(RESOLVED, ASSIGNED));
        ALLOWED_TRANSITIONS.put(RESOLVED, EnumSet.of(CLOSED, REOPENED));
        ALLOWED_TRANSITIONS.put(REOPENED, EnumSet.of(ASSIGNED, IN_PROGRESS, REJECTED));
        ALLOWED_TRANSITIONS.put(CLOSED, EnumSet.noneOf(ComplaintStatus.class));
        ALLOWED_TRANSITIONS.put(REJECTED, EnumSet.noneOf(ComplaintStatus.class));
    }

    private final String displayName;
    private final String badgeClass;

    ComplaintStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean canTransitionTo(ComplaintStatus target) {
        return target != null && ALLOWED_TRANSITIONS.getOrDefault(this, EnumSet.noneOf(ComplaintStatus.class)).contains(target);
    }
}
