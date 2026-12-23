package com.college.complaintmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResolutionRequest {

    @NotBlank(message = "Resolution remarks are required")
    @Size(min = 10, max = 2000, message = "Resolution remarks must be between 10 and 2000 characters")
    private String resolutionRemarks;

    public String getResolutionRemarks() { return resolutionRemarks; }
    public void setResolutionRemarks(String resolutionRemarks) { this.resolutionRemarks = resolutionRemarks; }
}
