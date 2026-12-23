package com.college.complaintmanagement.config;

import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.AccountStatus;
import com.college.complaintmanagement.enums.Role;
import com.college.complaintmanagement.repository.UserRepository;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@Order(1)
public class AdminAccountInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name:System Administrator}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminAccountInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!StringUtils.hasText(adminEmail) || !StringUtils.hasText(adminPassword)) {
            return;
        }
        if (adminPassword.length() < 12) {
            throw new IllegalStateException("ADMIN_PASSWORD must contain at least 12 characters.");
        }
        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }
        User admin = new User(adminName.trim(), email, "0000000000",
            passwordEncoder.encode(adminPassword), Role.ADMIN);
        admin.setEmployeeId("ADMIN-001");
        admin.setDesignation("System Administrator");
        admin.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(admin);
        log.info("Initial administrator account created for {}", email);
    }
}
