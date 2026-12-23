package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.dto.PasswordChangeRequest;
import com.college.complaintmanagement.dto.ProfileUpdateRequest;
import com.college.complaintmanagement.dto.RegistrationRequest;
import com.college.complaintmanagement.entity.AcademicDepartment;
import com.college.complaintmanagement.entity.PasswordResetToken;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.AccountStatus;
import com.college.complaintmanagement.enums.Role;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.exception.ResourceNotFoundException;
import com.college.complaintmanagement.repository.AcademicDepartmentRepository;
import com.college.complaintmanagement.repository.PasswordResetTokenRepository;
import com.college.complaintmanagement.repository.UserRepository;
import com.college.complaintmanagement.service.AuditService;
import com.college.complaintmanagement.service.FileStorageService;
import com.college.complaintmanagement.service.UserService;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AcademicDepartmentRepository academicDepartmentRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.security.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lock-duration-minutes:15}")
    private int lockDurationMinutes;

    public UserServiceImpl(UserRepository userRepository,
                           AcademicDepartmentRepository academicDepartmentRepository,
                           PasswordResetTokenRepository resetTokenRepository,
                           PasswordEncoder passwordEncoder,
                           FileStorageService fileStorageService,
                           AuditService auditService) {
        this.userRepository = userRepository;
        this.academicDepartmentRepository = academicDepartmentRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public User registerPublicUser(RegistrationRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new InvalidOperationException("Passwords do not match.");
        }
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new InvalidOperationException("An account with this email address already exists.");
        }
        String collegeId = request.getCollegeId().trim().toUpperCase(Locale.ROOT);
        if (userRepository.existsByCollegeIdIgnoreCase(collegeId)) {
            throw new InvalidOperationException("This College ID / Registration number is already registered.");
        }

        AcademicDepartment acadDept = academicDepartmentRepository.findById(request.getAcademicDepartmentId())
            .filter(AcademicDepartment::isActive)
            .orElseThrow(() -> new InvalidOperationException("Selected academic department is invalid."));

        User user = new User(
            request.getFullName().trim(),
            email,
            request.getMobileNumber().trim(),
            passwordEncoder.encode(request.getPassword()),
            Role.USER
        );
        user.setCollegeId(collegeId);
        user.setAcademicDepartment(acadDept);
        user.setAccountStatus(AccountStatus.ACTIVE);

        User saved = userRepository.save(user);
        auditService.log(saved, "USER_REGISTERED", "User", String.valueOf(saved.getId()),
            "Public user registered with College ID " + collegeId, null);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findWithDepartmentsById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        String clean = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return userRepository.searchByRole(Role.USER, null, clean, pageable);
    }

    @Override
    @Transactional
    public void updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = getById(userId);
        user.setFullName(request.getFullName().trim());
        user.setMobileNumber(request.getMobileNumber().trim());
        userRepository.save(user);
        auditService.log(user, "PROFILE_UPDATED", "User", String.valueOf(userId), "Updated profile details", null);
    }

    @Override
    @Transactional
    public void updateProfileImage(Long userId, MultipartFile image) {
        User user = getById(userId);
        String oldImage = user.getProfileImage();
        String newImage = fileStorageService.storeImage(image, "profiles");
        user.setProfileImage(newImage);
        userRepository.save(user);
        if (oldImage != null) {
            fileStorageService.deleteQuietly(oldImage, "profiles");
        }
        auditService.log(user, "PROFILE_IMAGE_UPDATED", "User", String.valueOf(userId), "Updated profile image", null);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = getById(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidOperationException("Current password is incorrect.");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new InvalidOperationException("New passwords do not match.");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new InvalidOperationException("New password must differ from current password.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        auditService.log(user, "PASSWORD_CHANGED", "User", String.valueOf(userId), "User changed password", null);
    }

    @Override
    @Transactional
    public void updateAccountStatus(Long userId, AccountStatus status, User admin) {
        User user = getById(userId);
        if (user.getRole() == Role.ADMIN) {
            throw new InvalidOperationException("Administrator accounts cannot be deactivated here.");
        }
        user.setAccountStatus(status);
        if (status == AccountStatus.ACTIVE) {
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
        }
        userRepository.save(user);
        auditService.log(admin, "ACCOUNT_STATUS_CHANGED", "User", String.valueOf(userId),
            "Changed status of " + user.getEmail() + " to " + status, null);
    }

    @Override
    @Transactional
    public String issuePasswordResetToken(Long userId, User admin) {
        User target = getById(userId);
        List<PasswordResetToken> existing = resetTokenRepository.findByUserIdAndUsedFalse(userId);
        existing.forEach(t -> t.setUsed(true));
        resetTokenRepository.saveAll(existing);

        String rawToken = String.format("%08d", secureRandom.nextInt(100_000_000));
        PasswordResetToken token = new PasswordResetToken(
            target,
            passwordEncoder.encode(rawToken),
            admin,
            LocalDateTime.now().plusMinutes(30)
        );
        resetTokenRepository.save(token);
        auditService.log(admin, "PASSWORD_RESET_TOKEN_ISSUED", "User", String.valueOf(userId),
            "Admin issued 30-minute reset code for " + target.getEmail(), null);
        return rawToken;
    }

    @Override
    @Transactional
    public void resetPasswordWithToken(String email, String token, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            throw new InvalidOperationException("Passwords do not match.");
        }
        if (newPassword.length() < 8 || newPassword.length() > 72) {
            throw new InvalidOperationException("Password must be 8 to 72 characters.");
        }
        User user = userRepository.findByEmailIgnoreCase(email.trim())
            .orElseThrow(() -> new InvalidOperationException("Invalid email or reset code."));
        PasswordResetToken resetToken = resetTokenRepository.findTopByUserIdAndUsedFalseOrderByCreatedAtDesc(user.getId())
            .orElseThrow(() -> new InvalidOperationException("No active password reset code found. Contact an administrator."));
        if (resetToken.isExpired() || !passwordEncoder.matches(token.trim(), resetToken.getTokenHash())) {
            throw new InvalidOperationException("Invalid or expired password reset code.");
        }
        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        if (user.getAccountStatus() == AccountStatus.LOCKED) {
            user.setAccountStatus(AccountStatus.ACTIVE);
        }
        userRepository.save(user);
        auditService.log(user, "PASSWORD_RESET_COMPLETED", "User", String.valueOf(user.getId()),
            "Password reset via admin-issued recovery code", null);
    }

    @Override
    @Transactional
    public void recordFailedLogin(String email) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= maxFailedAttempts) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(lockDurationMinutes));
                auditService.log(user, "ACCOUNT_TEMPORARILY_LOCKED", "User", String.valueOf(user.getId()),
                    "Locked for " + lockDurationMinutes + " minutes after " + attempts + " failed login attempts", null);
            }
            userRepository.save(user);
        });
    }

    @Override
    @Transactional
    public void resetFailedLogins(String email) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            if (user.getFailedLoginAttempts() > 0 || user.getLockedUntil() != null) {
                user.setFailedLoginAttempts(0);
                user.setLockedUntil(null);
                userRepository.save(user);
            }
        });
    }
}
