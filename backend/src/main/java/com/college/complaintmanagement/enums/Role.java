package com.college.complaintmanagement.enums;

public enum Role {
    USER("User"),
    ADMIN("Administrator"),
    EMPLOYEE("Employee");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
