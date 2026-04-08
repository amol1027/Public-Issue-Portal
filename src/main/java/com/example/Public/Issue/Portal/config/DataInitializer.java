package com.example.Public.Issue.Portal.config;

import com.example.Public.Issue.Portal.model.User;
import com.example.Public.Issue.Portal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Runs at startup to ensure the default admin account exists.
 * Password is encoded using the live PasswordEncoder bean — no hardcoded hashes.
 *
 * Default credentials:
 *   Email   : admin@portal.com
 *   Password: Admin@1234
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String adminEmail    = "admin@portal.com";
        String adminPassword = "Admin@1234";

        userRepository.findByEmail(adminEmail).ifPresentOrElse(
            existing -> {
                // Always reset to ensure the password hash is fresh and correct
                existing.setPassword(passwordEncoder.encode(adminPassword));
                existing.setRole("ADMIN");
                userRepository.save(existing);
                System.out.println("[DataInitializer] ✓ Admin password reset: " + adminEmail);
            },
            () -> {
                User admin = new User();
                admin.setFullName("Portal Admin");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRole("ADMIN");
                userRepository.save(admin);
                System.out.println("[DataInitializer] ✓ Admin account created: " + adminEmail);
            }
        );
    }
}
