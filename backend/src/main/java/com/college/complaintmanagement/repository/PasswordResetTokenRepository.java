package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.PasswordResetToken;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findTopByUserIdAndUsedFalseOrderByCreatedAtDesc(Long userId);
    List<PasswordResetToken> findByUserIdAndUsedFalse(Long userId);
}
