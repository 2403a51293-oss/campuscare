package com.college.complaintmanagement.dto;

import jakarta.validation.constraints.*;

public class EmployeeCreateRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 120)
    private String fullName;

    @NotBlank(message = "Employee ID is required")
    @Size(min = 2, max = 50)
    private String employeeId;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 190)
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9+() -]{7,20}$", message = "Enter a valid mobile number")
    private String mobileNumber;

    @NotNull(message = "Please select a department")
    private Long departmentId;

    @NotBlank(message = "Designation is required")
    @Size(max = 100)
    private String designation;

    @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
    private String password;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
