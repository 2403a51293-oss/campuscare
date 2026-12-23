package com.college.complaintmanagement.dto;

import jakarta.validation.constraints.*;

public class DepartmentRequest {

    @NotBlank(message = "Department code is required")
    @Size(min = 2, max = 20)
    private String code;

    @NotBlank(message = "Department name is required")
    @Size(min = 2, max = 120)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Default SLA hours is required")
    @Min(value = 1, message = "SLA must be at least 1 hour")
    @Max(value = 720, message = "SLA cannot exceed 720 hours")
    private Integer defaultSlaHours = 72;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getDefaultSlaHours() { return defaultSlaHours; }
    public void setDefaultSlaHours(Integer defaultSlaHours) { this.defaultSlaHours = defaultSlaHours; }
}
