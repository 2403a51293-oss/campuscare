package com.college.complaintmanagement.service;

import com.college.complaintmanagement.dto.PasswordChangeRequest;
import com.college.complaintmanagement.dto.ProfileUpdateRequest;
import com.college.complaintmanagement.dto.RegistrationRequest;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    User registerPublicUser(RegistrationRequest request);
    User getByEmail(String email);
    User getById(Long id);
    Page<User> searchUsers(String keyword, Pageable pageable);
    void updateProfile(Long userId, ProfileUpdateRequest request);
    void updateProfileImage(Long userId, MultipartFile image);
    void changePassword(Long userId, PasswordChangeRequest request);
    void updateAccountStatus(Long userId, AccountStatus status, User admin);
    String issuePasswordResetToken(Long userId, User admin);
    void resetPasswordWithToken(String email, String token, String newPassword, String confirmPassword);
    void recordFailedLogin(String email);
    void resetFailedLogins(String email);
}
